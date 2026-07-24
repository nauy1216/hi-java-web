package com.example.minispring.aop;

import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.Log;
import com.example.minispring.beans.BeansException;
import com.example.minispring.beans.factory.config.BeanPostProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 处理 {@code @Log} 的 BeanPostProcessor。
 *
 * <p>真实 Spring AOP 也是在 Bean 生命周期后期把普通 Bean 替换成代理对象。
 * mini-spring 这里用 JDK 自带的 {@link Proxy} 做一个最小实现：
 * 如果 Bean 实现了接口，并且类或方法上存在 {@code @Log}，初始化后返回代理对象。</p>
 */
@Component
public class LogAnnotationBeanPostProcessor implements BeanPostProcessor {
    private static final Logger log = LoggerFactory.getLogger(LogAnnotationBeanPostProcessor.class);

    private final Map<String, Integer> invocationCounts = new LinkedHashMap<>();

    /**
     * Bean 初始化后尝试创建 AOP 代理。
     *
     * @param bean 当前 Bean 实例
     * @param beanName Bean 名称
     * @return 需要增强时返回代理对象，否则返回原对象
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        Class<?> beanClass = bean.getClass();
        Class<?>[] interfaces = beanClass.getInterfaces();

        if (interfaces.length == 0 || !hasLogPoint(beanClass, interfaces)) {
            return bean;
        }

        InvocationHandler handler = (proxy, method, args) -> invokeWithLog(beanName, bean, method, args);
        return Proxy.newProxyInstance(beanClass.getClassLoader(), interfaces, handler);
    }

    /**
     * 判断某个方法是否被 AOP 调用过。
     *
     * @param beanName Bean 名称
     * @param methodName 方法名
     * @return 调用过返回 true
     */
    public boolean hasInvocation(String beanName, String methodName) {
        return invocationCounts.containsKey(toInvocationKey(beanName, methodName));
    }

    /**
     * 获取某个方法被 AOP 代理拦截的次数。
     *
     * @param beanName Bean 名称
     * @param methodName 方法名
     * @return 调用次数
     */
    public int getInvocationCount(String beanName, String methodName) {
        return invocationCounts.getOrDefault(toInvocationKey(beanName, methodName), 0);
    }

    /**
     * 判断一个 Bean 是否存在 {@code @Log} 切点。
     *
     * <p>这里同时检查实现类和接口方法。这样既支持把 {@code @Log} 写在实现类方法上，
     * 也支持把 {@code @Log} 写在接口方法上。</p>
     *
     * @param beanClass Bean 实现类
     * @param interfaces Bean 实现的接口
     * @return 存在切点返回 true
     */
    private boolean hasLogPoint(Class<?> beanClass, Class<?>[] interfaces) {
        if (beanClass.isAnnotationPresent(Log.class)) {
            return true;
        }

        for (Method method : beanClass.getMethods()) {
            if (method.isAnnotationPresent(Log.class)) {
                return true;
            }
        }

        for (Class<?> interfaceClass : interfaces) {
            for (Method method : interfaceClass.getMethods()) {
                if (method.isAnnotationPresent(Log.class)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 代理对象真正执行方法时进入这里。
     *
     * @param beanName Bean 名称
     * @param target 原始 Bean
     * @param interfaceMethod 接口方法
     * @param args 方法参数
     * @return 目标方法返回值
     * @throws Throwable 目标方法抛出的异常
     */
    private Object invokeWithLog(String beanName, Object target, Method interfaceMethod, Object[] args) throws Throwable {
        Method targetMethod = resolveTargetMethod(target.getClass(), interfaceMethod);
        if (!shouldLog(target.getClass(), interfaceMethod, targetMethod)) {
            return invokeTarget(target, targetMethod, args);
        }

        long startNanos = System.nanoTime();
        String methodName = interfaceMethod.getName();
        log.info("[aop] before {}.{}(args={})",
                beanName, methodName, Arrays.toString(args == null ? new Object[0] : args));
        try {
            Object result = invokeTarget(target, targetMethod, args);
            long costMillis = (System.nanoTime() - startNanos) / 1_000_000;
            invocationCounts.merge(toInvocationKey(beanName, methodName), 1, Integer::sum);
            log.info("[aop] after {}.{}, result={}, cost={}ms", beanName, methodName, result, costMillis);
            return result;
        } catch (Throwable ex) {
            long costMillis = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("[aop] throws {}.{}, exception={}, cost={}ms",
                    beanName, methodName, ex.getClass().getSimpleName(), costMillis);
            throw ex;
        }
    }

    /**
     * 判断当前方法是否需要打印日志。
     *
     * @param targetClass 目标 Bean 类型
     * @param interfaceMethod 接口方法
     * @param targetMethod 目标类上的真实方法
     * @return 需要增强返回 true
     */
    private boolean shouldLog(Class<?> targetClass, Method interfaceMethod, Method targetMethod) {
        return targetClass.isAnnotationPresent(Log.class)
                || interfaceMethod.isAnnotationPresent(Log.class)
                || targetMethod.isAnnotationPresent(Log.class);
    }

    /**
     * 根据接口方法找到目标类上的真实方法。
     *
     * @param targetClass 目标 Bean 类型
     * @param interfaceMethod 接口方法
     * @return 目标类上的真实方法
     */
    private Method resolveTargetMethod(Class<?> targetClass, Method interfaceMethod) {
        try {
            return targetClass.getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
        } catch (NoSuchMethodException ex) {
            throw new BeansException("Failed to resolve target method " + interfaceMethod.getName()
                    + " on " + targetClass.getName(), ex);
        }
    }

    /**
     * 调用目标对象上的真实方法。
     *
     * @param target 目标 Bean
     * @param targetMethod 目标方法
     * @param args 方法参数
     * @return 目标方法返回值
     * @throws Throwable 目标方法抛出的真实异常
     */
    private Object invokeTarget(Object target, Method targetMethod, Object[] args) throws Throwable {
        try {
            return targetMethod.invoke(target, args);
        } catch (InvocationTargetException ex) {
            throw ex.getTargetException();
        }
    }

    /**
     * 生成记录调用次数用的 key。
     *
     * @param beanName Bean 名称
     * @param methodName 方法名
     * @return 记录 key
     */
    private String toInvocationKey(String beanName, String methodName) {
        return beanName + "#" + methodName;
    }
}
