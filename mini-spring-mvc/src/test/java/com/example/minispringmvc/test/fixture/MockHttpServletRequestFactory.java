package com.example.minispringmvc.test.fixture;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.StringReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试用 HttpServletRequest 工厂。
 *
 * <p>为了不引入 Spring Test 或 Mockito，这里使用 JDK 动态代理创建一个很小的 request。
 * 它只实现当前测试需要的方法：{@code getMethod()} 和 {@code getParameter()}。</p>
 */
public final class MockHttpServletRequestFactory {
    /**
     * 工具类不需要创建实例。
     */
    private MockHttpServletRequestFactory() {
    }

    /**
     * 创建 GET 请求。
     *
     * @param parameters 请求参数
     * @return request 代理对象
     */
    public static HttpServletRequest get(Map<String, String> parameters) {
        return create("GET", "", "/", parameters, "");
    }

    /**
     * 创建带请求路径的 GET 请求。
     *
     * @param requestUri 请求 URI
     * @param parameters 请求参数
     * @return request 代理对象
     */
    public static HttpServletRequest get(String requestUri, Map<String, String> parameters) {
        return create("GET", "", requestUri, parameters, "");
    }

    /**
     * 创建 POST 请求。
     *
     * @param parameters 请求参数
     * @param body 请求体
     * @return request 代理对象
     */
    public static HttpServletRequest post(Map<String, String> parameters, String body) {
        return create("POST", "", "/", parameters, body);
    }

    /**
     * 创建带请求路径的 POST 请求。
     *
     * @param requestUri 请求 URI
     * @param parameters 请求参数
     * @param body 请求体
     * @return request 代理对象
     */
    public static HttpServletRequest post(String requestUri, Map<String, String> parameters, String body) {
        return create("POST", "", requestUri, parameters, body);
    }

    /**
     * 创建指定方法和路径的请求。
     *
     * @param httpMethod HTTP 方法
     * @param requestUri 请求 URI
     * @param parameters 请求参数
     * @return request 代理对象
     */
    public static HttpServletRequest request(String httpMethod, String requestUri, Map<String, String> parameters) {
        return create(httpMethod, "", requestUri, parameters, "");
    }

    /**
     * 创建指定方法的请求。
     *
     * @param httpMethod HTTP 方法
     * @param parameters 请求参数
     * @return request 代理对象
     */
    private static HttpServletRequest create(String httpMethod,
                                             String contextPath,
                                             String requestUri,
                                             Map<String, String> parameters,
                                             String body) {
        InvocationHandler handler = new RequestInvocationHandler(httpMethod, contextPath, requestUri, parameters, body);
        return (HttpServletRequest) Proxy.newProxyInstance(
                MockHttpServletRequestFactory.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                handler);
    }

    /**
     * request 方法调用处理器。
     */
    private static final class RequestInvocationHandler implements InvocationHandler {
        private final String httpMethod;
        private final String contextPath;
        private final String requestUri;
        private final Map<String, String> parameters;
        private final String body;
        private final Map<String, Object> attributes = new LinkedHashMap<>();

        /**
         * 创建调用处理器。
         *
         * @param httpMethod HTTP 方法
         * @param parameters 请求参数
         */
        private RequestInvocationHandler(String httpMethod,
                                         String contextPath,
                                         String requestUri,
                                         Map<String, String> parameters,
                                         String body) {
            this.httpMethod = httpMethod;
            this.contextPath = contextPath;
            this.requestUri = requestUri;
            this.parameters = parameters;
            this.body = body;
        }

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
            if ("getMethod".equals(method.getName())) {
                return httpMethod;
            }
            if ("getParameter".equals(method.getName())) {
                return parameters.get((String) args[0]);
            }
            if ("getRequestURI".equals(method.getName())) {
                return requestUri;
            }
            if ("getContextPath".equals(method.getName())) {
                return contextPath;
            }
            if ("getReader".equals(method.getName())) {
                return new BufferedReader(new StringReader(body));
            }
            if ("setAttribute".equals(method.getName())) {
                attributes.put((String) args[0], args[1]);
                return null;
            }
            if ("getAttribute".equals(method.getName())) {
                return attributes.get((String) args[0]);
            }
            if ("toString".equals(method.getName())) {
                return "MockHttpServletRequest";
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
            if (returnType == byte.class) {
                return (byte) 0;
            }
            if (returnType == short.class) {
                return (short) 0;
            }
            if (returnType == int.class) {
                return 0;
            }
            if (returnType == long.class) {
                return 0L;
            }
            if (returnType == float.class) {
                return 0F;
            }
            if (returnType == double.class) {
                return 0D;
            }
            if (returnType == char.class) {
                return '\0';
            }
            return null;
        }
    }
}
