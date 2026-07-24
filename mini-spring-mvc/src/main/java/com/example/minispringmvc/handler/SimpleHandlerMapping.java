package com.example.minispringmvc.handler;

import com.example.minispring.context.ApplicationContext;
import com.example.minispring.util.ClassScanner;
import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.GetMapping;
import com.example.minispringmvc.annotation.PostMapping;
import com.example.minispringmvc.annotation.RequestMapping;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.exception.HandlerMappingException;
import com.example.minispringmvc.exception.HttpRequestMethodNotSupportedException;
import com.example.minispringmvc.exception.NoHandlerFoundException;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
    private final List<HandlerRegistration> registrations = new ArrayList<>();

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
        boolean pathMatched = false;
        for (HandlerRegistration registration : registrations) {
            Map<String, String> pathVariables = registration.matchPath(normalizedPath);
            if (pathVariables == null) {
                continue;
            }
            pathMatched = true;
            if (registration.getRequestMethod() == requestMethod) {
                return registration.getHandlerMethod().withPathVariables(pathVariables);
            }
        }
        if (pathMatched) {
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
        return registrations.size();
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
            MappingInfo mappingInfo = resolveMappingInfo(method);
            if (mappingInfo == null) {
                continue;
            }

            String path = combinePath(typePath, mappingInfo.path);
            for (RequestMethod requestMethod : mappingInfo.requestMethods) {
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
        HandlerRegistration registration = new HandlerRegistration(requestMethod, normalizePath(path), handlerMethod);
        HandlerRegistration existing = findExistingRegistration(registration);
        if (existing != null) {
            throw new HandlerMappingException("Duplicate handler mapping for " + registration
                    + ": " + existing.getHandlerMethod().getMethod() + " and " + handlerMethod.getMethod());
        }
        registrations.add(registration);
    }

    /**
     * 查找重复映射。
     *
     * @param registration 新注册项
     * @return 已存在的注册项，找不到返回 null
     */
    private HandlerRegistration findExistingRegistration(HandlerRegistration registration) {
        for (HandlerRegistration existing : registrations) {
            if (existing.hasSameMapping(registration)) {
                return existing;
            }
        }
        return null;
    }

    /**
     * 解析方法上的映射注解。
     *
     * @param method Controller 方法
     * @return 映射信息，没有映射注解返回 null
     */
    private MappingInfo resolveMappingInfo(Method method) {
        RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);
        GetMapping getMapping = method.getAnnotation(GetMapping.class);
        PostMapping postMapping = method.getAnnotation(PostMapping.class);
        int mappingCount = countMappings(requestMapping, getMapping, postMapping);
        if (mappingCount == 0) {
            return null;
        }
        if (mappingCount > 1) {
            throw new HandlerMappingException("Only one mapping annotation is allowed on " + method);
        }
        if (getMapping != null) {
            return new MappingInfo(getMapping.value(), new RequestMethod[]{RequestMethod.GET});
        }
        if (postMapping != null) {
            return new MappingInfo(postMapping.value(), new RequestMethod[]{RequestMethod.POST});
        }
        return new MappingInfo(requestMapping.value(), resolveRequestMethods(requestMapping));
    }

    /**
     * 统计方法上声明了几个映射注解。
     *
     * @param requestMapping RequestMapping 注解
     * @param getMapping GetMapping 注解
     * @param postMapping PostMapping 注解
     * @return 映射注解数量
     */
    private int countMappings(RequestMapping requestMapping, GetMapping getMapping, PostMapping postMapping) {
        int count = 0;
        if (requestMapping != null) {
            count++;
        }
        if (getMapping != null) {
            count++;
        }
        if (postMapping != null) {
            count++;
        }
        return count;
    }

    /**
     * 解析 RequestMapping 支持的 HTTP 请求方法。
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

    /**
     * 方法映射信息。
     */
    private static final class MappingInfo {
        private final String path;
        private final RequestMethod[] requestMethods;

        /**
         * 创建映射信息。
         *
         * @param path 请求路径
         * @param requestMethods 支持的请求方法
         */
        private MappingInfo(String path, RequestMethod[] requestMethods) {
            this.path = path;
            this.requestMethods = requestMethods;
        }
    }

    /**
     * 单条 Handler 注册信息。
     *
     * <p>这里保存的是路径模板，例如 {@code /students/{id}}。请求进来时，
     * 它会负责判断真实路径是否匹配，并提取路径变量。</p>
     */
    private static final class HandlerRegistration {
        private final RequestMethod requestMethod;
        private final String pathPattern;
        private final HandlerMethod handlerMethod;

        /**
         * 创建注册信息。
         *
         * @param requestMethod HTTP 请求方法
         * @param pathPattern 路径模板
         * @param handlerMethod Controller 方法
         */
        private HandlerRegistration(RequestMethod requestMethod, String pathPattern, HandlerMethod handlerMethod) {
            this.requestMethod = requestMethod;
            this.pathPattern = pathPattern;
            this.handlerMethod = handlerMethod;
        }

        /**
         * 获取 HTTP 请求方法。
         *
         * @return HTTP 请求方法
         */
        private RequestMethod getRequestMethod() {
            return requestMethod;
        }

        /**
         * 获取 Controller 方法。
         *
         * @return HandlerMethod
         */
        private HandlerMethod getHandlerMethod() {
            return handlerMethod;
        }

        /**
         * 判断是否是同一条映射。
         *
         * @param other 另一条注册信息
         * @return 相同返回 true
         */
        private boolean hasSameMapping(HandlerRegistration other) {
            return requestMethod == other.requestMethod && pathPattern.equals(other.pathPattern);
        }

        /**
         * 匹配路径并提取变量。
         *
         * @param path 请求路径
         * @return 匹配成功返回变量 Map，失败返回 null
         */
        private Map<String, String> matchPath(String path) {
            String[] patternParts = split(pathPattern);
            String[] pathParts = split(path);
            if (patternParts.length != pathParts.length) {
                return null;
            }

            Map<String, String> variables = new LinkedHashMap<>();
            for (int i = 0; i < patternParts.length; i++) {
                String patternPart = patternParts[i];
                String pathPart = pathParts[i];
                if (isVariable(patternPart)) {
                    variables.put(patternPart.substring(1, patternPart.length() - 1), pathPart);
                    continue;
                }
                if (!patternPart.equals(pathPart)) {
                    return null;
                }
            }
            return variables;
        }

        /**
         * 拆分路径。
         *
         * @param path 路径
         * @return 路径片段
         */
        private String[] split(String path) {
            if ("/".equals(path)) {
                return new String[0];
            }
            return path.substring(1).split("/");
        }

        /**
         * 判断路径片段是否是变量。
         *
         * @param part 路径片段
         * @return 是变量返回 true
         */
        private boolean isVariable(String part) {
            return part.startsWith("{") && part.endsWith("}") && part.length() > 2;
        }

        /**
         * 返回映射文本，方便异常信息阅读。
         *
         * @return 映射文本
         */
        @Override
        public String toString() {
            return requestMethod + " " + pathPattern;
        }
    }
}
