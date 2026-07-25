package com.example.minispringmvc.handler;

import com.example.minispringmvc.annotation.ResponseBody;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controller 方法描述对象。
 *
 * <p>真实请求进来时，框架不能只知道“调用哪个方法”，还要知道这个方法属于哪个 Bean、
 * 是否需要直接写响应体等元数据。HandlerMethod 就是用来保存这些信息的小对象。</p>
 */
public final class HandlerMethod {
    // 保存真正被调用的 Controller Bean 实例，后面反射调用方法时需要它作为目标对象。
    private final Object bean;
    // 保存 Controller 的原始 Class，方便判断类上是否有 @ResponseBody 等注解。
    private final Class<?> beanType;
    // 保存要执行的 Controller 方法，例如 StudentController#listStudents。
    private final Method method;
    // 保存当前请求从路径模板中解析出来的变量，例如 /students/{id} 中的 id。
    private final Map<String, String> pathVariables;

    /**
     * 创建 Controller 方法描述。
     *
     * @param bean Controller Bean 实例
     * @param beanType Controller 原始类型
     * @param method 处理请求的方法
     */
    public HandlerMethod(Object bean, Class<?> beanType, Method method) {
        // 默认没有路径变量，所以委托给另一个构造器，并传入空 Map。
        this(bean, beanType, method, Collections.emptyMap());
    }

    /**
     * 创建带路径变量的 Controller 方法描述。
     *
     * @param bean Controller Bean 实例
     * @param beanType Controller 原始类型
     * @param method 处理请求的方法
     * @param pathVariables 当前请求匹配出来的路径变量
     */
    public HandlerMethod(Object bean, Class<?> beanType, Method method, Map<String, String> pathVariables) {
        // 保存 Controller Bean，后续 method.invoke 需要用到。
        this.bean = bean;
        // 保存 Controller 类型，后续判断类级别注解时需要用到。
        this.beanType = beanType;
        // 保存 Controller 方法，后续由 HandlerAdapter 完成参数绑定后再调用。
        this.method = method;
        // 复制一份路径变量并包装成不可修改 Map，避免外部修改影响当前请求。
        this.pathVariables = Collections.unmodifiableMap(new LinkedHashMap<>(pathVariables));
        // 允许调用 private/protected 方法，降低学习项目对方法可见性的限制。
        this.method.setAccessible(true);
    }

    /**
     * 获取 Controller Bean 实例。
     *
     * @return Controller Bean
     */
    public Object getBean() {
        // 返回 Controller Bean 实例。
        return bean;
    }

    /**
     * 获取 Controller 原始类型。
     *
     * @return Controller 类型
     */
    public Class<?> getBeanType() {
        // 返回 Controller 的 Class 对象。
        return beanType;
    }

    /**
     * 获取处理请求的方法。
     *
     * @return 方法对象
     */
    public Method getMethod() {
        // 返回当前 HandlerMethod 包装的反射方法。
        return method;
    }

    /**
     * 获取当前请求的路径变量。
     *
     * @param name 变量名
     * @return 变量值，找不到返回 null
     */
    public String getPathVariable(String name) {
        // 根据变量名从当前请求的路径变量表中取值。
        return pathVariables.get(name);
    }

    /**
     * 基于同一个 Controller 方法创建一个带路径变量的新 HandlerMethod。
     *
     * <p>HandlerMapping 注册阶段保存的是模板方法，例如 {@code /students/{id}}。
     * 每次真实请求进来时匹配出来的 id 都可能不同，所以需要复制一个带本次变量值的对象。</p>
     *
     * @param variables 当前请求匹配出的路径变量
     * @return 新 HandlerMethod
     */
    public HandlerMethod withPathVariables(Map<String, String> variables) {
        // 用同一个 Bean、同一个方法创建新对象，只替换为本次请求解析出的路径变量。
        return new HandlerMethod(bean, beanType, method, variables);
    }

    /**
     * 判断返回值是否应该直接写入响应体。
     *
     * <p>方法上的 {@code @ResponseBody} 优先；如果整个 Controller 类上标了
     * {@code @ResponseBody}，那么类中所有接口都默认直接返回响应体。</p>
     *
     * @return 需要直接写响应体返回 true
     */
    public boolean isResponseBody() {
        // 方法或类上只要有一个 @ResponseBody，就认为返回值要直接写入 HTTP 响应体。
        return method.isAnnotationPresent(ResponseBody.class) || beanType.isAnnotationPresent(ResponseBody.class);
    }

    /**
     * 反射调用 Controller 方法。
     *
     * @return 方法返回值
     */
    public Object invoke(Object... args) {
        // 反射调用可能抛出受检异常，所以这里统一包装处理。
        try {
            // 用保存的 Controller Bean 作为目标对象，并传入已经绑定好的方法参数。
            return method.invoke(bean, args);
        } catch (IllegalAccessException ex) {
            // 如果方法不可访问，说明框架反射调用失败，包装成运行时异常抛出。
            throw new IllegalStateException("Cannot access handler method: " + method, ex);
        } catch (InvocationTargetException ex) {
            // InvocationTargetException 是反射调用外壳，真正的业务异常在 targetException 中。
            Throwable targetException = ex.getTargetException();
            // 如果 Controller 本身抛出运行时异常，保持原异常类型继续向上抛。
            if (targetException instanceof RuntimeException) {
                // 直接抛出原始 RuntimeException，方便异常解析器识别。
                throw (RuntimeException) targetException;
            }
            // 如果 Controller 本身抛出 Error，也保持原样向上抛。
            if (targetException instanceof Error) {
                // Error 通常表示严重问题，不在这里吞掉或转换。
                throw (Error) targetException;
            }
            // 其他受检异常统一包装为 IllegalStateException。
            throw new IllegalStateException("Handler method threw checked exception: " + method, targetException);
        }
    }
}
