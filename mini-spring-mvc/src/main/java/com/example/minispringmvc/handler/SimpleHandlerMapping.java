package com.example.minispringmvc.handler;

import com.example.minispring.context.ApplicationContext;
import com.example.minispring.util.ClassScanner;
import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.RequestMapping;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.exception.HandlerMappingException;
import com.example.minispringmvc.exception.HttpRequestMethodNotSupportedException;
import com.example.minispringmvc.exception.NoHandlerFoundException;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 基于注解的请求映射器。
 *
 * <p>启动时扫描指定包下的 {@code @Controller}，解析类和方法上的
 * {@code @RequestMapping}，最终建立一张映射表：</p>
 *
 * <pre>
 * GET /hello -> HelloController#hello()
 * POST /users -> UserController#create()
 * </pre>
 */
public class SimpleHandlerMapping implements HandlerMapping {
    private final Map<HandlerKey, HandlerMethod> handlerMethods = new LinkedHashMap<>();

    /**
     * 创建请求映射器，并立即完成 Controller 扫描。
     *
     * @param applicationContext mini-spring 容器，Controller Bean 从这里获取
     * @param basePackage 要扫描的基础包名
     */
    public SimpleHandlerMapping(ApplicationContext applicationContext, String basePackage) {
        registerHandlers(applicationContext, basePackage);
    }

    /**
     * 根据请求方法和路径查找 Controller 方法。
     *
     * @param requestMethod HTTP 请求方法
     * @param path 请求路径
     * @return 匹配到的 HandlerMethod
     */
    @Override
    public HandlerMethod getHandler(RequestMethod requestMethod, String path) {
        String normalizedPath = normalizePath(path);
        HandlerMethod handlerMethod = handlerMethods.get(new HandlerKey(requestMethod, normalizedPath));
        if (handlerMethod != null) {
            return handlerMethod;
        }
        if (containsPath(normalizedPath)) {
            throw new HttpRequestMethodNotSupportedException("Request method " + requestMethod
                    + " is not supported for " + normalizedPath);
        }
        throw new NoHandlerFoundException("No handler found for " + requestMethod + " " + normalizedPath);
    }

    /**
     * 获取当前已经注册的映射数量。
     *
     * <p>这个方法主要用于测试和学习时观察扫描结果。</p>
     *
     * @return 映射数量
     */
    public int size() {
        return handlerMethods.size();
    }

    /**
     * 扫描并注册所有 Controller 方法。
     *
     * @param applicationContext mini-spring 容器
     * @param basePackage 扫描包名
     */
    private void registerHandlers(ApplicationContext applicationContext, String basePackage) {
        for (Class<?> candidate : ClassScanner.scan(basePackage)) {
            Controller controller = candidate.getAnnotation(Controller.class);
            if (controller == null) {
                continue;
            }

            Object controllerBean = applicationContext.getBean(resolveBeanName(candidate, controller));
            registerControllerMethods(candidate, controllerBean);
        }
    }

    /**
     * 注册单个 Controller 中的所有请求处理方法。
     *
     * @param controllerType Controller 类型
     * @param controllerBean Controller Bean 实例
     */
    private void registerControllerMethods(Class<?> controllerType, Object controllerBean) {
        RequestMapping typeMapping = controllerType.getAnnotation(RequestMapping.class);
        String typePath = typeMapping == null ? "" : typeMapping.value();

        for (Method method : controllerType.getDeclaredMethods()) {
            RequestMapping methodMapping = method.getAnnotation(RequestMapping.class);
            if (methodMapping == null) {
                continue;
            }

            String path = combinePath(typePath, methodMapping.value());
            RequestMethod[] methods = resolveRequestMethods(methodMapping);
            for (RequestMethod requestMethod : methods) {
                registerHandlerMethod(requestMethod, path, new HandlerMethod(controllerBean, controllerType, method));
            }
        }
    }

    /**
     * 注册一条具体映射。
     *
     * @param requestMethod HTTP 请求方法
     * @param path 请求路径
     * @param handlerMethod Controller 方法
     */
    private void registerHandlerMethod(RequestMethod requestMethod, String path, HandlerMethod handlerMethod) {
        HandlerKey key = new HandlerKey(requestMethod, normalizePath(path));
        HandlerMethod existing = handlerMethods.putIfAbsent(key, handlerMethod);
        if (existing != null) {
            throw new HandlerMappingException("Duplicate handler mapping for " + key
                    + ": " + existing.getMethod() + " and " + handlerMethod.getMethod());
        }
    }

    /**
     * 解析方法支持的 HTTP 请求方法。
     *
     * <p>如果 {@code @RequestMapping} 没有显式声明 method，教学版默认同时支持 GET 和 POST。</p>
     *
     * @param requestMapping 方法上的 RequestMapping
     * @return 支持的请求方法
     */
    private RequestMethod[] resolveRequestMethods(RequestMapping requestMapping) {
        if (requestMapping.method().length == 0) {
            return RequestMethod.values();
        }
        return requestMapping.method();
    }

    /**
     * 判断是否存在某个路径。
     *
     * <p>路径存在但请求方法不对时，应该返回 405，而不是 404。</p>
     *
     * @param path 请求路径
     * @return 路径存在返回 true
     */
    private boolean containsPath(String path) {
        for (HandlerKey key : handlerMethods.keySet()) {
            if (key.getPath().equals(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 解析 Controller 的 Bean 名称。
     *
     * @param controllerType Controller 类型
     * @param controller Controller 注解
     * @return Bean 名称
     */
    private String resolveBeanName(Class<?> controllerType, Controller controller) {
        if (!controller.value().isBlank()) {
            return controller.value();
        }
        String simpleName = controllerType.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    /**
     * 拼接类路径和方法路径。
     *
     * @param typePath 类级别路径
     * @param methodPath 方法级别路径
     * @return 完整请求路径
     */
    private String combinePath(String typePath, String methodPath) {
        String left = normalizePath(typePath);
        String right = normalizePath(methodPath);
        if ("/".equals(left)) {
            return right;
        }
        if ("/".equals(right)) {
            return left;
        }
        return normalizePath(left + "/" + right);
    }

    /**
     * 规范化请求路径。
     *
     * <p>为了减少使用者心智负担，{@code hello}、{@code /hello}、
     * {@code /api//hello} 都会被整理成标准形式。</p>
     *
     * @param path 原始路径
     * @return 标准路径
     */
    private String normalizePath(String path) {
        if (path == null || path.isBlank() || "/".equals(path)) {
            return "/";
        }
        String normalized = path.trim();
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        while (normalized.contains("//")) {
            normalized = normalized.replace("//", "/");
        }
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
