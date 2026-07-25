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
    // 保存所有 Controller 方法的注册信息，按扫描顺序依次匹配。
    private final List<HandlerRegistration> registrations = new ArrayList<>();

    /**
     * 创建请求映射器，并立即完成 Controller 扫描。
     *
     * @param applicationContext mini-spring 容器，Controller Bean 从这里获取
     * @param basePackage 要扫描的基础包名
     */
    public SimpleHandlerMapping(ApplicationContext applicationContext, String basePackage) {
        // 构造映射器时立即扫描 Controller，模拟 Spring MVC 启动阶段建立 HandlerMapping。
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
        // 先把外部传入的路径整理成统一格式，避免 /hello 和 hello 匹配结果不同。
        String normalizedPath = normalizePath(path);
        // 记录是否有路径匹配成功但 HTTP 方法不匹配，用来区分 404 和 405。
        boolean pathMatched = false;
        // 遍历启动时注册好的所有映射。
        for (HandlerRegistration registration : registrations) {
            // 尝试用当前注册项的路径模板匹配真实请求路径，并提取路径变量。
            Map<String, String> pathVariables = registration.matchPath(normalizedPath);
            // 返回 null 表示路径模板不匹配，继续尝试下一条映射。
            if (pathVariables == null) {
                // 当前注册项不适合处理这个路径，跳过。
                continue;
            }
            // 只要路径匹配过，就记录下来，后面如果方法不对可以抛 405。
            pathMatched = true;
            // 路径匹配后还要确认 HTTP 方法是否一致。
            if (registration.getRequestMethod() == requestMethod) {
                // 返回一个带有本次请求路径变量的 HandlerMethod。
                return registration.getHandlerMethod().withPathVariables(pathVariables);
            }
        }
        // 如果路径存在但请求方法不支持，说明应该返回 405 Method Not Allowed。
        if (pathMatched) {
            // 抛出方法不支持异常，交给异常解析器转换成 HTTP 响应。
            throw new HttpRequestMethodNotSupportedException("Request method " + requestMethod
                    + " is not supported for " + normalizedPath);
        }
        // 没有任何路径匹配，说明接口不存在，返回 404。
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
        // 返回当前映射表中注册项的数量。
        return registrations.size();
    }

    /**
     * 扫描并注册所有 Controller 方法。
     *
     * @param applicationContext mini-spring 容器
     * @param basePackage 扫描包名
     */
    private void registerHandlers(ApplicationContext applicationContext, String basePackage) {
        // 扫描指定包下的所有 Class。
        for (Class<?> candidate : ClassScanner.scan(basePackage)) {
            // 只处理标注了 @Controller 的类。
            Controller controller = candidate.getAnnotation(Controller.class);
            // 没有 @Controller 的类不是 Web 控制器，直接跳过。
            if (controller == null) {
                // 继续检查下一个候选类。
                continue;
            }

            // 根据 Controller 的 Bean 名称从 mini-spring 容器中拿到实例。
            Object controllerBean = applicationContext.getBean(resolveBeanName(candidate, controller));
            // 解析这个 Controller 中所有带映射注解的方法。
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
        // 读取类上的 @RequestMapping，用于声明统一的 URL 前缀。
        RequestMapping typeMapping = controllerType.getAnnotation(RequestMapping.class);
        // 如果类上没有 @RequestMapping，就认为类级别路径为空。
        String typePath = typeMapping == null ? "" : typeMapping.value();

        // 遍历当前 Controller 自己声明的所有方法。
        for (Method method : controllerType.getDeclaredMethods()) {
            // 解析方法上的 @RequestMapping、@GetMapping 或 @PostMapping。
            MappingInfo mappingInfo = resolveMappingInfo(method);
            // 没有映射注解的方法不是接口处理方法，跳过。
            if (mappingInfo == null) {
                // 继续检查下一个方法。
                continue;
            }

            // 合并类级别路径和方法级别路径，得到最终接口路径。
            String path = combinePath(typePath, mappingInfo.path);
            // @RequestMapping 可能支持多个 HTTP 方法，所以这里逐个注册。
            for (RequestMethod requestMethod : mappingInfo.requestMethods) {
                // 创建 HandlerMethod 并注册到映射表。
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
        // 把请求方法、标准路径和 Controller 方法包装成一条注册信息。
        HandlerRegistration registration = new HandlerRegistration(requestMethod, normalizePath(path), handlerMethod);
        // 注册前先检查是否已有相同 HTTP 方法和路径的映射。
        HandlerRegistration existing = findExistingRegistration(registration);
        // 如果存在重复映射，启动阶段就应该失败，避免运行时无法确定调用哪个方法。
        if (existing != null) {
            // 抛出清晰异常，指出冲突的两个 Controller 方法。
            throw new HandlerMappingException("Duplicate handler mapping for " + registration
                    + ": " + existing.getHandlerMethod().getMethod() + " and " + handlerMethod.getMethod());
        }
        // 没有冲突时，把注册信息加入映射表。
        registrations.add(registration);
    }

    /**
     * 查找重复映射。
     *
     * @param registration 新注册项
     * @return 已存在的注册项，找不到返回 null
     */
    private HandlerRegistration findExistingRegistration(HandlerRegistration registration) {
        // 遍历所有已注册映射。
        for (HandlerRegistration existing : registrations) {
            // 判断 HTTP 方法和路径模板是否完全相同。
            if (existing.hasSameMapping(registration)) {
                // 找到重复项后立即返回。
                return existing;
            }
        }
        // 没有找到重复项。
        return null;
    }

    /**
     * 解析方法上的映射注解。
     *
     * @param method Controller 方法
     * @return 映射信息，没有映射注解返回 null
     */
    private MappingInfo resolveMappingInfo(Method method) {
        // 获取方法上的通用 @RequestMapping。
        RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);
        // 获取方法上的快捷 GET 映射。
        GetMapping getMapping = method.getAnnotation(GetMapping.class);
        // 获取方法上的快捷 POST 映射。
        PostMapping postMapping = method.getAnnotation(PostMapping.class);
        // 统计当前方法一共声明了几个映射注解。
        int mappingCount = countMappings(requestMapping, getMapping, postMapping);
        // 一个映射注解都没有，说明这个方法不是接口方法。
        if (mappingCount == 0) {
            // 返回 null 让调用方跳过这个方法。
            return null;
        }
        // 一个方法同时声明多个映射注解会造成语义冲突。
        if (mappingCount > 1) {
            // 启动阶段直接抛错，提示使用者只能保留一个映射注解。
            throw new HandlerMappingException("Only one mapping annotation is allowed on " + method);
        }
        // 如果使用 @GetMapping，固定注册为 GET。
        if (getMapping != null) {
            // 返回 GET 映射信息。
            return new MappingInfo(getMapping.value(), new RequestMethod[]{RequestMethod.GET});
        }
        // 如果使用 @PostMapping，固定注册为 POST。
        if (postMapping != null) {
            // 返回 POST 映射信息。
            return new MappingInfo(postMapping.value(), new RequestMethod[]{RequestMethod.POST});
        }
        // 普通 @RequestMapping 支持显式声明多个 HTTP 方法。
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
        // 从 0 开始累计映射注解数量。
        int count = 0;
        // 如果存在 @RequestMapping，数量加 1。
        if (requestMapping != null) {
            // 记录一个映射注解。
            count++;
        }
        // 如果存在 @GetMapping，数量加 1。
        if (getMapping != null) {
            // 记录一个映射注解。
            count++;
        }
        // 如果存在 @PostMapping，数量加 1。
        if (postMapping != null) {
            // 记录一个映射注解。
            count++;
        }
        // 返回总数，供调用方判断没有映射或重复映射。
        return count;
    }

    /**
     * 解析 RequestMapping 支持的 HTTP 请求方法。
     *
     * @param requestMapping 方法上的 RequestMapping
     * @return 支持的请求方法
     */
    private RequestMethod[] resolveRequestMethods(RequestMapping requestMapping) {
        // 如果 @RequestMapping 没写 method，学习版约定为支持所有 RequestMethod。
        if (requestMapping.method().length == 0) {
            // 返回枚举中定义的全部请求方法。
            return RequestMethod.values();
        }
        // 如果写了 method，就按用户声明的请求方法注册。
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
        // @Controller("xxx") 显式指定 Bean 名称时优先使用注解值。
        if (!controller.value().isBlank()) {
            // 返回用户在注解中声明的名称。
            return controller.value();
        }
        // 没有显式名称时，使用类名首字母小写作为默认 Bean 名称。
        String simpleName = controllerType.getSimpleName();
        // 例如 StudentController 会解析成 studentController。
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
        // 标准化类级别路径。
        String left = normalizePath(typePath);
        // 标准化方法级别路径。
        String right = normalizePath(methodPath);
        // 如果类级别路径是根路径，最终路径直接使用方法级别路径。
        if ("/".equals(left)) {
            // 返回方法路径。
            return right;
        }
        // 如果方法级别路径是根路径，最终路径直接使用类级别路径。
        if ("/".equals(right)) {
            // 返回类路径。
            return left;
        }
        // 普通情况用 / 拼接后再次标准化，避免出现重复斜杠。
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
        // null、空字符串、空白字符串和根路径都统一成 /。
        if (path == null || path.isBlank() || "/".equals(path)) {
            // 返回标准根路径。
            return "/";
        }
        // 去掉路径前后的空白字符。
        String normalized = path.trim();
        // 如果路径没有以 / 开头，就补上 /。
        if (!normalized.startsWith("/")) {
            // 拼出标准的绝对路径格式。
            normalized = "/" + normalized;
        }
        // 连续斜杠会影响匹配，所以循环压缩成单个斜杠。
        while (normalized.contains("//")) {
            // 每轮替换一组重复斜杠。
            normalized = normalized.replace("//", "/");
        }
        // 非根路径末尾如果有 /，统一去掉，避免 /users 和 /users/ 被当成不同路径。
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            // 删除最后一个斜杠。
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        // 返回标准化后的路径。
        return normalized;
    }

    /**
     * 方法映射信息。
     */
    private static final class MappingInfo {
        // 保存方法级别路径。
        private final String path;
        // 保存当前方法支持的请求方法列表。
        private final RequestMethod[] requestMethods;

        /**
         * 创建映射信息。
         *
         * @param path 请求路径
         * @param requestMethods 支持的请求方法
         */
        private MappingInfo(String path, RequestMethod[] requestMethods) {
            // 记录请求路径。
            this.path = path;
            // 记录支持的 HTTP 方法。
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
        // 保存这条映射支持的 HTTP 请求方法。
        private final RequestMethod requestMethod;
        // 保存路径模板，可能包含 {id} 这样的路径变量。
        private final String pathPattern;
        // 保存路径命中后需要调用的 Controller 方法。
        private final HandlerMethod handlerMethod;

        /**
         * 创建注册信息。
         *
         * @param requestMethod HTTP 请求方法
         * @param pathPattern 路径模板
         * @param handlerMethod Controller 方法
         */
        private HandlerRegistration(RequestMethod requestMethod, String pathPattern, HandlerMethod handlerMethod) {
            // 记录 HTTP 请求方法。
            this.requestMethod = requestMethod;
            // 记录标准化后的路径模板。
            this.pathPattern = pathPattern;
            // 记录 Controller 方法描述对象。
            this.handlerMethod = handlerMethod;
        }

        /**
         * 获取 HTTP 请求方法。
         *
         * @return HTTP 请求方法
         */
        private RequestMethod getRequestMethod() {
            // 返回注册项支持的 HTTP 请求方法。
            return requestMethod;
        }

        /**
         * 获取 Controller 方法。
         *
         * @return HandlerMethod
         */
        private HandlerMethod getHandlerMethod() {
            // 返回注册项对应的 Controller 方法。
            return handlerMethod;
        }

        /**
         * 判断是否是同一条映射。
         *
         * @param other 另一条注册信息
         * @return 相同返回 true
         */
        private boolean hasSameMapping(HandlerRegistration other) {
            // 请求方法和路径模板都相同，才算重复映射。
            return requestMethod == other.requestMethod && pathPattern.equals(other.pathPattern);
        }

        /**
         * 匹配路径并提取变量。
         *
         * @param path 请求路径
         * @return 匹配成功返回变量 Map，失败返回 null
         */
        private Map<String, String> matchPath(String path) {
            // 把路径模板拆成多个片段，例如 /students/{id} -> students、{id}。
            String[] patternParts = split(pathPattern);
            // 把真实请求路径也拆成多个片段。
            String[] pathParts = split(path);
            // 片段数量不同，路径一定不匹配。
            if (patternParts.length != pathParts.length) {
                // 返回 null 表示匹配失败。
                return null;
            }

            // 用有序 Map 保存路径变量，方便调试时按出现顺序查看。
            Map<String, String> variables = new LinkedHashMap<>();
            // 逐段比较路径模板和真实路径。
            for (int i = 0; i < patternParts.length; i++) {
                // 取出当前模板片段。
                String patternPart = patternParts[i];
                // 取出当前真实路径片段。
                String pathPart = pathParts[i];
                // 如果模板片段是 {id} 这种变量，就接受任意真实片段。
                if (isVariable(patternPart)) {
                    // 去掉花括号后作为变量名，把真实路径片段作为变量值保存。
                    variables.put(patternPart.substring(1, patternPart.length() - 1), pathPart);
                    // 变量片段已经匹配成功，继续比较下一段。
                    continue;
                }
                // 普通片段必须完全相等。
                if (!patternPart.equals(pathPart)) {
                    // 有任意一段不相等就表示整条路径匹配失败。
                    return null;
                }
            }
            // 所有片段都匹配成功，返回解析出的路径变量。
            return variables;
        }

        /**
         * 拆分路径。
         *
         * @param path 路径
         * @return 路径片段
         */
        private String[] split(String path) {
            // 根路径没有任何有效片段。
            if ("/".equals(path)) {
                // 返回空数组，方便和其他路径统一比较片段数量。
                return new String[0];
            }
            // 去掉开头的 / 后按 / 拆分。
            return path.substring(1).split("/");
        }

        /**
         * 判断路径片段是否是变量。
         *
         * @param part 路径片段
         * @return 是变量返回 true
         */
        private boolean isVariable(String part) {
            // 约定 {name} 格式表示路径变量，并且变量名不能为空。
            return part.startsWith("{") && part.endsWith("}") && part.length() > 2;
        }

        /**
         * 返回映射文本，方便异常信息阅读。
         *
         * @return 映射文本
         */
        @Override
        public String toString() {
            // 拼成类似 GET /students/{id} 的文本，便于异常提示定位冲突映射。
            return requestMethod + " " + pathPattern;
        }
    }
}
