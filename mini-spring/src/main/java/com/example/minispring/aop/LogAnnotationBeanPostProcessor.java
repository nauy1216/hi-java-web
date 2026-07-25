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
// 把当前处理器注册为 mini-spring Bean，这样容器启动时会自动发现它。
@Component
public class LogAnnotationBeanPostProcessor implements BeanPostProcessor {
    // 使用 SLF4J 记录 AOP 前后置日志。
    private static final Logger log = LoggerFactory.getLogger(LogAnnotationBeanPostProcessor.class);

    // 保存每个被代理方法的调用次数，主要用于测试和学习时观察 AOP 是否生效。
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
        // 获取当前 Bean 的真实类型。
        Class<?> beanClass = bean.getClass();
        // JDK 动态代理只能代理接口，所以先取出 Bean 实现的所有接口。
        Class<?>[] interfaces = beanClass.getInterfaces();

        // 没有接口或者没有 @Log 切点时，不需要创建代理。
        if (interfaces.length == 0 || !hasLogPoint(beanClass, interfaces)) {
            // 返回原始 Bean。
            return bean;
        }

        // 创建代理调用处理器，所有接口方法调用都会先进入 invokeWithLog。
        InvocationHandler handler = (proxy, method, args) -> invokeWithLog(beanName, bean, method, args);
        // 创建 JDK 动态代理对象，并用代理对象替换容器中的原始 Bean。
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
        // 根据 Bean 名称和方法名组成 key，然后判断调用次数表中是否存在。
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
        // 找不到调用记录时返回 0。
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
        // 类上标注 @Log 表示这个 Bean 的所有接口方法都需要日志增强。
        if (beanClass.isAnnotationPresent(Log.class)) {
            // 找到类级别切点。
            return true;
        }

        // 检查实现类上的所有 public 方法。
        for (Method method : beanClass.getMethods()) {
            // 方法上标注 @Log 时，需要创建代理。
            if (method.isAnnotationPresent(Log.class)) {
                // 找到实现类方法切点。
                return true;
            }
        }

        // 检查接口方法上的 @Log。
        for (Class<?> interfaceClass : interfaces) {
            // 遍历当前接口的所有 public 方法。
            for (Method method : interfaceClass.getMethods()) {
                // 接口方法上标注 @Log 时，也需要创建代理。
                if (method.isAnnotationPresent(Log.class)) {
                    // 找到接口方法切点。
                    return true;
                }
            }
        }
        // 类、实现方法、接口方法都没有 @Log。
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
        // 根据接口方法找到目标类上的真实实现方法。
        Method targetMethod = resolveTargetMethod(target.getClass(), interfaceMethod);
        // 如果当前方法不需要日志增强，就直接调用目标方法。
        if (!shouldLog(target.getClass(), interfaceMethod, targetMethod)) {
            // 不打印 AOP 日志，直接返回真实方法结果。
            return invokeTarget(target, targetMethod, args);
        }

        // 记录开始时间，用于计算方法耗时。
        long startNanos = System.nanoTime();
        // 保存方法名，后面日志和调用次数 key 都要使用。
        String methodName = interfaceMethod.getName();
        // 打印方法调用前日志。
        log.info("[aop] before {}.{}(args={})",
                beanName, methodName, Arrays.toString(args == null ? new Object[0] : args));
        // 调用目标方法，并区分正常返回和异常抛出。
        try {
            // 调用原始 Bean 上的真实方法。
            Object result = invokeTarget(target, targetMethod, args);
            // 计算方法耗时，单位毫秒。
            long costMillis = (System.nanoTime() - startNanos) / 1_000_000;
            // 累加当前方法被 AOP 拦截的次数。
            invocationCounts.merge(toInvocationKey(beanName, methodName), 1, Integer::sum);
            // 打印方法正常返回后的日志。
            log.info("[aop] after {}.{}, result={}, cost={}ms", beanName, methodName, result, costMillis);
            // 返回目标方法的真实返回值。
            return result;
        } catch (Throwable ex) {
            // 即使方法抛异常，也计算这次调用耗时。
            long costMillis = (System.nanoTime() - startNanos) / 1_000_000;
            // 打印异常日志，便于观察 AOP 对异常流程也能拦截。
            log.info("[aop] throws {}.{}, exception={}, cost={}ms",
                    beanName, methodName, ex.getClass().getSimpleName(), costMillis);
            // 保持目标方法的原始异常继续向上抛。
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
        // 类、接口方法、目标方法三处任意一处标注 @Log，都启用日志增强。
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
        // getMethod 只查找 public 方法，正好匹配 JDK 代理的接口方法场景。
        try {
            // 根据接口方法名和参数类型，在目标类上找到真实方法。
            return targetClass.getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
        } catch (NoSuchMethodException ex) {
            // 找不到真实方法时，说明代理接口和目标类实现不一致。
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
        // 反射调用会把目标方法异常包一层 InvocationTargetException。
        try {
            // 调用原始 Bean 上的真实方法。
            return targetMethod.invoke(target, args);
        } catch (InvocationTargetException ex) {
            // 拆掉反射异常外壳，抛出业务方法真正产生的异常。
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
        // 使用 beanName#methodName 作为调用次数 Map 的唯一 key。
        return beanName + "#" + methodName;
    }
}
