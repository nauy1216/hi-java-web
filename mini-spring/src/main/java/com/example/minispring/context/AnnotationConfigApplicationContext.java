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
    // 保存所有 Bean 的定义信息，key 是 Bean 名称，value 是 BeanDefinition。
    private final Map<String, BeanDefinition> beanDefinitions = new LinkedHashMap<>();
    // 保存已经完整创建并初始化完成的 singleton Bean。
    private final Map<String, Object> singletonObjects = new LinkedHashMap<>();
    // 保存已经实例化但还没完成属性注入和初始化的 singleton Bean，用于解决字段注入循环依赖。
    private final Map<String, Object> earlySingletonObjects = new LinkedHashMap<>();
    // 保存可以创建早期引用的工厂，模拟 Spring 的三级缓存设计。
    private final Map<String, Supplier<Object>> singletonFactories = new LinkedHashMap<>();
    // 保存 BeanPostProcessor，Bean 初始化前后会依次回调这些处理器。
    private final List<BeanPostProcessor> beanPostProcessors = new ArrayList<>();
    // 保存正在创建中的 Bean 名称，用来检测构造器循环依赖。
    private final Set<String> creatingBeans = new HashSet<>();
    // 保存类型转换服务，用于把字符串配置转换成 int、boolean 等目标类型。
    private final ConversionService conversionService = new DefaultConversionService();
    // 保存环境对象，负责读取 application.properties 并解析 ${...} 占位符。
    private final Environment environment = new StandardEnvironment("application.properties", conversionService);
    // 标记容器是否已经关闭，避免关闭后继续使用或重复销毁。
    private boolean closed;

    /**
     * 创建并启动容器。
     *
     * @param configClass 配置类，必须标注 {@code @ComponentScan}
     */
    public AnnotationConfigApplicationContext(Class<?> configClass) {
        // 从配置类的 @ComponentScan 中解析要扫描的基础包。
        String basePackage = resolveBasePackage(configClass);
        // 扫描基础包，收集所有 BeanDefinition。
        scanBeanDefinitions(basePackage);
        // 先实例化 BeanPostProcessor，因为普通 Bean 初始化时需要它们参与。
        instantiateBeanPostProcessors();
        // 创建所有 singleton Bean 的早期实例。
        instantiateSingletons();
        // 对已经创建的 singleton Bean 执行 @Value 和 @Autowired 字段注入。
        populateBeans();
        // 执行 Bean 初始化流程，包括 BeanPostProcessor 和 @PostConstruct。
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
        // 先检查容器是否已经关闭，关闭后不允许继续取 Bean。
        assertContextOpen();
        // 根据名称查找 BeanDefinition。
        BeanDefinition beanDefinition = beanDefinitions.get(name);
        // prototype Bean 每次获取都要创建一个全新的实例。
        if (beanDefinition != null && beanDefinition.isPrototype()) {
            // 创建、注入并初始化 prototype Bean。
            return createAndInitializeBean(beanDefinition);
        }
        // singleton Bean 只创建一次，后续从单例缓存中复用。
        if (beanDefinition != null && beanDefinition.isSingleton()) {
            // 获取已有 singleton，或者按需创建 singleton。
            return getOrCreateSingleton(beanDefinition);
        }

        // 兜底从 singletonObjects 中查找，主要覆盖手动提前放入的特殊对象。
        Object bean = singletonObjects.get(name);
        // 如果仍然找不到，说明容器里没有这个 Bean。
        if (bean == null) {
            // 抛出清晰异常告诉使用者 Bean 名称不存在。
            throw new BeansException("No bean named '" + name + "'");
        }
        // 返回找到的 Bean 实例。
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
        // 先检查容器是否仍然可用。
        assertContextOpen();
        // 复用按名称获取 Bean 的逻辑。
        Object bean = getBean(name);
        // 校验拿到的 Bean 是否能赋值给调用方要求的类型。
        if (!type.isAssignableFrom(bean.getClass())) {
            // 类型不匹配时抛出异常，避免调用方拿到错误对象后再出错。
            throw new BeansException("Bean '" + name + "' is not of type " + type.getName());
        }
        // 类型校验通过后执行安全转换。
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
        // 先检查容器是否仍然可用。
        assertContextOpen();
        // 如果用户要 ApplicationContext 类型，直接返回当前容器自身。
        if (type.isAssignableFrom(getClass())) {
            // 把 this 转成调用方要求的类型。
            return type.cast(this);
        }
        // Environment 是容器内置对象，不通过 BeanDefinition 注册。
        if (type.isAssignableFrom(environment.getClass())) {
            // 返回内置 Environment。
            return type.cast(environment);
        }
        // ConversionService 也是容器内置对象。
        if (type.isAssignableFrom(conversionService.getClass())) {
            // 返回内置 ConversionService。
            return type.cast(conversionService);
        }
        // 对普通业务类型，先从 BeanDefinition 中按类型解析唯一候选。
        BeanDefinition matchedDefinition = resolveBeanDefinitionByType(type);
        // 根据匹配到的 BeanDefinition 名称获取实例。
        Object matchedBean = getBean(matchedDefinition.getBeanName());
        // 转成调用方需要的泛型类型。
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
        // 容器关闭后不再允许发布事件。
        assertContextOpen();
        // 遍历所有已经创建完成的 singleton Bean。
        for (Map.Entry<String, Object> entry : singletonObjects.entrySet()) {
            // 取出当前 Bean 实例。
            Object bean = entry.getValue();
            // 只有实现 ApplicationListener 的 Bean 才是事件监听器。
            if (!(bean instanceof ApplicationListener)) {
                // 普通 Bean 不处理事件，继续下一个。
                continue;
            }
            // 根据监听器泛型判断它是否关心当前事件类型。
            if (!supportsEvent(bean, event)) {
                // 事件类型不匹配时跳过。
                continue;
            }
            // 调用监听器的 onApplicationEvent 方法。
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
        // close 是幂等操作，如果已经关闭过就直接返回。
        if (closed) {
            // 避免重复调用 destroy 方法。
            return;
        }
        // 标记容器已关闭。
        closed = true;
        // 按反向创建顺序销毁 singleton Bean。
        destroySingletons();
        // 清空完整单例池。
        singletonObjects.clear();
        // 清空早期单例池。
        earlySingletonObjects.clear();
        // 清空单例工厂缓存。
        singletonFactories.clear();
        // 清空 BeanPostProcessor 列表。
        beanPostProcessors.clear();
        // 清空正在创建的 Bean 记录。
        creatingBeans.clear();
    }

    /**
     * 从配置类中读取扫描包名。
     *
     * @param configClass 配置类
     * @return 要扫描的包名
     */
    private String resolveBasePackage(Class<?> configClass) {
        // 从配置类上读取 @ComponentScan。
        ComponentScan componentScan = configClass.getAnnotation(ComponentScan.class);
        // 没有 @ComponentScan 时，容器不知道应该扫描哪个包。
        if (componentScan == null) {
            // 直接抛出异常，提示配置类缺少必要注解。
            throw new BeansException("Missing @ComponentScan on " + configClass.getName());
        }
        // 返回注解中声明的基础包名。
        return componentScan.value();
    }

    /**
     * 确认容器仍处于可用状态。
     *
     * <p>容器关闭后，单例池已经被清空，再继续获取 Bean 容易制造很隐蔽的问题。
     * 所以这里直接抛出异常，明确告诉使用者：这个 ApplicationContext 已经不能再使用。</p>
     */
    private void assertContextOpen() {
        // 如果 closed 为 true，表示容器生命周期已经结束。
        if (closed) {
            // 抛出异常，避免用户继续访问已经清空的容器。
            throw new BeansException("ApplicationContext is already closed");
        }
    }

    /**
     * 扫描包路径，注册 BeanDefinition。
     *
     * @param basePackage 基础包名
     */
    private void scanBeanDefinitions(String basePackage) {
        // 使用工具类扫描基础包下的所有类。
        List<Class<?>> classes = ClassScanner.scan(basePackage);
        // 遍历每一个扫描到的候选类型。
        for (Class<?> candidate : classes) {
            // 过滤注解、接口、枚举和抽象类，只保留可以实例化的普通类。
            if (!isConcreteBeanClass(candidate)) {
                // 当前类型不能创建成 Bean，跳过。
                continue;
            }
            // 解析直接或组合的 @Component 注解。
            Component component = resolveComponentAnnotation(candidate);
            // 解析 @Configuration 注解，配置类也应该注册为 Bean。
            Configuration configuration = candidate.getAnnotation(Configuration.class);
            // 既不是组件也不是配置类，就不是容器要管理的 Bean。
            if (component == null && configuration == null) {
                // 跳过非 Bean 类型。
                continue;
            }

            // 根据注解或类名解析 Bean 名称。
            String beanName = resolveBeanName(candidate, component, configuration);
            // 根据 @Scope 解析作用域，默认 singleton。
            String scope = resolveScope(candidate);
            // 判断当前 Bean 是否被 @Primary 标记。
            boolean primary = candidate.isAnnotationPresent(Primary.class);
            // 创建并保存 BeanDefinition。
            beanDefinitions.put(beanName, new BeanDefinition(beanName, candidate, scope, primary));
            // 如果当前类是 @Configuration，还需要把里面的 @Bean 方法也注册成 BeanDefinition。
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
        // 注解类型不能作为普通 Bean 实例化。
        return !candidate.isAnnotation()
                // 接口不能直接 new 出实例。
                && !candidate.isInterface()
                // 枚举不是普通业务 Bean，这里不纳入容器管理。
                && !candidate.isEnum()
                // 抽象类不能直接实例化，所以也要过滤掉。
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
        // 只有 @Configuration 类中的 @Bean 方法才会被解析。
        if (!configurationClass.isAnnotationPresent(Configuration.class)) {
            // 普通组件类不处理 @Bean 方法。
            return;
        }

        // 遍历配置类自己声明的方法。
        for (Method method : configurationClass.getDeclaredMethods()) {
            // 查找方法上的 @Bean 注解。
            Bean bean = method.getAnnotation(Bean.class);
            // 没有 @Bean 的方法不是工厂方法。
            if (bean == null) {
                // 继续检查下一个方法。
                continue;
            }
            // @Bean 方法必须返回一个对象，void 没法注册成 Bean。
            if (Void.TYPE.equals(method.getReturnType())) {
                // 启动阶段直接报错，提示配置方法写法不正确。
                throw new BeansException("@Bean method must have return value: " + method);
            }

            // 解析 @Bean 生成的 Bean 名称。
            String beanName = resolveBeanMethodName(method, bean);
            // 解析 @Bean 方法上的作用域。
            String scope = resolveScope(method);
            // 判断 @Bean 方法是否被 @Primary 标记。
            boolean primary = method.isAnnotationPresent(Primary.class);
            // 把工厂方法信息保存进 BeanDefinition。
            BeanDefinition beanDefinition = new BeanDefinition(beanName, method.getReturnType(),
                    scope, primary, factoryBeanName, method);
            // 注册 @Bean 方法对应的 BeanDefinition。
            beanDefinitions.put(beanName, beanDefinition);
        }
    }

    /**
     * 实例化所有 BeanPostProcessor。
     *
     * <p>处理器必须先创建出来，后续普通 Bean 初始化时才能回调它们。</p>
     */
    private void instantiateBeanPostProcessors() {
        // 遍历所有 BeanDefinition。
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            // 只提前创建 BeanPostProcessor 类型的 Bean。
            if (!BeanPostProcessor.class.isAssignableFrom(beanDefinition.getBeanClass())) {
                // 普通 Bean 留到后续 singleton 创建阶段。
                continue;
            }
            // 创建 BeanPostProcessor 实例，此时还不会套用 BeanPostProcessor 自己。
            Object bean = createBean(beanDefinition);
            // 放入单例池，后续按名称获取时可以复用。
            singletonObjects.put(beanDefinition.getBeanName(), bean);
            // 加入处理器列表，普通 Bean 初始化时会依次调用。
            beanPostProcessors.add((BeanPostProcessor) bean);
        }
    }

    /**
     * 实例化所有单例 Bean。
     */
    private void instantiateSingletons() {
        // 遍历所有 BeanDefinition。
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            // prototype Bean 不在启动阶段创建，而是在每次 getBean 时创建。
            if (beanDefinition.isPrototype()) {
                // 跳过 prototype。
                continue;
            }
            // 创建或获取 singleton Bean 的早期实例。
            getOrCreateSingleton(beanDefinition);
        }
    }

    /**
     * 给所有 Bean 注入字段。
     */
    private void populateBeans() {
        // 遍历所有 BeanDefinition。
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            // prototype Bean 每次创建后单独注入，不参与启动阶段统一注入。
            if (beanDefinition.isPrototype()) {
                // 跳过 prototype。
                continue;
            }
            // 从生命周期缓存中拿到 singleton 半成品或成品。
            Object bean = getSingletonForLifecycle(beanDefinition.getBeanName());
            // 某些特殊情况下 Bean 可能还没创建成功。
            if (bean == null) {
                // 没有实例就跳过字段注入。
                continue;
            }
            // 对当前 Bean 执行 @Value 和 @Autowired 字段注入。
            injectFields(bean);
        }
    }

    /**
     * 执行所有 Bean 的初始化方法。
     */
    private void initializeBeans() {
        // 遍历所有 BeanDefinition。
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            // prototype Bean 不在启动阶段统一初始化。
            if (beanDefinition.isPrototype()) {
                // 跳过 prototype。
                continue;
            }
            // 取出当前 Bean 名称。
            String beanName = beanDefinition.getBeanName();
            // 获取生命周期阶段可用的 Bean 实例。
            Object bean = getSingletonForLifecycle(beanName);
            // 如果实例不存在，说明没有成功创建，跳过。
            if (bean == null) {
                // 继续下一个 Bean。
                continue;
            }
            // BeanPostProcessor 自己不再被其他 BeanPostProcessor 包装，保持启动逻辑简单。
            if (bean instanceof BeanPostProcessor) {
                // 跳过处理器自身初始化增强。
                continue;
            }
            // 执行所有 BeanPostProcessor 的初始化前回调。
            bean = applyBeanPostProcessorsBeforeInitialization(bean, beanName);
            // 执行 @PostConstruct 方法。
            invokePostConstruct(bean);
            // 执行所有 BeanPostProcessor 的初始化后回调，AOP 代理通常在这里生成。
            bean = applyBeanPostProcessorsAfterInitialization(bean, beanName);
            // 把最终成品 Bean 放入一级单例池。
            singletonObjects.put(beanName, bean);
            // 删除早期引用，避免后续拿到半成品。
            earlySingletonObjects.remove(beanName);
            // 删除单例工厂，生命周期已经结束。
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
        // 创建 prototype Bean 的原始实例。
        Object bean = createBean(beanDefinition);
        // 对 prototype Bean 执行字段注入。
        injectFields(bean);
        // 执行初始化前 BeanPostProcessor。
        bean = applyBeanPostProcessorsBeforeInitialization(bean, beanDefinition.getBeanName());
        // 执行 @PostConstruct。
        invokePostConstruct(bean);
        // 执行初始化后 BeanPostProcessor，并返回最终对象。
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
        // 先从一级缓存查找完整初始化后的 singleton。
        Object existing = singletonObjects.get(beanDefinition.getBeanName());
        // 找到成品 Bean 就直接返回。
        if (existing != null) {
            // 返回一级缓存中的 Bean。
            return existing;
        }

        // 再从二级缓存查找早期 singleton，用于字段注入循环依赖。
        Object earlyReference = earlySingletonObjects.get(beanDefinition.getBeanName());
        // 找到早期引用时直接返回。
        if (earlyReference != null) {
            // 返回半成品 Bean。
            return earlyReference;
        }

        // 最后尝试从三级缓存拿到创建早期引用的工厂。
        Supplier<Object> singletonFactory = singletonFactories.get(beanDefinition.getBeanName());
        // 如果工厂存在，说明 Bean 原始对象已经创建出来。
        if (singletonFactory != null) {
            // 调用工厂拿到早期 Bean 引用。
            Object bean = singletonFactory.get();
            // 把早期引用放入二级缓存。
            earlySingletonObjects.put(beanDefinition.getBeanName(), bean);
            // 用过的三级缓存工厂可以移除。
            singletonFactories.remove(beanDefinition.getBeanName());
            // 返回早期引用。
            return bean;
        }

        // 如果同一个 Bean 正在创建中又被构造器依赖回来，说明是构造器循环依赖。
        if (creatingBeans.contains(beanDefinition.getBeanName())) {
            // 构造器循环依赖没有半成品对象可暴露，所以直接报错。
            throw new BeansException("Circular constructor dependency detected for bean "
                    + beanDefinition.getBeanName());
        }

        // 标记当前 Bean 正在创建。
        creatingBeans.add(beanDefinition.getBeanName());
        // 创建过程结束后要清理 creatingBeans 标记。
        try {
            // 创建 Bean 原始对象。
            Object bean = createBean(beanDefinition);
            // 把原始对象包装成工厂放入三级缓存。
            singletonFactories.put(beanDefinition.getBeanName(), () -> bean);
            // 同时放入二级缓存，当前教学版直接暴露原始对象。
            earlySingletonObjects.put(beanDefinition.getBeanName(), bean);
            // 返回早期对象，后续 populate 和 initialize 会继续完善它。
            return bean;
        } finally {
            // 无论创建成功还是失败，都移除正在创建标记。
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
        // 优先从一级缓存拿完整初始化后的 Bean。
        Object singleton = singletonObjects.get(beanName);
        // 如果已经是成品 Bean，直接返回。
        if (singleton != null) {
            // 返回一级缓存对象。
            return singleton;
        }
        // 如果还没有成品 Bean，就返回二级缓存中的早期对象。
        return earlySingletonObjects.get(beanName);
    }

    /**
     * 创建单个 Bean 实例。
     *
     * @param beanDefinition Bean 定义
     * @return Bean 实例
     */
    private Object createBean(BeanDefinition beanDefinition) {
        // @Bean 方法声明的 Bean 需要通过配置类工厂方法创建。
        if (beanDefinition.isFactoryMethodBean()) {
            // 委托给工厂方法创建逻辑。
            return createBeanFromFactoryMethod(beanDefinition);
        }

        // 普通组件 Bean 通过构造器反射创建。
        try {
            // 根据规则选择一个构造器。
            Constructor<?> constructor = resolveConstructor(beanDefinition.getBeanClass());
            // 解析构造器参数依赖。
            Object[] args = resolveConstructorArguments(constructor);
            // 允许调用非 public 构造器。
            constructor.setAccessible(true);
            // 反射调用构造器创建 Bean 实例。
            return constructor.newInstance(args);
        } catch (Exception ex) {
            // 创建失败时包装成 BeansException，并带上 Bean 名称方便定位。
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
        // 通过 @Bean 方法创建对象时同样可能发生反射异常。
        try {
            // 先获取配置类 Bean，也就是工厂 Bean。
            Object factoryBean = getBean(beanDefinition.getFactoryBeanName());
            // 取出 @Bean 对应的工厂方法。
            Method factoryMethod = beanDefinition.getFactoryMethod();
            // 解析工厂方法参数，支持按类型和 @Qualifier 注入。
            Object[] args = resolveMethodArguments(factoryMethod);
            // 允许调用非 public 的 @Bean 方法。
            factoryMethod.setAccessible(true);
            // 反射调用工厂方法创建真正的 Bean。
            Object bean = factoryMethod.invoke(factoryBean, args);
            // @Bean 方法返回 null 会让容器后续无法管理实例。
            if (bean == null) {
                // 直接抛出异常提醒配置方法不应该返回 null。
                throw new BeansException("@Bean method returned null: " + factoryMethod);
            }
            // 返回工厂方法创建出的 Bean。
            return bean;
        } catch (Exception ex) {
            // 包装创建失败异常，并带上 @Bean 名称。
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
        // 获取当前类声明的所有构造器。
        Constructor<?>[] constructors = beanClass.getDeclaredConstructors();
        // 如果只有一个构造器，不管有参还是无参都直接使用。
        if (constructors.length == 1) {
            // 返回唯一构造器。
            return constructors[0];
        }

        // 多个构造器时，优先寻找无参构造器。
        for (Constructor<?> constructor : constructors) {
            // 参数数量为 0 表示无参构造器。
            if (constructor.getParameterCount() == 0) {
                // 返回无参构造器。
                return constructor;
            }
        }

        // 多个有参构造器会让教学版无法判断应该选择哪个。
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
        // 获取构造器每个参数的类型。
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        // 获取构造器每个参数上的注解，例如 @Qualifier。
        Annotation[][] parameterAnnotations = constructor.getParameterAnnotations();
        // 使用统一逻辑解析可执行成员的参数。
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
        // 获取方法每个参数的类型。
        Class<?>[] parameterTypes = method.getParameterTypes();
        // 获取方法每个参数上的注解。
        Annotation[][] parameterAnnotations = method.getParameterAnnotations();
        // 使用统一逻辑解析 @Bean 方法参数。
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
        // 创建和参数数量相同的数组，用来保存最终参数值。
        Object[] args = new Object[parameterTypes.length];
        // 逐个解析参数。
        for (int i = 0; i < parameterTypes.length; i++) {
            // 从当前参数的注解中查找 @Qualifier。
            Qualifier qualifier = findQualifier(parameterAnnotations[i]);
            // 根据参数类型和可选 Qualifier 解析依赖对象。
            args[i] = resolveDependency(parameterTypes[i], qualifier);
        }
        // 返回完整参数数组。
        return args;
    }

    /**
     * 给 Bean 注入 {@code @Value} 和 {@code @Autowired} 字段。
     *
     * @param bean Bean 实例
     */
    private void injectFields(Object bean) {
        // 遍历 Bean 类中声明的所有字段。
        for (Field field : bean.getClass().getDeclaredFields()) {
            // 如果字段有 @Value，就注入配置值。
            injectValueField(bean, field);
            // 如果字段有 @Autowired，就注入 Bean 依赖。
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
        // 读取字段上的 @Value 注解。
        Value value = field.getAnnotation(Value.class);
        // 没有 @Value 的字段不需要配置注入。
        if (value == null) {
            // 直接返回。
            return;
        }

        // 从 Environment 解析占位符，并转换成字段目标类型。
        Object resolvedValue = environment.resolveRequiredPlaceholder(value.value(), field.getType());
        // 通过反射把解析后的值设置到字段上。
        setField(bean, field, resolvedValue);
    }

    /**
     * 处理 {@code @Autowired} 字段。
     *
     * @param bean Bean 实例
     * @param field 字段
     */
    private void injectAutowiredField(Object bean, Field field) {
        // 读取字段上的 @Autowired 注解。
        Autowired autowired = field.getAnnotation(Autowired.class);
        // 没有 @Autowired 的字段不需要依赖注入。
        if (autowired == null) {
            // 直接返回。
            return;
        }

        // 读取可选的 @Qualifier，用于指定依赖 Bean 名称。
        Qualifier qualifier = field.getAnnotation(Qualifier.class);
        // 根据字段类型和 Qualifier 解析依赖对象。
        Object dependency = resolveDependency(field.getType(), qualifier);
        // 通过反射把依赖对象设置到字段上。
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
        // ApplicationContext 是容器内置依赖，可以直接注入当前对象。
        if (dependencyType.isAssignableFrom(getClass())) {
            // 返回当前容器。
            return this;
        }
        // Environment 也是容器内置依赖。
        if (dependencyType.isAssignableFrom(environment.getClass())) {
            // 返回内置环境对象。
            return environment;
        }
        // ConversionService 也是容器内置依赖。
        if (dependencyType.isAssignableFrom(conversionService.getClass())) {
            // 返回内置类型转换服务。
            return conversionService;
        }
        // 如果注入点写了 @Qualifier，就按名称和类型一起查找。
        if (qualifier != null) {
            // 返回指定名称的依赖 Bean。
            return getBean(qualifier.value(), dependencyType);
        }
        // 没有 @Qualifier 时，按类型查找唯一 Bean 或 @Primary Bean。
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
        // 保存所有能够赋值给目标类型的候选 BeanDefinition。
        List<BeanDefinition> candidates = new ArrayList<>();
        // 遍历所有 BeanDefinition。
        for (BeanDefinition beanDefinition : beanDefinitions.values()) {
            // 如果目标类型是 BeanClass 的父类或接口，就认为候选匹配。
            if (type.isAssignableFrom(beanDefinition.getBeanClass())) {
                // 加入候选列表。
                candidates.add(beanDefinition);
            }
        }

        // 没有任何候选 Bean。
        if (candidates.isEmpty()) {
            // 抛出没有该类型 Bean 的异常。
            throw new BeansException("No bean of type " + type.getName());
        }
        // 只有一个候选 Bean 时不需要 @Primary。
        if (candidates.size() == 1) {
            // 直接返回唯一候选。
            return candidates.get(0);
        }

        // 多个候选 Bean 时，需要继续筛选 @Primary。
        List<BeanDefinition> primaryCandidates = new ArrayList<>();
        // 遍历所有候选 Bean。
        for (BeanDefinition candidate : candidates) {
            // 找出被 @Primary 标记的候选。
            if (candidate.isPrimary()) {
                // 加入 primary 候选列表。
                primaryCandidates.add(candidate);
            }
        }

        // 如果刚好只有一个 @Primary，就使用它。
        if (primaryCandidates.size() == 1) {
            // 返回唯一 primary Bean。
            return primaryCandidates.get(0);
        }
        // 如果有多个 @Primary，容器仍然无法判断该选谁。
        if (primaryCandidates.size() > 1) {
            // 抛出多个 primary 的异常。
            throw new BeansException("More than one primary bean of type " + type.getName()
                    + ": " + joinBeanNames(primaryCandidates));
        }

        // 多个候选且没有 @Primary，要求用户使用 @Qualifier 或 @Primary 明确选择。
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
        // 遍历单个参数上的所有注解。
        for (Annotation annotation : annotations) {
            // 判断当前注解是不是 @Qualifier。
            if (annotation instanceof Qualifier) {
                // 找到后返回给依赖解析逻辑使用。
                return (Qualifier) annotation;
            }
        }
        // 没有找到 @Qualifier。
        return null;
    }

    /**
     * 拼接 Bean 名称，便于异常信息告诉用户当前到底匹配到了哪些 Bean。
     *
     * @param definitions BeanDefinition 列表
     * @return 逗号分隔的 Bean 名称
     */
    private String joinBeanNames(List<BeanDefinition> definitions) {
        // 创建 Bean 名称列表。
        List<String> beanNames = new ArrayList<>();
        // 遍历所有 BeanDefinition。
        for (BeanDefinition definition : definitions) {
            // 取出 Bean 名称并加入列表。
            beanNames.add(definition.getBeanName());
        }
        // 用逗号拼接成适合异常信息阅读的字符串。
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
        // 反射设置字段可能因为访问权限失败，所以需要捕获异常。
        try {
            // 允许给 private 字段赋值。
            field.setAccessible(true);
            // 把解析好的值设置到目标 Bean 的字段上。
            field.set(bean, value);
        } catch (IllegalAccessException ex) {
            // 字段注入失败时，包装 Bean 名称和字段名，方便排查。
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
        // 遍历 Bean 类中声明的所有方法。
        for (Method method : bean.getClass().getDeclaredMethods()) {
            // 只处理标注了 @PostConstruct 的方法。
            if (method.getAnnotation(PostConstruct.class) == null) {
                // 没有注解的方法跳过。
                continue;
            }
            // 教学版要求 @PostConstruct 方法不能有参数。
            if (method.getParameterCount() != 0) {
                // 有参数就抛出配置错误。
                throw new BeansException("@PostConstruct method must have no parameters: " + method);
            }
            // 反射调用初始化方法。
            try {
                // 允许调用 private 初始化方法。
                method.setAccessible(true);
                // 调用 @PostConstruct 方法。
                method.invoke(bean);
            } catch (Exception ex) {
                // 初始化方法执行失败时包装为 BeansException。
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
        // current 保存每个处理器处理后的最新 Bean 对象。
        Object current = bean;
        // 按注册顺序调用所有 BeanPostProcessor。
        for (BeanPostProcessor processor : beanPostProcessors) {
            // 执行初始化前回调，并允许处理器返回替换后的对象。
            current = processor.postProcessBeforeInitialization(current, beanName);
        }
        // 返回所有处理器处理后的对象。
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
        // current 保存每个处理器处理后的最新 Bean 对象。
        Object current = bean;
        // 按注册顺序调用所有 BeanPostProcessor。
        for (BeanPostProcessor processor : beanPostProcessors) {
            // 执行初始化后回调，AOP 代理通常在这个阶段产生。
            current = processor.postProcessAfterInitialization(current, beanName);
        }
        // 返回最终 Bean 对象。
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
        // 解析监听器泛型上声明的事件类型。
        Class<?> eventType = resolveListenerEventType(listener.getClass());
        // 没有声明泛型时接收全部事件；声明了泛型时只接收兼容类型事件。
        return eventType == null || eventType.isAssignableFrom(event.getClass());
    }

    /**
     * 解析监听器声明的事件泛型类型。
     *
     * @param listenerClass 监听器类型
     * @return 事件类型；无法解析时返回 null
     */
    private Class<?> resolveListenerEventType(Class<?> listenerClass) {
        // 遍历监听器类直接实现的所有接口。
        for (Type genericInterface : listenerClass.getGenericInterfaces()) {
            // 尝试从当前接口声明中解析 ApplicationListener<E> 的 E。
            Class<?> eventType = resolveEventTypeFromInterface(genericInterface);
            // 解析成功就返回事件类型。
            if (eventType != null) {
                // 返回监听器关心的事件类型。
                return eventType;
            }
        }

        // 如果当前类没有解析到，就继续检查父类。
        Class<?> superClass = listenerClass.getSuperclass();
        // 到 Object 或没有父类时停止递归。
        if (superClass == null || Object.class.equals(superClass)) {
            // 返回 null 表示无法解析明确事件类型。
            return null;
        }
        // 递归解析父类上的监听器泛型。
        return resolveListenerEventType(superClass);
    }

    /**
     * 从一个接口声明中解析 {@code ApplicationListener<E>} 的 E。
     *
     * @param genericInterface 接口声明
     * @return 事件类型；无法解析时返回 null
     */
    private Class<?> resolveEventTypeFromInterface(Type genericInterface) {
        // 没有泛型参数的接口无法解析事件类型。
        if (!(genericInterface instanceof ParameterizedType)) {
            // 返回 null 表示解析失败。
            return null;
        }

        // 转成 ParameterizedType 后才能读取原始接口和泛型参数。
        ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
        // 只解析 ApplicationListener<E> 这种接口。
        if (!ApplicationListener.class.equals(parameterizedType.getRawType())) {
            // 其他泛型接口不处理。
            return null;
        }

        // 获取 ApplicationListener<E> 中的第一个泛型参数 E。
        Type eventType = parameterizedType.getActualTypeArguments()[0];
        // 当前教学版只支持 E 是普通 Class 的情况。
        if (eventType instanceof Class<?>) {
            // 返回事件 Class。
            return (Class<?>) eventType;
        }
        // 泛型参数不是 Class 时暂不支持。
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
        // 调用监听器时可能抛出业务异常。
        try {
            // 同步调用监听器方法。
            listener.onApplicationEvent(event);
        } catch (Exception ex) {
            // 包装监听器 Bean 名称，方便定位哪个监听器失败。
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
        // 复制一份 Bean 名称列表，避免销毁过程中修改原 Map 影响遍历。
        List<String> beanNames = new ArrayList<>(singletonObjects.keySet());
        // 从最后创建的 Bean 开始反向销毁。
        for (int i = beanNames.size() - 1; i >= 0; i--) {
            // 取出当前要销毁的 Bean 名称。
            String beanName = beanNames.get(i);
            // 根据名称从单例池中取出 Bean。
            Object bean = singletonObjects.get(beanName);
            // 执行单个 Bean 的销毁逻辑。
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
        // 当前只销毁实现 DisposableBean 的 Bean。
        if (!(bean instanceof DisposableBean)) {
            // 没有实现销毁接口就无需处理。
            return;
        }

        // 调用 destroy 方法时可能抛出异常。
        try {
            // 执行用户自定义销毁逻辑。
            ((DisposableBean) bean).destroy();
        } catch (Exception ex) {
            // 销毁失败时包装 Bean 名称，方便定位。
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
        // 如果 @Component 直接指定了名称，优先使用它。
        if (component != null && !component.value().isBlank()) {
            // 返回 @Component 的 value。
            return component.value();
        }
        // 尝试从 @Controller 等组合注解上读取名称。
        String stereotypeBeanName = resolveStereotypeBeanName(beanClass);
        // 组合注解指定了名称时，使用组合注解名称。
        if (!stereotypeBeanName.isBlank()) {
            // 返回组合注解 value。
            return stereotypeBeanName;
        }
        // 如果 @Configuration 指定了名称，则使用配置类名称。
        if (configuration != null && !configuration.value().isBlank()) {
            // 返回 @Configuration 的 value。
            return configuration.value();
        }
        // 所有注解都没有指定名称时，使用类名生成默认 Bean 名称。
        String simpleName = beanClass.getSimpleName();
        // 默认规则是类名首字母小写，例如 UserService -> userService。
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
        // 先查找类上是否直接标注 @Component。
        Component directComponent = beanClass.getAnnotation(Component.class);
        // 直接标注时可以立即返回。
        if (directComponent != null) {
            // 返回直接注解。
            return directComponent;
        }

        // 遍历类上的所有注解，查找组合注解。
        for (Annotation annotation : beanClass.getAnnotations()) {
            // 如果某个注解类型本身标了 @Component，就认为它是组件注解。
            Component metaComponent = annotation.annotationType().getAnnotation(Component.class);
            // 找到组合注解后返回元注解。
            if (metaComponent != null) {
                // 返回组合注解上的 @Component。
                return metaComponent;
            }
        }
        // 没有直接或组合 @Component。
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
        // 遍历类上的所有注解。
        for (Annotation annotation : beanClass.getAnnotations()) {
            // 只关心元注解中包含 @Component 的组合注解。
            if (annotation.annotationType().getAnnotation(Component.class) == null) {
                // 普通注解跳过。
                continue;
            }
            // 尝试读取组合注解的 value 方法。
            try {
                // 通过反射找到 value() 方法。
                Method valueMethod = annotation.annotationType().getDeclaredMethod("value");
                // 调用 value() 读取注解中填写的 Bean 名称。
                Object value = valueMethod.invoke(annotation);
                // 只有非空字符串才被当成 Bean 名称。
                if (value instanceof String && !((String) value).isBlank()) {
                    // 返回组合注解上声明的名称。
                    return (String) value;
                }
            } catch (NoSuchMethodException ex) {
                // 组合注解没有 value 方法时，说明它不能提供 Bean 名称。
                return "";
            } catch (Exception ex) {
                // 读取注解值失败时包装为 BeansException。
                throw new BeansException("Failed to read component name from "
                        + annotation.annotationType().getName(), ex);
            }
        }
        // 没有任何组合注解提供 Bean 名称。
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
        // @Bean("xxx") 显式指定名称时优先使用注解值。
        if (!bean.value().isBlank()) {
            // 返回 @Bean 的 value。
            return bean.value();
        }
        // 没有指定名称时，默认使用方法名作为 Bean 名称。
        return method.getName();
    }

    /**
     * 解析 Bean scope。
     *
     * @param beanClass Bean 类型
     * @return scope 名称
     */
    private String resolveScope(Class<?> beanClass) {
        // 读取类上的 @Scope 注解。
        Scope scope = beanClass.getAnnotation(Scope.class);
        // 使用统一逻辑解析 scope。
        return resolveScope(scope, beanClass.getName());
    }

    /**
     * 解析 {@code @Bean} 方法的 Bean scope。
     *
     * @param method @Bean 方法
     * @return scope 名称
     */
    private String resolveScope(Method method) {
        // 读取 @Bean 方法上的 @Scope 注解。
        Scope scope = method.getAnnotation(Scope.class);
        // 使用统一逻辑解析 scope，并把方法签名作为异常来源。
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
        // 没有 @Scope 时默认使用 singleton。
        if (scope == null) {
            // 返回默认单例作用域。
            return BeanScope.SINGLETON;
        }
        // 读取 @Scope 中填写的作用域名称。
        String value = scope.value();
        // 当前教学版只支持 singleton 和 prototype。
        if (!BeanScope.SINGLETON.equals(value) && !BeanScope.PROTOTYPE.equals(value)) {
            // 遇到不支持的 scope 时直接抛出异常。
            throw new BeansException("Unsupported scope '" + value + "' on " + source);
        }
        // 返回合法的 scope 名称。
        return value;
    }
}
