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
    private final Object bean;
    private final Class<?> beanType;
    private final Method method;
    private final Map<String, String> pathVariables;

    /**
     * 创建 Controller 方法描述。
     *
     * @param bean Controller Bean 实例
     * @param beanType Controller 原始类型
     * @param method 处理请求的方法
     */
    public HandlerMethod(Object bean, Class<?> beanType, Method method) {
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
        this.bean = bean;
        this.beanType = beanType;
        this.method = method;
        this.pathVariables = Collections.unmodifiableMap(new LinkedHashMap<>(pathVariables));
        this.method.setAccessible(true);
    }

    /**
     * 获取 Controller Bean 实例。
     *
     * @return Controller Bean
     */
    public Object getBean() {
        return bean;
    }

    /**
     * 获取 Controller 原始类型。
     *
     * @return Controller 类型
     */
    public Class<?> getBeanType() {
        return beanType;
    }

    /**
     * 获取处理请求的方法。
     *
     * @return 方法对象
     */
    public Method getMethod() {
        return method;
    }

    /**
     * 获取当前请求的路径变量。
     *
     * @param name 变量名
     * @return 变量值，找不到返回 null
     */
    public String getPathVariable(String name) {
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
        return method.isAnnotationPresent(ResponseBody.class) || beanType.isAnnotationPresent(ResponseBody.class);
    }

    /**
     * 反射调用 Controller 方法。
     *
     * @return 方法返回值
     */
    public Object invoke(Object... args) {
        try {
            return method.invoke(bean, args);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException("Cannot access handler method: " + method, ex);
        } catch (InvocationTargetException ex) {
            Throwable targetException = ex.getTargetException();
            if (targetException instanceof RuntimeException) {
                throw (RuntimeException) targetException;
            }
            if (targetException instanceof Error) {
                throw (Error) targetException;
            }
            throw new IllegalStateException("Handler method threw checked exception: " + method, targetException);
        }
    }
}
