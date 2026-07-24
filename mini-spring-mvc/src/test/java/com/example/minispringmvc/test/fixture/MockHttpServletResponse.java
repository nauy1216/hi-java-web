package com.example.minispringmvc.test.fixture;

import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 测试用 HttpServletResponse。
 *
 * <p>为了避免引入 Mockito，这里同样使用 JDK 动态代理。
 * 测试代码可以通过这个包装对象读取 status、contentType 和 body。</p>
 */
public final class MockHttpServletResponse {
    private final ResponseInvocationHandler handler = new ResponseInvocationHandler();
    private final HttpServletResponse servletResponse = (HttpServletResponse) Proxy.newProxyInstance(
            MockHttpServletResponse.class.getClassLoader(),
            new Class<?>[]{HttpServletResponse.class},
            handler);

    /**
     * 获取代理出来的 Servlet 响应对象。
     *
     * @return HttpServletResponse
     */
    public HttpServletResponse servletResponse() {
        return servletResponse;
    }

    /**
     * 获取响应状态码。
     *
     * @return 状态码
     */
    public int getStatus() {
        return handler.status;
    }

    /**
     * 获取响应 Content-Type。
     *
     * @return Content-Type
     */
    public String getContentType() {
        return handler.contentType;
    }

    /**
     * 获取响应体。
     *
     * @return 响应体文本
     */
    public String getBody() {
        handler.writer.flush();
        return handler.body.toString();
    }

    /**
     * response 方法调用处理器。
     */
    private static final class ResponseInvocationHandler implements InvocationHandler {
        private int status = HttpServletResponse.SC_OK;
        private String contentType;
        private final StringWriter body = new StringWriter();
        private final PrintWriter writer = new PrintWriter(body);

        /**
         * 处理代理方法调用。
         *
         * @param proxy 代理对象
         * @param method 被调用的方法
         * @param args 方法参数
         * @return 方法返回值
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if ("setStatus".equals(method.getName())) {
                status = (Integer) args[0];
                return null;
            }
            if ("getStatus".equals(method.getName())) {
                return status;
            }
            if ("setContentType".equals(method.getName())) {
                contentType = (String) args[0];
                return null;
            }
            if ("getContentType".equals(method.getName())) {
                return contentType;
            }
            if ("getWriter".equals(method.getName())) {
                return writer;
            }
            if ("toString".equals(method.getName())) {
                return "MockHttpServletResponse";
            }
            return defaultValue(method.getReturnType());
        }

        /**
         * 返回未实现方法的默认值。
         *
         * @param returnType 返回类型
         * @return 默认值
         */
        private Object defaultValue(Class<?> returnType) {
            if (!returnType.isPrimitive()) {
                return null;
            }
            if (returnType == boolean.class) {
                return false;
            }
            if (returnType == int.class) {
                return 0;
            }
            if (returnType == long.class) {
                return 0L;
            }
            if (returnType == double.class) {
                return 0D;
            }
            if (returnType == float.class) {
                return 0F;
            }
            if (returnType == byte.class) {
                return (byte) 0;
            }
            if (returnType == short.class) {
                return (short) 0;
            }
            if (returnType == char.class) {
                return '\0';
            }
            return null;
        }
    }
}
