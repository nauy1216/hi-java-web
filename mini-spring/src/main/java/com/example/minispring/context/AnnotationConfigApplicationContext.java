package com.example.minispring.context;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.ComponentScan;
import com.example.minispring.annotation.PostConstruct;
import com.example.minispring.annotation.Scope;
import com.example.minispring.annotation.Value;
import com.example.minispring.beans.BeanDefinition;
import com.example.minispring.beans.BeanScope;
import com.example.minispring.beans.BeansException;
import com.example.minispring.beans.factory.config.BeanPostProcessor;
import com.example.minispring.util.ClassScanner;
import com.example.minispring.util.PropertyResolver;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于注解配置的 ApplicationContext。
 *
 * <p>启动流程：</p>
 *
 * <ol>
 *   <li>读取配置类上的 {@code @ComponentScan}</li>
 *   <li>扫描包下的 {@code @Component}</li>
 *   <li>创建 BeanDefinition</li>
 *   <li>优先实例化 BeanPostProcessor</li>
 *   <li>实例化 singleton Bean</li>
 *   <li>执行 {@code @Value} 和 {@code @Autowired} 注入</li>
 *   <li>执行 BeanPostProcessor before</li>
 *   <li>执行 {@code @PostConstruct}</li>
 *   <li>执行 BeanPostProcessor after</li>
 * </ol>
 */
public final class AnnotationConfigApplicationContext implements ApplicationContext {
    private final Map<String, BeanDefinition> beanDefinitions = new LinkedHashMap<>();
    private final Map<String, Object> singletonObjects = new LinkedHashMap<>();
    private final List<BeanPostProcessor> beanPostProcessors = new ArrayList<>();
    private final PropertyResolver propertyResolver = new PropertyResolver("application.properties");

    /**
     * 创建并启动容器。
     *
     * @param configClass 配置类，必须标注 {@code @ComponentScan}
     */
    public AnnotationConfigApplicationContext(Class<?> configClass) {
        String basePackage = resolveBasePackage(configClass);
        scanBeanDefinitions(basePackage);
        instantiateBeanPostProcessors();
        instantiateSingletons();
        populateBeans();
        initializeBeans();
    }

    /**
     * 按 Bean 名称获取实例。
     *
     * @param name Bean 名称
     * @return Bean 实例
     */
    @Override
    public Object getBean(String name) {
        BeanDefinition beanDefinition = beanDefinitions.get(name);
        if (beanDefinition != null && beanDefinition.isPrototype()) {
            return createAndInitializeBean(beanDefinition);
        }

        Object bean = singletonObjects.get(name);
        if (bean == null) {
            throw new BeansException("No bean named '" + name + "'");
        }
        return bean;
    }

    /**
     * 按 Bean 名称和类型获取实例。
     *
     * @param name Bean 名称
     * @param type Bean 类型
     * @return Bean 实例
     * @param <T> Bean 泛型类型
     */
    @Override
    public <T> T getBean(String name, Class<T> type) {
        Object bean = getBean(name);
        if (!type.isAssignableFrom(bean.getClass())) {
            throw new BeansException("Bean '" + name + "' is not of type " + type.getName());
        }
        return type.cast(bean);
    }

    /**
     * 按 Bean 类型获取实例。
     *
     * @param type Bean 类型
     * @return Bean 实例
     * @param <T> Bean 泛型类型
     */
    @Override
    public <T> T getBean(Class<T> type) {
        String matchedName = null;
        Object matchedBean = null;
        BeanDefinition matchedDefinition = null;

        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            if (type.isAssignableFrom(beanDefinition.getBeanClass())) {
                if (matchedDefinition != null) {
                    throw new BeansException("More than one bean of type " + type.getName()
                            + ": " + matchedName + ", " + beanDefinition.getBeanName());
                }
                matchedName = beanDefinition.getBeanName();
                matchedDefinition = beanDefinition;
            }
        }

        if (matchedDefinition == null) {
            throw new BeansException("No bean of type " + type.getName());
        }

        if (matchedDefinition.isPrototype()) {
            matchedBean = createAndInitializeBean(matchedDefinition);
        } else {
            matchedBean = singletonObjects.get(matchedDefinition.getBeanName());
        }
        return type.cast(matchedBean);
    }

    /**
     * 从配置类中读取扫描包名。
     *
     * @param configClass 配置类
     * @return 要扫描的包名
     */
    private String resolveBasePackage(Class<?> configClass) {
        ComponentScan componentScan = configClass.getAnnotation(ComponentScan.class);
        if (componentScan == null) {
            throw new BeansException("Missing @ComponentScan on " + configClass.getName());
        }
        return componentScan.value();
    }

    /**
     * 扫描包路径，注册 BeanDefinition。
     *
     * @param basePackage 基础包名
     */
    private void scanBeanDefinitions(String basePackage) {
        List<Class<?>> classes = ClassScanner.scan(basePackage);
        for (Class<?> candidate : classes) {
            Component component = candidate.getAnnotation(Component.class);
            if (component == null) {
                continue;
            }

            String beanName = resolveBeanName(candidate, component);
            String scope = resolveScope(candidate);
            beanDefinitions.put(beanName, new BeanDefinition(beanName, candidate, scope));
        }
    }

    /**
     * 实例化所有 BeanPostProcessor。
     *
     * <p>处理器必须先创建出来，后续普通 Bean 初始化时才能回调它们。</p>
     */
    private void instantiateBeanPostProcessors() {
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            if (!BeanPostProcessor.class.isAssignableFrom(beanDefinition.getBeanClass())) {
                continue;
            }
            Object bean = createBean(beanDefinition);
            singletonObjects.put(beanDefinition.getBeanName(), bean);
            beanPostProcessors.add((BeanPostProcessor) bean);
        }
    }

    /**
     * 实例化所有单例 Bean。
     */
    private void instantiateSingletons() {
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            if (singletonObjects.containsKey(beanDefinition.getBeanName())) {
                continue;
            }
            if (beanDefinition.isPrototype()) {
                continue;
            }
            Object bean = createBean(beanDefinition);
            singletonObjects.put(beanDefinition.getBeanName(), bean);
        }
    }

    /**
     * 给所有 Bean 注入字段。
     */
    private void populateBeans() {
        for (Object bean : singletonObjects.values()) {
            injectFields(bean);
        }
    }

    /**
     * 执行所有 Bean 的初始化方法。
     */
    private void initializeBeans() {
        for (String beanName : List.copyOf(singletonObjects.keySet())) {
            Object bean = singletonObjects.get(beanName);
            if (bean instanceof BeanPostProcessor) {
                continue;
            }
            bean = applyBeanPostProcessorsBeforeInitialization(bean, beanName);
            invokePostConstruct(bean);
            bean = applyBeanPostProcessorsAfterInitialization(bean, beanName);
            singletonObjects.put(beanName, bean);
        }
    }

    /**
     * 创建并完整初始化一个 Bean。
     *
     * <p>prototype Bean 每次 getBean 都会走这条路径。</p>
     *
     * @param beanDefinition Bean 定义
     * @return 完整初始化后的 Bean
     */
    private Object createAndInitializeBean(BeanDefinition beanDefinition) {
        Object bean = createBean(beanDefinition);
        injectFields(bean);
        bean = applyBeanPostProcessorsBeforeInitialization(bean, beanDefinition.getBeanName());
        invokePostConstruct(bean);
        return applyBeanPostProcessorsAfterInitialization(bean, beanDefinition.getBeanName());
    }

    /**
     * 创建单个 Bean 实例。
     *
     * @param beanDefinition Bean 定义
     * @return Bean 实例
     */
    private Object createBean(BeanDefinition beanDefinition) {
        try {
            return beanDefinition.getBeanClass().getDeclaredConstructor().newInstance();
        } catch (Exception ex) {
            throw new BeansException("Failed to create bean " + beanDefinition.getBeanName(), ex);
        }
    }

    /**
     * 给 Bean 注入 {@code @Value} 和 {@code @Autowired} 字段。
     *
     * @param bean Bean 实例
     */
    private void injectFields(Object bean) {
        for (Field field : bean.getClass().getDeclaredFields()) {
            injectValueField(bean, field);
            injectAutowiredField(bean, field);
        }
    }

    /**
     * 处理 {@code @Value} 字段。
     *
     * @param bean Bean 实例
     * @param field 字段
     */
    private void injectValueField(Object bean, Field field) {
        Value value = field.getAnnotation(Value.class);
        if (value == null) {
            return;
        }

        Object resolvedValue = propertyResolver.resolve(value.value(), field.getType());
        setField(bean, field, resolvedValue);
    }

    /**
     * 处理 {@code @Autowired} 字段。
     *
     * @param bean Bean 实例
     * @param field 字段
     */
    private void injectAutowiredField(Object bean, Field field) {
        Autowired autowired = field.getAnnotation(Autowired.class);
        if (autowired == null) {
            return;
        }

        Object dependency = getBean(field.getType());
        setField(bean, field, dependency);
    }

    /**
     * 通过反射设置字段值。
     *
     * @param bean Bean 实例
     * @param field 字段
     * @param value 字段值
     */
    private void setField(Object bean, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(bean, value);
        } catch (IllegalAccessException ex) {
            throw new BeansException("Failed to inject field " + field.getName()
                    + " on " + bean.getClass().getName(), ex);
        }
    }

    /**
     * 执行 {@code @PostConstruct} 方法。
     *
     * @param bean Bean 实例
     */
    private void invokePostConstruct(Object bean) {
        for (Method method : bean.getClass().getDeclaredMethods()) {
            if (method.getAnnotation(PostConstruct.class) == null) {
                continue;
            }
            if (method.getParameterCount() != 0) {
                throw new BeansException("@PostConstruct method must have no parameters: " + method);
            }
            try {
                method.setAccessible(true);
                method.invoke(bean);
            } catch (Exception ex) {
                throw new BeansException("Failed to invoke @PostConstruct method " + method.getName(), ex);
            }
        }
    }

    /**
     * 执行所有 BeanPostProcessor 的初始化前回调。
     *
     * @param bean Bean 实例
     * @param beanName Bean 名称
     * @return 处理后的 Bean
     */
    private Object applyBeanPostProcessorsBeforeInitialization(Object bean, String beanName) {
        Object current = bean;
        for (BeanPostProcessor processor : beanPostProcessors) {
            current = processor.postProcessBeforeInitialization(current, beanName);
        }
        return current;
    }

    /**
     * 执行所有 BeanPostProcessor 的初始化后回调。
     *
     * @param bean Bean 实例
     * @param beanName Bean 名称
     * @return 处理后的 Bean
     */
    private Object applyBeanPostProcessorsAfterInitialization(Object bean, String beanName) {
        Object current = bean;
        for (BeanPostProcessor processor : beanPostProcessors) {
            current = processor.postProcessAfterInitialization(current, beanName);
        }
        return current;
    }

    /**
     * 解析 Bean 名称。
     *
     * @param beanClass Bean 类型
     * @param component Component 注解
     * @return Bean 名称
     */
    private String resolveBeanName(Class<?> beanClass, Component component) {
        if (!component.value().isBlank()) {
            return component.value();
        }
        String simpleName = beanClass.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    /**
     * 解析 Bean scope。
     *
     * @param beanClass Bean 类型
     * @return scope 名称
     */
    private String resolveScope(Class<?> beanClass) {
        Scope scope = beanClass.getAnnotation(Scope.class);
        if (scope == null) {
            return BeanScope.SINGLETON;
        }
        String value = scope.value();
        if (!BeanScope.SINGLETON.equals(value) && !BeanScope.PROTOTYPE.equals(value)) {
            throw new BeansException("Unsupported scope '" + value + "' on " + beanClass.getName());
        }
        return value;
    }
}
