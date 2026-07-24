package com.example.minispring.context;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Bean;
import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.ComponentScan;
import com.example.minispring.annotation.Configuration;
import com.example.minispring.annotation.PostConstruct;
import com.example.minispring.annotation.Primary;
import com.example.minispring.annotation.Qualifier;
import com.example.minispring.annotation.Scope;
import com.example.minispring.annotation.Value;
import com.example.minispring.beans.BeanDefinition;
import com.example.minispring.beans.BeanScope;
import com.example.minispring.beans.BeansException;
import com.example.minispring.beans.factory.DisposableBean;
import com.example.minispring.beans.factory.config.BeanPostProcessor;
import com.example.minispring.context.event.ApplicationEvent;
import com.example.minispring.context.event.ApplicationListener;
import com.example.minispring.context.env.ConversionService;
import com.example.minispring.context.env.DefaultConversionService;
import com.example.minispring.context.env.Environment;
import com.example.minispring.context.env.StandardEnvironment;
import com.example.minispring.util.ClassScanner;

import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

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
 *   <li>执行构造器注入、{@code @Value} 和 {@code @Autowired} 注入</li>
 *   <li>执行 BeanPostProcessor before</li>
 *   <li>执行 {@code @PostConstruct}</li>
 *   <li>执行 BeanPostProcessor after</li>
 * </ol>
 */
public final class AnnotationConfigApplicationContext implements ApplicationContext {
    private final Map<String, BeanDefinition> beanDefinitions = new LinkedHashMap<>();
    private final Map<String, Object> singletonObjects = new LinkedHashMap<>();
    private final Map<String, Object> earlySingletonObjects = new LinkedHashMap<>();
    private final Map<String, Supplier<Object>> singletonFactories = new LinkedHashMap<>();
    private final List<BeanPostProcessor> beanPostProcessors = new ArrayList<>();
    private final Set<String> creatingBeans = new HashSet<>();
    private final ConversionService conversionService = new DefaultConversionService();
    private final Environment environment = new StandardEnvironment("application.properties", conversionService);
    private boolean closed;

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
        assertContextOpen();
        BeanDefinition beanDefinition = beanDefinitions.get(name);
        if (beanDefinition != null && beanDefinition.isPrototype()) {
            return createAndInitializeBean(beanDefinition);
        }
        if (beanDefinition != null && beanDefinition.isSingleton()) {
            return getOrCreateSingleton(beanDefinition);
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
        assertContextOpen();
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
        assertContextOpen();
        if (type.isAssignableFrom(getClass())) {
            return type.cast(this);
        }
        if (type.isAssignableFrom(environment.getClass())) {
            return type.cast(environment);
        }
        if (type.isAssignableFrom(conversionService.getClass())) {
            return type.cast(conversionService);
        }
        BeanDefinition matchedDefinition = resolveBeanDefinitionByType(type);
        Object matchedBean = getBean(matchedDefinition.getBeanName());
        return type.cast(matchedBean);
    }

    /**
     * 发布应用事件。
     *
     * <p>mini-spring 当前实现的是同步事件机制：调用 {@code publishEvent()} 的线程会直接挨个执行
     * 所有匹配的监听器。这样最容易看清楚事件从发布到消费的完整调用链。</p>
     *
     * @param event 要发布的事件
     */
    @Override
    public void publishEvent(ApplicationEvent event) {
        assertContextOpen();
        for (Map.Entry<String, Object> entry : singletonObjects.entrySet()) {
            Object bean = entry.getValue();
            if (!(bean instanceof ApplicationListener)) {
                continue;
            }
            if (!supportsEvent(bean, event)) {
                continue;
            }
            invokeApplicationListener(entry.getKey(), (ApplicationListener<?>) bean, event);
        }
    }

    /**
     * 关闭容器并销毁 singleton Bean。
     *
     * <p>mini-spring 当前只管理 singleton Bean 的完整生命周期，所以 {@code close()} 只遍历
     * 单例池 {@code singletonObjects}。prototype Bean 每次获取都会新建，容器创建后不再长期持有，
     * 因此这里不会统一销毁 prototype Bean。</p>
     *
     * <p>这个方法是幂等的：重复调用 {@code close()} 不会重复销毁 Bean。</p>
     */
    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        destroySingletons();
        singletonObjects.clear();
        earlySingletonObjects.clear();
        singletonFactories.clear();
        beanPostProcessors.clear();
        creatingBeans.clear();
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
     * 确认容器仍处于可用状态。
     *
     * <p>容器关闭后，单例池已经被清空，再继续获取 Bean 容易制造很隐蔽的问题。
     * 所以这里直接抛出异常，明确告诉使用者：这个 ApplicationContext 已经不能再使用。</p>
     */
    private void assertContextOpen() {
        if (closed) {
            throw new BeansException("ApplicationContext is already closed");
        }
    }

    /**
     * 扫描包路径，注册 BeanDefinition。
     *
     * @param basePackage 基础包名
     */
    private void scanBeanDefinitions(String basePackage) {
        List<Class<?>> classes = ClassScanner.scan(basePackage);
        for (Class<?> candidate : classes) {
            if (!isConcreteBeanClass(candidate)) {
                continue;
            }
            Component component = resolveComponentAnnotation(candidate);
            Configuration configuration = candidate.getAnnotation(Configuration.class);
            if (component == null && configuration == null) {
                continue;
            }

            String beanName = resolveBeanName(candidate, component, configuration);
            String scope = resolveScope(candidate);
            boolean primary = candidate.isAnnotationPresent(Primary.class);
            beanDefinitions.put(beanName, new BeanDefinition(beanName, candidate, scope, primary));
            registerBeanMethods(beanName, candidate);
        }
    }

    /**
     * 判断一个类型是否适合作为普通 Bean 创建。
     *
     * <p>类扫描会扫到很多 class 文件，其中可能包含注解、接口、枚举和抽象类。
     * 这些类型不能通过构造器创建成业务对象，所以应该在注册 BeanDefinition 前过滤掉。</p>
     *
     * @param candidate 扫描到的候选类型
     * @return 可以作为 Bean 返回 true
     */
    private boolean isConcreteBeanClass(Class<?> candidate) {
        return !candidate.isAnnotation()
                && !candidate.isInterface()
                && !candidate.isEnum()
                && !Modifier.isAbstract(candidate.getModifiers());
    }

    /**
     * 注册 {@code @Configuration} 配置类中的 {@code @Bean} 方法。
     *
     * <p>每个 {@code @Bean} 方法都会变成一个 BeanDefinition。后续真正创建 Bean 时，
     * 容器会先拿到配置类 Bean，再反射调用这个方法。</p>
     *
     * @param factoryBeanName 配置类 Bean 名称
     * @param configurationClass 配置类类型
     */
    private void registerBeanMethods(String factoryBeanName, Class<?> configurationClass) {
        if (!configurationClass.isAnnotationPresent(Configuration.class)) {
            return;
        }

        for (Method method : configurationClass.getDeclaredMethods()) {
            Bean bean = method.getAnnotation(Bean.class);
            if (bean == null) {
                continue;
            }
            if (Void.TYPE.equals(method.getReturnType())) {
                throw new BeansException("@Bean method must have return value: " + method);
            }

            String beanName = resolveBeanMethodName(method, bean);
            String scope = resolveScope(method);
            boolean primary = method.isAnnotationPresent(Primary.class);
            BeanDefinition beanDefinition = new BeanDefinition(beanName, method.getReturnType(),
                    scope, primary, factoryBeanName, method);
            beanDefinitions.put(beanName, beanDefinition);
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
            if (beanDefinition.isPrototype()) {
                continue;
            }
            getOrCreateSingleton(beanDefinition);
        }
    }

    /**
     * 给所有 Bean 注入字段。
     */
    private void populateBeans() {
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            if (beanDefinition.isPrototype()) {
                continue;
            }
            Object bean = getSingletonForLifecycle(beanDefinition.getBeanName());
            if (bean == null) {
                continue;
            }
            injectFields(bean);
        }
    }

    /**
     * 执行所有 Bean 的初始化方法。
     */
    private void initializeBeans() {
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            if (beanDefinition.isPrototype()) {
                continue;
            }
            String beanName = beanDefinition.getBeanName();
            Object bean = getSingletonForLifecycle(beanName);
            if (bean == null) {
                continue;
            }
            if (bean instanceof BeanPostProcessor) {
                continue;
            }
            bean = applyBeanPostProcessorsBeforeInitialization(bean, beanName);
            invokePostConstruct(bean);
            bean = applyBeanPostProcessorsAfterInitialization(bean, beanName);
            singletonObjects.put(beanName, bean);
            earlySingletonObjects.remove(beanName);
            singletonFactories.remove(beanName);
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
     * 获取或创建 singleton Bean。
     *
     * <p>构造器注入会递归调用 getBean，因此 singleton 需要支持按需创建。</p>
     *
     * @param beanDefinition Bean 定义
     * @return singleton Bean
     */
    private Object getOrCreateSingleton(BeanDefinition beanDefinition) {
        Object existing = singletonObjects.get(beanDefinition.getBeanName());
        if (existing != null) {
            return existing;
        }

        Object earlyReference = earlySingletonObjects.get(beanDefinition.getBeanName());
        if (earlyReference != null) {
            return earlyReference;
        }

        Supplier<Object> singletonFactory = singletonFactories.get(beanDefinition.getBeanName());
        if (singletonFactory != null) {
            Object bean = singletonFactory.get();
            earlySingletonObjects.put(beanDefinition.getBeanName(), bean);
            singletonFactories.remove(beanDefinition.getBeanName());
            return bean;
        }

        if (creatingBeans.contains(beanDefinition.getBeanName())) {
            throw new BeansException("Circular constructor dependency detected for bean "
                    + beanDefinition.getBeanName());
        }

        creatingBeans.add(beanDefinition.getBeanName());
        try {
            Object bean = createBean(beanDefinition);
            singletonFactories.put(beanDefinition.getBeanName(), () -> bean);
            earlySingletonObjects.put(beanDefinition.getBeanName(), bean);
            return bean;
        } finally {
            creatingBeans.remove(beanDefinition.getBeanName());
        }
    }

    /**
     * 获取生命周期阶段使用的 singleton Bean。
     *
     * <p>在 mini-spring 的启动过程中，singleton Bean 会先实例化成“半成品”，
     * 放到 earlySingletonObjects。字段注入和初始化阶段都需要能拿到这个半成品对象。
     * 初始化完成后，Bean 才会放入 singletonObjects。</p>
     *
     * @param beanName Bean 名称
     * @return 生命周期阶段可用的 Bean
     */
    private Object getSingletonForLifecycle(String beanName) {
        Object singleton = singletonObjects.get(beanName);
        if (singleton != null) {
            return singleton;
        }
        return earlySingletonObjects.get(beanName);
    }

    /**
     * 创建单个 Bean 实例。
     *
     * @param beanDefinition Bean 定义
     * @return Bean 实例
     */
    private Object createBean(BeanDefinition beanDefinition) {
        if (beanDefinition.isFactoryMethodBean()) {
            return createBeanFromFactoryMethod(beanDefinition);
        }

        try {
            Constructor<?> constructor = resolveConstructor(beanDefinition.getBeanClass());
            Object[] args = resolveConstructorArguments(constructor);
            constructor.setAccessible(true);
            return constructor.newInstance(args);
        } catch (Exception ex) {
            throw new BeansException("Failed to create bean " + beanDefinition.getBeanName(), ex);
        }
    }

    /**
     * 通过 {@code @Bean} 工厂方法创建 Bean。
     *
     * <p>这里会先从容器拿到配置类 Bean，再解析 @Bean 方法参数，最后反射调用配置方法。
     * 方法参数同样支持按类型注入和 {@code @Qualifier} 指定 Bean 名称。</p>
     *
     * @param beanDefinition Bean 定义
     * @return Bean 实例
     */
    private Object createBeanFromFactoryMethod(BeanDefinition beanDefinition) {
        try {
            Object factoryBean = getBean(beanDefinition.getFactoryBeanName());
            Method factoryMethod = beanDefinition.getFactoryMethod();
            Object[] args = resolveMethodArguments(factoryMethod);
            factoryMethod.setAccessible(true);
            Object bean = factoryMethod.invoke(factoryBean, args);
            if (bean == null) {
                throw new BeansException("@Bean method returned null: " + factoryMethod);
            }
            return bean;
        } catch (Exception ex) {
            throw new BeansException("Failed to create @Bean " + beanDefinition.getBeanName(), ex);
        }
    }

    /**
     * 选择用于创建 Bean 的构造器。
     *
     * <p>规则保持简单：优先使用唯一构造器；如果有无参构造器则使用无参构造器；
     * 多个有参构造器时要求用户简化为一个，否则抛异常。</p>
     *
     * @param beanClass Bean 类型
     * @return 构造器
     */
    private Constructor<?> resolveConstructor(Class<?> beanClass) {
        Constructor<?>[] constructors = beanClass.getDeclaredConstructors();
        if (constructors.length == 1) {
            return constructors[0];
        }

        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() == 0) {
                return constructor;
            }
        }

        throw new BeansException("Multiple constructors found on " + beanClass.getName()
                + ", please keep only one constructor for mini-spring");
    }

    /**
     * 解析构造器参数。
     *
     * @param constructor 构造器
     * @return 构造器参数值
     */
    private Object[] resolveConstructorArguments(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Annotation[][] parameterAnnotations = constructor.getParameterAnnotations();
        return resolveExecutableArguments(parameterTypes, parameterAnnotations);
    }

    /**
     * 解析普通方法参数。
     *
     * <p>主要用于 {@code @Bean} 方法参数注入。</p>
     *
     * @param method 方法
     * @return 方法参数值
     */
    private Object[] resolveMethodArguments(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Annotation[][] parameterAnnotations = method.getParameterAnnotations();
        return resolveExecutableArguments(parameterTypes, parameterAnnotations);
    }

    /**
     * 解析构造器或方法参数。
     *
     * @param parameterTypes 参数类型数组
     * @param parameterAnnotations 参数注解数组
     * @return 参数值数组
     */
    private Object[] resolveExecutableArguments(Class<?>[] parameterTypes, Annotation[][] parameterAnnotations) {
        Object[] args = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Qualifier qualifier = findQualifier(parameterAnnotations[i]);
            args[i] = resolveDependency(parameterTypes[i], qualifier);
        }
        return args;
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

        Object resolvedValue = environment.resolveRequiredPlaceholder(value.value(), field.getType());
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

        Qualifier qualifier = field.getAnnotation(Qualifier.class);
        Object dependency = resolveDependency(field.getType(), qualifier);
        setField(bean, field, dependency);
    }

    /**
     * 解析一个依赖对象。
     *
     * <p>这是 {@code @Qualifier} 和 {@code @Primary} 的核心入口：</p>
     *
     * <ol>
     *   <li>如果注入点写了 {@code @Qualifier("beanName")}，按 Bean 名称查找</li>
     *   <li>如果没有写 {@code @Qualifier}，按类型查找；多个候选时再看 {@code @Primary}</li>
     * </ol>
     *
     * @param dependencyType 依赖类型
     * @param qualifier 注入点上的 Qualifier，可能为空
     * @return 解析出来的依赖 Bean
     */
    private Object resolveDependency(Class<?> dependencyType, Qualifier qualifier) {
        if (dependencyType.isAssignableFrom(getClass())) {
            return this;
        }
        if (dependencyType.isAssignableFrom(environment.getClass())) {
            return environment;
        }
        if (dependencyType.isAssignableFrom(conversionService.getClass())) {
            return conversionService;
        }
        if (qualifier != null) {
            return getBean(qualifier.value(), dependencyType);
        }
        return getBean(dependencyType);
    }

    /**
     * 按类型查找 BeanDefinition。
     *
     * <p>如果只有一个候选 Bean，直接返回它；如果有多个候选 Bean，则要求其中只能有一个
     * 被 {@code @Primary} 标记。这个规则模拟了 Spring 里最常见的依赖选择逻辑。</p>
     *
     * @param type 需要查找的类型
     * @return 匹配到的 BeanDefinition
     */
    private BeanDefinition resolveBeanDefinitionByType(Class<?> type) {
        List<BeanDefinition> candidates = new ArrayList<>();
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            if (type.isAssignableFrom(beanDefinition.getBeanClass())) {
                candidates.add(beanDefinition);
            }
        }

        if (candidates.isEmpty()) {
            throw new BeansException("No bean of type " + type.getName());
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }

        List<BeanDefinition> primaryCandidates = new ArrayList<>();
        for (BeanDefinition candidate : candidates) {
            if (candidate.isPrimary()) {
                primaryCandidates.add(candidate);
            }
        }

        if (primaryCandidates.size() == 1) {
            return primaryCandidates.get(0);
        }
        if (primaryCandidates.size() > 1) {
            throw new BeansException("More than one primary bean of type " + type.getName()
                    + ": " + joinBeanNames(primaryCandidates));
        }

        throw new BeansException("More than one bean of type " + type.getName()
                + ", please use @Qualifier or mark one bean as @Primary: " + joinBeanNames(candidates));
    }

    /**
     * 从构造器参数注解数组中查找 {@code @Qualifier}。
     *
     * @param annotations 单个构造器参数上的全部注解
     * @return 找到返回 Qualifier，否则返回 null
     */
    private Qualifier findQualifier(Annotation[] annotations) {
        for (Annotation annotation : annotations) {
            if (annotation instanceof Qualifier) {
                return (Qualifier) annotation;
            }
        }
        return null;
    }

    /**
     * 拼接 Bean 名称，便于异常信息告诉用户当前到底匹配到了哪些 Bean。
     *
     * @param definitions BeanDefinition 列表
     * @return 逗号分隔的 Bean 名称
     */
    private String joinBeanNames(List<BeanDefinition> definitions) {
        List<String> beanNames = new ArrayList<>();
        for (BeanDefinition definition : definitions) {
            beanNames.add(definition.getBeanName());
        }
        return String.join(", ", beanNames);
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
     * 判断监听器是否支持当前事件。
     *
     * <p>如果监听器声明了泛型，例如 {@code ApplicationListener<UserCreatedEvent>}，
     * 容器就只把 {@code UserCreatedEvent} 或它的子类事件交给这个监听器。
     * 如果没有声明明确泛型，则认为它愿意接收所有事件。</p>
     *
     * @param listener 监听器 Bean
     * @param event 当前发布的事件
     * @return 支持该事件返回 true
     */
    private boolean supportsEvent(Object listener, ApplicationEvent event) {
        Class<?> eventType = resolveListenerEventType(listener.getClass());
        return eventType == null || eventType.isAssignableFrom(event.getClass());
    }

    /**
     * 解析监听器声明的事件泛型类型。
     *
     * @param listenerClass 监听器类型
     * @return 事件类型；无法解析时返回 null
     */
    private Class<?> resolveListenerEventType(Class<?> listenerClass) {
        for (Type genericInterface : listenerClass.getGenericInterfaces()) {
            Class<?> eventType = resolveEventTypeFromInterface(genericInterface);
            if (eventType != null) {
                return eventType;
            }
        }

        Class<?> superClass = listenerClass.getSuperclass();
        if (superClass == null || Object.class.equals(superClass)) {
            return null;
        }
        return resolveListenerEventType(superClass);
    }

    /**
     * 从一个接口声明中解析 {@code ApplicationListener<E>} 的 E。
     *
     * @param genericInterface 接口声明
     * @return 事件类型；无法解析时返回 null
     */
    private Class<?> resolveEventTypeFromInterface(Type genericInterface) {
        if (!(genericInterface instanceof ParameterizedType)) {
            return null;
        }

        ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
        if (!ApplicationListener.class.equals(parameterizedType.getRawType())) {
            return null;
        }

        Type eventType = parameterizedType.getActualTypeArguments()[0];
        if (eventType instanceof Class<?>) {
            return (Class<?>) eventType;
        }
        return null;
    }

    /**
     * 调用事件监听器。
     *
     * @param beanName 监听器 Bean 名称
     * @param listener 监听器实例
     * @param event 当前事件
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void invokeApplicationListener(String beanName, ApplicationListener listener, ApplicationEvent event) {
        try {
            listener.onApplicationEvent(event);
        } catch (Exception ex) {
            throw new BeansException("Failed to invoke application listener " + beanName, ex);
        }
    }

    /**
     * 销毁所有已经创建好的 singleton Bean。
     *
     * <p>为了更接近真实容器的行为，这里使用“创建顺序的反方向”进行销毁。
     * 原因是：后创建的 Bean 往往依赖先创建的 Bean，反向销毁可以尽量让依赖方先释放。</p>
     */
    private void destroySingletons() {
        List<String> beanNames = new ArrayList<>(singletonObjects.keySet());
        for (int i = beanNames.size() - 1; i >= 0; i--) {
            String beanName = beanNames.get(i);
            Object bean = singletonObjects.get(beanName);
            destroyBean(beanName, bean);
        }
    }

    /**
     * 销毁单个 Bean。
     *
     * <p>当前只支持 {@code DisposableBean} 接口这种销毁方式。
     * 后续可以继续扩展 {@code @PreDestroy} 或自定义 destroyMethod。</p>
     *
     * @param beanName Bean 名称
     * @param bean Bean 实例
     */
    private void destroyBean(String beanName, Object bean) {
        if (!(bean instanceof DisposableBean)) {
            return;
        }

        try {
            ((DisposableBean) bean).destroy();
        } catch (Exception ex) {
            throw new BeansException("Failed to destroy bean " + beanName, ex);
        }
    }

    /**
     * 解析 Bean 名称。
     *
     * @param beanClass Bean 类型
     * @param component Component 注解
     * @return Bean 名称
     */
    private String resolveBeanName(Class<?> beanClass, Component component, Configuration configuration) {
        if (component != null && !component.value().isBlank()) {
            return component.value();
        }
        String stereotypeBeanName = resolveStereotypeBeanName(beanClass);
        if (!stereotypeBeanName.isBlank()) {
            return stereotypeBeanName;
        }
        if (configuration != null && !configuration.value().isBlank()) {
            return configuration.value();
        }
        String simpleName = beanClass.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    /**
     * 解析组件注解。
     *
     * <p>最开始 mini-spring 只识别直接标在类上的 {@code @Component}。
     * 但 MVC 中的 {@code @Controller} 本质上也是一种组件注解，所以这里额外支持
     * “组合注解”：如果某个注解本身标了 {@code @Component}，那么标了这个注解的类也会被当成 Bean。
     * 这和 Spring 中 {@code @Controller}、{@code @Service}、{@code @Repository} 的设计思路类似。</p>
     *
     * @param beanClass 候选 Bean 类型
     * @return 找到的 Component 注解，找不到返回 null
     */
    private Component resolveComponentAnnotation(Class<?> beanClass) {
        Component directComponent = beanClass.getAnnotation(Component.class);
        if (directComponent != null) {
            return directComponent;
        }

        for (Annotation annotation : beanClass.getAnnotations()) {
            Component metaComponent = annotation.annotationType().getAnnotation(Component.class);
            if (metaComponent != null) {
                return metaComponent;
            }
        }
        return null;
    }

    /**
     * 从组合注解上读取 Bean 名称。
     *
     * <p>{@code @Controller("userController")} 这种写法并不是直接设置 {@code @Component}
     * 的 value，而是设置 {@code @Controller} 自己的 value。为了让教学项目使用起来更自然，
     * 这里通过反射读取组合注解上的 {@code value()} 方法。</p>
     *
     * @param beanClass Bean 类型
     * @return 组合注解指定的 Bean 名称，没有指定返回空字符串
     */
    private String resolveStereotypeBeanName(Class<?> beanClass) {
        for (Annotation annotation : beanClass.getAnnotations()) {
            if (annotation.annotationType().getAnnotation(Component.class) == null) {
                continue;
            }
            try {
                Method valueMethod = annotation.annotationType().getDeclaredMethod("value");
                Object value = valueMethod.invoke(annotation);
                if (value instanceof String && !((String) value).isBlank()) {
                    return (String) value;
                }
            } catch (NoSuchMethodException ex) {
                return "";
            } catch (Exception ex) {
                throw new BeansException("Failed to read component name from "
                        + annotation.annotationType().getName(), ex);
            }
        }
        return "";
    }

    /**
     * 解析 {@code @Bean} 方法的 Bean 名称。
     *
     * @param method @Bean 方法
     * @param bean @Bean 注解
     * @return Bean 名称
     */
    private String resolveBeanMethodName(Method method, Bean bean) {
        if (!bean.value().isBlank()) {
            return bean.value();
        }
        return method.getName();
    }

    /**
     * 解析 Bean scope。
     *
     * @param beanClass Bean 类型
     * @return scope 名称
     */
    private String resolveScope(Class<?> beanClass) {
        Scope scope = beanClass.getAnnotation(Scope.class);
        return resolveScope(scope, beanClass.getName());
    }

    /**
     * 解析 {@code @Bean} 方法的 Bean scope。
     *
     * @param method @Bean 方法
     * @return scope 名称
     */
    private String resolveScope(Method method) {
        Scope scope = method.getAnnotation(Scope.class);
        return resolveScope(scope, method.toString());
    }

    /**
     * 解析 scope 注解。
     *
     * @param scope Scope 注解，可能为空
     * @param source 注解所在位置，用于异常提示
     * @return scope 名称
     */
    private String resolveScope(Scope scope, String source) {
        if (scope == null) {
            return BeanScope.SINGLETON;
        }
        String value = scope.value();
        if (!BeanScope.SINGLETON.equals(value) && !BeanScope.PROTOTYPE.equals(value)) {
            throw new BeansException("Unsupported scope '" + value + "' on " + source);
        }
        return value;
    }
}
