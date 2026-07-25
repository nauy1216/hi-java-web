package com.example.minispringmvc.servlet;

import com.example.minispring.annotation.ComponentScan;
import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispring.context.ApplicationContext;
import com.example.minispring.context.env.ConversionService;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.exception.BadRequestException;
import com.example.minispringmvc.exception.ExceptionHandlerExceptionResolver;
import com.example.minispringmvc.exception.HttpRequestMethodNotSupportedException;
import com.example.minispringmvc.exception.NoHandlerFoundException;
import com.example.minispringmvc.handler.HandlerAdapter;
import com.example.minispringmvc.handler.HandlerMapping;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.handler.SimpleHandlerMapping;
import com.example.minispringmvc.response.JacksonJsonSerializer;
import com.example.minispringmvc.response.ReturnValueHandlerComposite;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * mini-spring-mvc 的前端控制器。
 *
 * <p>DispatcherServlet 是 MVC 框架的总入口。Tomcat 收到 HTTP 请求后，会把请求交给
 * DispatcherServlet；DispatcherServlet 再负责找到 Controller 方法、调用它、写回响应。</p>
 *
 * <p>这一版只实现最小闭环：</p>
 *
 * <ol>
 *   <li>启动 mini-spring 容器</li>
 *   <li>扫描 Controller 映射</li>
 *   <li>支持 GET / POST 分发</li>
 *   <li>支持 {@code @RequestParam} 参数绑定</li>
 *   <li>支持 {@code @ResponseBody} 字符串响应</li>
 * </ol>
 */
// DispatcherServlet 是 mini-spring-mvc 的总入口，所有匹配到它的 HTTP 请求都会进入这里。
public class DispatcherServlet extends HttpServlet {
    /**
     * web.xml 中配置 mini-spring 配置类的参数名。
     */
    // 定义 web.xml 中配置 mini-spring 配置类的 init-param 名称。
    public static final String CONTEXT_CONFIG_CLASS_PARAM = "contextConfigClass";

    /**
     * web.xml 中配置 Controller 扫描包的参数名。
     *
     * <p>如果没有配置，会尝试读取配置类上的 {@code @ComponentScan}。</p>
     */
    // 定义 web.xml 中配置 Controller 扫描包的 init-param 名称。
    public static final String SCAN_BASE_PACKAGE_PARAM = "scanBasePackage";

    // 保存 mini-spring 容器，Controller、Service、Repository 都从这里获取。
    private ApplicationContext applicationContext;
    // 保存请求映射器，负责根据 HTTP 方法和路径找到 Controller 方法。
    private HandlerMapping handlerMapping;
    // 保存方法调用适配器，负责解析参数并调用 Controller 方法。
    private HandlerAdapter handlerAdapter;
    // 保存返回值处理器组合对象，负责把 Controller 返回值写入响应。
    private ReturnValueHandlerComposite returnValueHandlers;
    // 保存异常处理器解析器，负责执行 Controller 内部的 @ExceptionHandler 方法。
    private ExceptionHandlerExceptionResolver exceptionResolver;
    // 保存 JSON 序列化器，用于统一错误响应输出。
    private final JacksonJsonSerializer jsonSerializer = new JacksonJsonSerializer();
    // 标记 ApplicationContext 是否由当前 DispatcherServlet 自己创建。
    private boolean ownsApplicationContext;

    /**
     * Servlet 容器调用的初始化入口。
     *
     * @param config Servlet 配置
     * @throws ServletException 初始化失败时抛出
     */
    @Override
    // Tomcat 创建 Servlet 后会调用这个初始化方法。
    public void init(ServletConfig config) throws ServletException {
        // 先让父类 HttpServlet 保存 ServletConfig 等基础信息。
        super.init(config);
        // 从 web.xml 的 init-param 中解析 mini-spring 配置类。
        Class<?> configClass = resolveConfigClass(config);
        // 解析 Controller 扫描包；如果 web.xml 没配，就从 @ComponentScan 读取。
        String basePackage = resolveBasePackage(config, configClass);
        // 创建 mini-spring 容器，完成 Bean 扫描、创建和依赖注入。
        this.applicationContext = new AnnotationConfigApplicationContext(configClass);
        // 标记这个容器由当前 Servlet 创建，因此 destroy 时也由当前 Servlet 关闭。
        this.ownsApplicationContext = true;
        // 创建 HandlerMapping，启动时扫描 Controller 方法并建立路径映射。
        this.handlerMapping = new SimpleHandlerMapping(applicationContext, basePackage);
        // 创建 HandlerAdapter，并把 mini-spring 中的 ConversionService 交给参数绑定逻辑使用。
        this.handlerAdapter = new HandlerAdapter(applicationContext.getBean(ConversionService.class));
        // 创建默认返回值处理器，例如 String、JSON、ModelAndView。
        this.returnValueHandlers = ReturnValueHandlerComposite.defaultHandlers();
        // 创建异常处理解析器，用于支持 Controller 内部的 @ExceptionHandler。
        this.exceptionResolver = new ExceptionHandlerExceptionResolver(returnValueHandlers);
    }

    /**
     * 测试或嵌入式场景使用的初始化方法。
     *
     * <p>传入外部 ApplicationContext 时，DispatcherServlet 不负责关闭它。</p>
     *
     * @param applicationContext 外部 mini-spring 容器
     * @param basePackage Controller 扫描包
     */
    // 测试或嵌入式场景可以直接传入已经创建好的 ApplicationContext。
    public void init(ApplicationContext applicationContext, String basePackage) {
        // 保存外部传进来的 mini-spring 容器。
        this.applicationContext = applicationContext;
        // 外部传入的容器不由当前 Servlet 关闭，避免误关调用方仍在使用的容器。
        this.ownsApplicationContext = false;
        // 使用传入的容器和扫描包创建请求映射器。
        this.handlerMapping = new SimpleHandlerMapping(applicationContext, basePackage);
        // 使用容器里的 ConversionService 创建方法调用适配器。
        this.handlerAdapter = new HandlerAdapter(applicationContext.getBean(ConversionService.class));
        // 创建默认返回值处理器组合对象。
        this.returnValueHandlers = ReturnValueHandlerComposite.defaultHandlers();
        // 创建异常处理器解析器。
        this.exceptionResolver = new ExceptionHandlerExceptionResolver(returnValueHandlers);
    }

    /**
     * 统一处理 HTTP 请求。
     *
     * <p>这里覆盖 service，而不是分别只写 doGet/doPost，是为了把 GET、POST 的公共流程集中到一起。
     * 后续扩展 PUT、DELETE 时也只需要在这个入口继续判断。</p>
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写响应失败时抛出
     */
    @Override
    // Tomcat 每收到一个 HTTP 请求，就会调用 service 方法。
    protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 先设置响应编码，避免中文响应乱码。
        prepareResponse(response);
        // 外层 try 负责把框架级异常转换成统一 HTTP 错误响应。
        try {
            // 把 Servlet API 中的请求方法字符串转换成框架内部枚举。
            RequestMethod requestMethod = resolveRequestMethod(request);
            // 从 requestURI 中去掉 contextPath，得到 MVC 真正用于匹配的路径。
            String lookupPath = resolveLookupPath(request);
            // 根据请求方法和路径找到对应的 Controller 方法。
            HandlerMethod handlerMethod = handlerMapping.getHandler(requestMethod, lookupPath);
            // 内层 try 专门包住 Controller 调用，方便先尝试 @ExceptionHandler。
            try {
                // 解析参数并调用 Controller 方法，拿到返回值。
                Object returnValue = handlerAdapter.handle(handlerMethod, request, response);
                // 把 Controller 返回值写入 HTTP 响应。
                returnValueHandlers.handleReturnValue(returnValue, handlerMethod, request, response);
            } catch (Exception ex) {
                // 如果 Controller 抛异常，先尝试交给当前 Controller 的 @ExceptionHandler 方法处理。
                if (!exceptionResolver.resolveException(ex, handlerMethod, request, response)) {
                    // 如果没有匹配的 @ExceptionHandler，就把异常继续抛给外层统一 500 处理。
                    throw ex;
                }
            }
        } catch (NoHandlerFoundException ex) {
            // 没有任何 Controller 方法匹配当前路径时，返回 404。
            writeError(response, HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
        } catch (HttpRequestMethodNotSupportedException ex) {
            // 路径存在但 HTTP 方法不支持时，返回 405。
            writeError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, ex.getMessage());
        } catch (BadRequestException ex) {
            // 请求参数、请求体等客户端输入有问题时，返回 400。
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (Exception ex) {
            // 其他未预期异常统一视为服务器内部错误，返回 500。
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ex.getMessage());
        }
    }

    /**
     * 销毁 Servlet。
     *
     * <p>如果 ApplicationContext 是 DispatcherServlet 自己创建的，则在这里关闭容器，
     * 触发 mini-spring 中的 DisposableBean 等销毁逻辑。</p>
     */
    @Override
    // Tomcat 卸载或关闭 Servlet 时会调用 destroy。
    public void destroy() {
        // 只有当前 Servlet 自己创建的容器，才应该由当前 Servlet 负责关闭。
        if (ownsApplicationContext && applicationContext != null) {
            // 关闭 mini-spring 容器，触发 DisposableBean 等销毁逻辑。
            applicationContext.close();
        }
    }

    /**
     * 解析 mini-spring 配置类。
     *
     * @param config Servlet 配置
     * @return 配置类
     * @throws ServletException 参数缺失或类不存在时抛出
     */
    // 从 ServletConfig 中解析 mini-spring 配置类。
    private Class<?> resolveConfigClass(ServletConfig config) throws ServletException {
        // 读取 web.xml 里的 contextConfigClass 参数。
        String configClassName = config.getInitParameter(CONTEXT_CONFIG_CLASS_PARAM);
        // 如果没有配置，则 DispatcherServlet 无法知道应该启动哪个 mini-spring 配置类。
        if (configClassName == null || configClassName.isBlank()) {
            // 抛出 ServletException，让 Tomcat 启动阶段就暴露配置错误。
            throw new ServletException("Missing init-param: " + CONTEXT_CONFIG_CLASS_PARAM);
        }
        // 尝试根据类名加载配置类。
        try {
            // 使用当前线程上下文类加载器默认路径加载配置类。
            return Class.forName(configClassName);
        } catch (ClassNotFoundException ex) {
            // 配置类名写错或 classpath 中不存在该类时，包装成 ServletException。
            throw new ServletException("Cannot load context config class: " + configClassName, ex);
        }
    }

    /**
     * 解析 Controller 扫描包。
     *
     * @param config Servlet 配置
     * @param configClass mini-spring 配置类
     * @return 扫描包
     * @throws ServletException 未配置且配置类没有 ComponentScan 时抛出
     */
    // 解析 Controller 扫描包。
    private String resolveBasePackage(ServletConfig config, Class<?> configClass) throws ServletException {
        // 优先读取 web.xml 中的 scanBasePackage 参数。
        String basePackage = config.getInitParameter(SCAN_BASE_PACKAGE_PARAM);
        // 如果 web.xml 显式配置了扫描包，就直接使用它。
        if (basePackage != null && !basePackage.isBlank()) {
            // 返回显式配置的 Controller 扫描包。
            return basePackage;
        }

        // 如果 web.xml 没配置，就读取配置类上的 @ComponentScan。
        ComponentScan componentScan = configClass.getAnnotation(ComponentScan.class);
        // 如果两个地方都没有扫描包，框架就不知道该扫描哪些 Controller。
        if (componentScan == null || componentScan.value().isBlank()) {
            // 抛出 ServletException，提示使用者补充 scanBasePackage 或 @ComponentScan。
            throw new ServletException("Missing init-param " + SCAN_BASE_PACKAGE_PARAM
                    + " or @ComponentScan on " + configClass.getName());
        }
        // 返回 @ComponentScan 中声明的包名。
        return componentScan.value();
    }

    /**
     * 设置响应的基础编码。
     *
     * @param response HTTP 响应
     */
    // 设置响应基础属性。
    private void prepareResponse(HttpServletResponse response) {
        // 设置字符编码为 UTF-8，避免中文内容写入响应时乱码。
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    }

    /**
     * 把 Servlet 的请求方法字符串转换成框架内部枚举。
     *
     * @param request HTTP 请求
     * @return 请求方法枚举
     */
    // 把 Servlet 请求方法转换成 mini-spring-mvc 内部枚举。
    private RequestMethod resolveRequestMethod(HttpServletRequest request) {
        // 如果浏览器发来 GET 请求，就返回 RequestMethod.GET。
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            // 返回 GET 枚举值。
            return RequestMethod.GET;
        }
        // 如果客户端发来 POST 请求，就返回 RequestMethod.POST。
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            // 返回 POST 枚举值。
            return RequestMethod.POST;
        }
        // 当前教学版只支持 GET 和 POST，其他方法先返回 405。
        throw new HttpRequestMethodNotSupportedException("Only GET and POST are supported, actual: "
                + request.getMethod());
    }

    /**
     * 解析用于匹配 Controller 的路径。
     *
     * <p>Tomcat 中 requestURI 包含 contextPath，例如部署名是 /demo，
     * 浏览器访问 /demo/hello 时 requestURI 是 /demo/hello，contextPath 是 /demo。
     * MVC 框架真正用于匹配的路径应该是 /hello。</p>
     *
     * @param request HTTP 请求
     * @return MVC 查找路径
     */
    // 解析真正用于 HandlerMapping 匹配的请求路径。
    private String resolveLookupPath(HttpServletRequest request) {
        // requestURI 是完整应用内路径，例如 /mini-spring-mvc-example/api/students。
        String requestUri = request.getRequestURI();
        // contextPath 是 Web 应用部署路径，例如 /mini-spring-mvc-example。
        String contextPath = request.getContextPath();
        // 如果 requestURI 以 contextPath 开头，需要去掉应用名前缀。
        if (contextPath != null && !contextPath.isBlank() && requestUri.startsWith(contextPath)) {
            // 去掉 contextPath 后再规范化，得到 /api/students 这种 Controller 路径。
            return normalizePath(requestUri.substring(contextPath.length()));
        }
        // 如果没有 contextPath，直接规范化 requestURI。
        return normalizePath(requestUri);
    }

    /**
     * 写错误响应。
     *
     * @param response HTTP 响应
     * @param status HTTP 状态码
     * @param message 错误信息
     * @throws IOException 写响应失败时抛出
     */
    // 写统一错误响应。
    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        // 设置 HTTP 状态码，例如 404、405、400、500。
        response.setStatus(status);
        // 错误响应统一使用 JSON 格式。
        response.setContentType("application/json;charset=UTF-8");
        // 构造错误响应体并用 Jackson 写成 JSON 字符串。
        response.getWriter().write(jsonSerializer.toJson(errorBody(status, message)));
    }

    /**
     * 创建统一错误响应体。
     *
     * @param status HTTP 状态码
     * @param message 错误信息
     * @return 错误响应 Map
     */
    // 创建统一错误响应体 Map。
    private Map<String, Object> errorBody(int status, String message) {
        // 使用 LinkedHashMap 保持 JSON 字段顺序，便于测试和阅读。
        Map<String, Object> body = new LinkedHashMap<>();
        // 写入 HTTP 状态码。
        body.put("status", status);
        // 写入错误消息；如果消息为空，则使用空字符串。
        body.put("message", message == null ? "" : message);
        // 返回错误响应体。
        return body;
    }

    /**
     * 规范化请求路径。
     *
     * @param path 原始路径
     * @return 标准路径
     */
    // 规范化路径字符串。
    private String normalizePath(String path) {
        // 空路径统一当成根路径。
        if (path == null || path.isBlank()) {
            // 返回根路径。
            return "/";
        }
        // 先保留原始路径到局部变量，后续逐步修正。
        String normalized = path;
        // 如果路径没有以 / 开头，就补上 /。
        if (!normalized.startsWith("/")) {
            // 拼出标准绝对路径。
            normalized = "/" + normalized;
        }
        // 如果不是根路径且以 / 结尾，就去掉末尾 /，避免 /api 和 /api/ 匹配不一致。
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            // 截掉最后一个斜杠。
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        // 返回标准化后的路径。
        return normalized;
    }
}
