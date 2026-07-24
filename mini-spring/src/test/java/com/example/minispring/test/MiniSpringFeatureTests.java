package com.example.minispring.test;

import com.example.minispring.aop.LogAnnotationBeanPostProcessor;
import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispring.context.ApplicationContext;
import com.example.minispring.context.env.ConversionService;
import com.example.minispring.context.env.Environment;
import com.example.minispring.test.config.AppConfig;
import com.example.minispring.test.event.UserCreatedLogListener;
import com.example.minispring.test.external.ExternalMessageClient;
import com.example.minispring.test.processor.LifecycleTraceBeanPostProcessor;
import com.example.minispring.test.repository.UserRepository;
import com.example.minispring.test.service.AppInfoService;
import com.example.minispring.test.service.AppMode;
import com.example.minispring.test.service.CircularAService;
import com.example.minispring.test.service.CircularBService;
import com.example.minispring.test.service.EnvironmentDemoService;
import com.example.minispring.test.service.GreetingService;
import com.example.minispring.test.service.QualifiedUserService;
import com.example.minispring.test.service.RequestIdGenerator;
import com.example.minispring.test.service.ResourceHolder;
import com.example.minispring.test.service.UserRegistrationService;
import com.example.minispring.test.service.UserService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * mini-spring 功能覆盖测试。
 *
 * <p>这个类集中验证当前 mini-spring 已实现的所有功能。
 * 测试代码放在 {@code src/test/java}，主源码只保留框架本身，方便 mini-spring 作为库被其他项目依赖。</p>
 */
public final class MiniSpringFeatureTests {
    /**
     * 运行全部功能覆盖测试。
     */
    @Test
    void shouldSupportAllImplementedMiniSpringFeatures() {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        UserService userService = context.getBean(UserService.class);
        AppInfoService appInfoService = context.getBean("appInfoService", AppInfoService.class);
        UserRepository userRepository = context.getBean(UserRepository.class);
        UserRepository namedRepository = context.getBean("userRepository", UserRepository.class);
        QualifiedUserService qualifiedUserService = context.getBean(QualifiedUserService.class);
        ResourceHolder resourceHolder = context.getBean(ResourceHolder.class);
        GreetingService greetingService = context.getBean(GreetingService.class);
        UserRegistrationService userRegistrationService = context.getBean(UserRegistrationService.class);
        UserCreatedLogListener userCreatedLogListener = context.getBean(UserCreatedLogListener.class);
        ExternalMessageClient externalMessageClient = context.getBean(ExternalMessageClient.class);
        ExternalMessageClient namedExternalMessageClient = context.getBean("externalMessageClient", ExternalMessageClient.class);
        EnvironmentDemoService environmentDemoService = context.getBean(EnvironmentDemoService.class);
        Environment environment = context.getBean(Environment.class);
        ConversionService conversionService = context.getBean(ConversionService.class);
        CircularAService circularAService = context.getBean(CircularAService.class);
        CircularBService circularBService = context.getBean(CircularBService.class);
        LifecycleTraceBeanPostProcessor processor = context.getBean(LifecycleTraceBeanPostProcessor.class);
        LogAnnotationBeanPostProcessor logProcessor = context.getBean(LogAnnotationBeanPostProcessor.class);

        assertBeanPostProcessor(processor);
        assertPostConstruct(userService, appInfoService);
        assertConstructorInjection(userService, userRepository);
        assertAutowired(userService, appInfoService);
        assertValue(appInfoService);
        assertEnvironmentAndConversionService(environmentDemoService, environment, conversionService);
        assertGetBean(userRepository, namedRepository);
        assertQualifier(qualifiedUserService);
        assertConfigurationAndBean(externalMessageClient, namedExternalMessageClient);
        assertAop(greetingService, logProcessor);
        assertEvent(context, userRegistrationService, userCreatedLogListener);
        assertCircularDependency(circularAService, circularBService);
        assertScope(context, userService);
        assertBusinessMethod(userService);
        assertCloseAndDisposableBean(context, resourceHolder);
    }

    /**
     * 验证 singleton 和 prototype scope。
     *
     * @param context mini-spring 容器
     * @param userService 已获取的单例 UserService
     */
    private static void assertScope(ApplicationContext context, UserService userService) {
        UserService anotherUserService = context.getBean(UserService.class);
        assertSame(userService, anotherUserService, "singleton bean should return same instance");

        RequestIdGenerator first = context.getBean(RequestIdGenerator.class);
        RequestIdGenerator second = context.getBean(RequestIdGenerator.class);
        assertNotSame(first, second, "prototype bean should return new instance each time");
        assertTrue(!first.getRequestId().equals(second.getRequestId()), "prototype bean should run initialization each time");
        System.out.println("[test] @Scope singleton/prototype passed");
    }

    /**
     * 验证 BeanPostProcessor before/after 回调已执行。
     *
     * @param processor 测试用 BeanPostProcessor
     */
    private static void assertBeanPostProcessor(LifecycleTraceBeanPostProcessor processor) {
        assertTrue(processor.hasBefore("userService"), "BeanPostProcessor before should process userService");
        assertTrue(processor.hasAfter("userService"), "BeanPostProcessor after should process userService");
        assertTrue(processor.hasBefore("appInfoService"), "BeanPostProcessor before should process appInfoService");
        assertTrue(processor.hasAfter("appInfoService"), "BeanPostProcessor after should process appInfoService");
        System.out.println("[test] BeanPostProcessor before/after executed");
    }

    /**
     * 验证 {@code @PostConstruct} 已执行。
     *
     * @param userService 用户 Service
     * @param appInfoService 应用信息 Service
     */
    private static void assertPostConstruct(UserService userService, AppInfoService appInfoService) {
        assertTrue(userService.isInitialized(), "@PostConstruct should initialize UserService");
        assertTrue(appInfoService.isInitialized(), "@PostConstruct should initialize AppInfoService");
        System.out.println("[test] @PostConstruct executed");
    }

    /**
     * 验证构造器注入已完成依赖注入。
     *
     * @param userService 用户 Service
     * @param userRepository 用户仓储
     */
    private static void assertConstructorInjection(UserService userService, UserRepository userRepository) {
        assertSame(userRepository, userService.getUserRepository(), "constructor should inject UserRepository");
        System.out.println("[test] constructor injection injected dependencies");
    }

    /**
     * 验证 {@code @Autowired} 字段注入仍然可用。
     *
     * @param userService 用户 Service
     * @param appInfoService 应用信息 Service
     */
    private static void assertAutowired(UserService userService, AppInfoService appInfoService) {
        assertSame(appInfoService, userService.getAppInfoService(), "@Autowired should inject AppInfoService");
        System.out.println("[test] @Autowired injected dependencies");
    }

    /**
     * 验证 {@code @Value} 已从配置文件注入值。
     *
     * @param appInfoService 应用信息 Service
     */
    private static void assertValue(AppInfoService appInfoService) {
        assertEquals("mini-spring", appInfoService.getAppName(), "@Value should inject app.name");
        assertEquals("1.0.0", appInfoService.getAppVersion(), "@Value should inject app.version");
        System.out.println("[test] @Value injected configuration values");
    }

    /**
     * 验证 Environment 和 ConversionService。
     *
     * @param environmentDemoService 演示配置注入的 Bean
     * @param environment 容器中的 Environment
     * @param conversionService 容器中的 ConversionService
     */
    private static void assertEnvironmentAndConversionService(EnvironmentDemoService environmentDemoService,
                                                             Environment environment,
                                                             ConversionService conversionService) {
        assertTrue(environmentDemoService.getServerPort() == 8080, "Environment should inject int value");
        assertTrue(environmentDemoService.isFeatureEnabled(), "Environment should inject boolean value");
        assertTrue(environmentDemoService.getTimeoutMillis() == 3000L, "Environment should inject long value");
        assertTrue(Math.abs(environmentDemoService.getSampleRate() - 0.75D) < 0.000001D,
                "Environment should inject double value");
        assertTrue(environmentDemoService.getAppMode() == AppMode.DEV, "Environment should inject enum value");
        assertEquals("hello-default", environmentDemoService.getDefaultMessage(),
                "Environment should support placeholder default value");

        assertSame(environment, environmentDemoService.getEnvironment(), "Environment should be injectable");
        assertSame(conversionService, environmentDemoService.getConversionService(),
                "ConversionService should be injectable");
        assertTrue(environment.getProperty("server.port", Integer.class) == 8080,
                "Environment should convert property by target type");
        assertTrue(conversionService.convert("true", Boolean.class),
                "ConversionService should convert String to Boolean");
        System.out.println("[test] Environment + ConversionService passed");
    }

    /**
     * 验证按名称和按类型获取 Bean。
     *
     * @param userRepository 按类型获取的仓储
     * @param namedRepository 按名称和类型获取的仓储
     */
    private static void assertGetBean(UserRepository userRepository, UserRepository namedRepository) {
        assertSame(userRepository, namedRepository, "getBean(Class) and getBean(String, Class) should return same repository");
        System.out.println("[test] @ComponentScan scanned test package");
        System.out.println("[test] @Component registered beans");
        System.out.println("[test] @Primary selected default dependency");
        System.out.println("[test] getBean(String), getBean(String, Class), getBean(Class) passed");
    }

    /**
     * 验证 {@code @Qualifier} 可以在多个同类型 Bean 中指定依赖。
     *
     * @param qualifiedUserService 使用 @Qualifier 指定仓储的 Service
     */
    private static void assertQualifier(QualifiedUserService qualifiedUserService) {
        String message = qualifiedUserService.hello(1001L);
        assertEquals("Qualified hello mysql-user-1001", message, "@Qualifier should inject mysqlUserRepository");
        System.out.println("[test] @Qualifier selected named dependency");
    }

    /**
     * 验证 {@code @Configuration + @Bean}。
     *
     * <p>ExternalMessageClient 没有 {@code @Component}，只能通过配置类的 {@code @Bean}
     * 方法进入容器。这里同时验证按类型和按名称获取到的是同一个 singleton。</p>
     *
     * @param externalMessageClient 按类型获取的外部客户端
     * @param namedExternalMessageClient 按名称获取的外部客户端
     */
    private static void assertConfigurationAndBean(ExternalMessageClient externalMessageClient,
                                                   ExternalMessageClient namedExternalMessageClient) {
        assertSame(externalMessageClient, namedExternalMessageClient,
                "@Bean singleton should support getBean(Class) and getBean(String, Class)");
        String message = externalMessageClient.buildMessage(1001L);
        assertEquals("message to user-1001", message,
                "@Bean method should create bean with injected method arguments");
        System.out.println("[test] @Configuration + @Bean registered manual bean");
    }

    /**
     * 验证简化版 AOP。
     *
     * <p>这里重点验证三件事：</p>
     *
     * <ol>
     *   <li>从容器拿到的是 JDK 动态代理对象</li>
     *   <li>调用接口方法仍然可以得到正确业务结果</li>
     *   <li>{@code @Log} 对应的 BeanPostProcessor 记录到了方法调用</li>
     * </ol>
     *
     * @param greetingService 被 AOP 代理的接口 Bean
     * @param logProcessor 处理 @Log 的 BeanPostProcessor
     */
    private static void assertAop(GreetingService greetingService, LogAnnotationBeanPostProcessor logProcessor) {
        assertTrue(Proxy.isProxyClass(greetingService.getClass()), "AOP bean should be JDK proxy");
        String message = greetingService.greet("mini-spring");
        assertEquals("Hello mini-spring", message, "AOP proxy should return target method result");
        assertTrue(logProcessor.hasInvocation("defaultGreetingService", "greet"), "@Log should intercept greet method");
        assertTrue(logProcessor.getInvocationCount("defaultGreetingService", "greet") == 1,
                "@Log should record one greet invocation");
        System.out.println("[test] AOP JDK proxy and @Log passed");
    }

    /**
     * 验证同步事件机制。
     *
     * <p>这里通过 UserRegistrationService 发布 {@code UserCreatedEvent}，
     * 再验证 UserCreatedLogListener 是否收到了事件。</p>
     *
     * @param context mini-spring 容器
     * @param userRegistrationService 发布事件的业务 Bean
     * @param userCreatedLogListener 接收事件的监听器 Bean
     */
    private static void assertEvent(ApplicationContext context, UserRegistrationService userRegistrationService,
                                    UserCreatedLogListener userCreatedLogListener) {
        assertSame(context, userRegistrationService.getApplicationContext(),
                "ApplicationContext should be injectable into application beans");
        userRegistrationService.register(2001L, "event-user");
        assertTrue(userCreatedLogListener.getEventCount() == 1,
                "ApplicationListener should receive published event");
        assertTrue(userCreatedLogListener.getLastUserId() == 2001L,
                "ApplicationListener should receive event data");
        assertEquals("event-user", userCreatedLogListener.getLastUsername(),
                "ApplicationListener should receive username");
        System.out.println("[test] ApplicationEvent publishEvent/ApplicationListener passed");
    }

    /**
     * 验证 singleton 字段注入循环依赖。
     *
     * <p>这里验证 A 里注入了 B，B 里又注入了同一个 A。
     * 这类循环依赖可以通过提前暴露半成品 singleton Bean 解决。</p>
     *
     * @param circularAService 循环依赖 Bean A
     * @param circularBService 循环依赖 Bean B
     */
    private static void assertCircularDependency(CircularAService circularAService, CircularBService circularBService) {
        assertSame(circularBService, circularAService.getCircularBService(),
                "CircularAService should inject CircularBService");
        assertSame(circularAService, circularBService.getCircularAService(),
                "CircularBService should inject CircularAService");
        assertEquals("A->B->A", circularAService.callBThenBackToA(),
                "Circular dependency should allow A -> B -> A call chain");
        System.out.println("[test] circular dependency field injection passed");
    }

    /**
     * 验证业务方法可以使用被注入的依赖。
     *
     * @param userService 用户 Service
     */
    private static void assertBusinessMethod(UserService userService) {
        String message = userService.hello(1001L);
        assertEquals("Hello user-1001 from mini-spring 1.0.0", message, "UserService hello result");
        System.out.println("[test] " + message);
    }

    /**
     * 验证 {@code close()} 会触发 {@code DisposableBean.destroy()}。
     *
     * @param context mini-spring 容器
     * @param resourceHolder 测试用资源 Bean
     */
    private static void assertCloseAndDisposableBean(ApplicationContext context, ResourceHolder resourceHolder) {
        assertTrue(!resourceHolder.isDestroyed(), "DisposableBean should not be destroyed before context.close()");
        context.close();
        assertTrue(resourceHolder.isDestroyed(), "context.close() should call DisposableBean.destroy()");
        context.close();
        System.out.println("[test] close() called DisposableBean.destroy");
    }
}
