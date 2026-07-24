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
public class DispatcherServlet extends HttpServlet {
    /**
     * web.xml 中配置 mini-spring 配置类的参数名。
     */
    public static final String CONTEXT_CONFIG_CLASS_PARAM = "contextConfigClass";

    /**
     * web.xml 中配置 Controller 扫描包的参数名。
     *
     * <p>如果没有配置，会尝试读取配置类上的 {@code @ComponentScan}。</p>
     */
    public static final String SCAN_BASE_PACKAGE_PARAM = "scanBasePackage";

    private ApplicationContext applicationContext;
    private HandlerMapping handlerMapping;
    private HandlerAdapter handlerAdapter;
    private ReturnValueHandlerComposite returnValueHandlers;
    private ExceptionHandlerExceptionResolver exceptionResolver;
    private final JacksonJsonSerializer jsonSerializer = new JacksonJsonSerializer();
    private boolean ownsApplicationContext;

    /**
     * Servlet 容器调用的初始化入口。
     *
     * @param config Servlet 配置
     * @throws ServletException 初始化失败时抛出
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        Class<?> configClass = resolveConfigClass(config);
        String basePackage = resolveBasePackage(config, configClass);
        this.applicationContext = new AnnotationConfigApplicationContext(configClass);
        this.ownsApplicationContext = true;
        this.handlerMapping = new SimpleHandlerMapping(applicationContext, basePackage);
        this.handlerAdapter = new HandlerAdapter(applicationContext.getBean(ConversionService.class));
        this.returnValueHandlers = ReturnValueHandlerComposite.defaultHandlers();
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
    public void init(ApplicationContext applicationContext, String basePackage) {
        this.applicationContext = applicationContext;
        this.ownsApplicationContext = false;
        this.handlerMapping = new SimpleHandlerMapping(applicationContext, basePackage);
        this.handlerAdapter = new HandlerAdapter(applicationContext.getBean(ConversionService.class));
        this.returnValueHandlers = ReturnValueHandlerComposite.defaultHandlers();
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
    protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepareResponse(response);
        try {
            RequestMethod requestMethod = resolveRequestMethod(request);
            String lookupPath = resolveLookupPath(request);
            HandlerMethod handlerMethod = handlerMapping.getHandler(requestMethod, lookupPath);
            try {
                Object returnValue = handlerAdapter.handle(handlerMethod, request, response);
                returnValueHandlers.handleReturnValue(returnValue, handlerMethod, request, response);
            } catch (Exception ex) {
                if (!exceptionResolver.resolveException(ex, handlerMethod, request, response)) {
                    throw ex;
                }
            }
        } catch (NoHandlerFoundException ex) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
        } catch (HttpRequestMethodNotSupportedException ex) {
            writeError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, ex.getMessage());
        } catch (BadRequestException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (Exception ex) {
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
    public void destroy() {
        if (ownsApplicationContext && applicationContext != null) {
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
    private Class<?> resolveConfigClass(ServletConfig config) throws ServletException {
        String configClassName = config.getInitParameter(CONTEXT_CONFIG_CLASS_PARAM);
        if (configClassName == null || configClassName.isBlank()) {
            throw new ServletException("Missing init-param: " + CONTEXT_CONFIG_CLASS_PARAM);
        }
        try {
            return Class.forName(configClassName);
        } catch (ClassNotFoundException ex) {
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
    private String resolveBasePackage(ServletConfig config, Class<?> configClass) throws ServletException {
        String basePackage = config.getInitParameter(SCAN_BASE_PACKAGE_PARAM);
        if (basePackage != null && !basePackage.isBlank()) {
            return basePackage;
        }

        ComponentScan componentScan = configClass.getAnnotation(ComponentScan.class);
        if (componentScan == null || componentScan.value().isBlank()) {
            throw new ServletException("Missing init-param " + SCAN_BASE_PACKAGE_PARAM
                    + " or @ComponentScan on " + configClass.getName());
        }
        return componentScan.value();
    }

    /**
     * 设置响应的基础编码。
     *
     * @param response HTTP 响应
     */
    private void prepareResponse(HttpServletResponse response) {
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    }

    /**
     * 把 Servlet 的请求方法字符串转换成框架内部枚举。
     *
     * @param request HTTP 请求
     * @return 请求方法枚举
     */
    private RequestMethod resolveRequestMethod(HttpServletRequest request) {
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return RequestMethod.GET;
        }
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            return RequestMethod.POST;
        }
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
    private String resolveLookupPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isBlank() && requestUri.startsWith(contextPath)) {
            return normalizePath(requestUri.substring(contextPath.length()));
        }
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
    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(jsonSerializer.toJson(errorBody(status, message)));
    }

    /**
     * 创建统一错误响应体。
     *
     * @param status HTTP 状态码
     * @param message 错误信息
     * @return 错误响应 Map
     */
    private Map<String, Object> errorBody(int status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("message", message == null ? "" : message);
        return body;
    }

    /**
     * 规范化请求路径。
     *
     * @param path 原始路径
     * @return 标准路径
     */
    private String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        String normalized = path;
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
