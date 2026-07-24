# mini-spring

一个用于新手学习 Spring IoC 原理的极简项目。

## 已实现功能

| 功能 | 说明 |
| --- | --- |
| `ApplicationContext` | 容器入口 |
| `AnnotationConfigApplicationContext` | 基于注解配置启动容器 |
| `BeanDefinition` | 保存 Bean 名称、Class、scope 和 primary 标记 |
| `@ComponentScan` | 指定扫描包 |
| `@Component` | 标记 Bean 类 |
| `@Configuration` | 标记 Java 配置类 |
| `@Bean` | 通过配置方法手动声明 Bean |
| 单例 Bean | 容器启动时创建所有 Bean |
| `@Scope` | 支持 `singleton` 和 `prototype` |
| 构造器注入 | 单构造器参数按类型注入 |
| `@Autowired` | 字段依赖注入 |
| 循环依赖 | 支持 singleton 字段注入循环依赖 |
| `@Qualifier` | 同类型多个 Bean 时，按 Bean 名称指定注入对象 |
| `@Primary` | 同类型多个 Bean 时，指定默认优先 Bean |
| `@Value` | 通过 Environment 读取配置并注入字段 |
| `Environment` | 统一读取 JVM 系统属性、环境变量和 `application.properties` |
| `ConversionService` | 把字符串配置转换成 Java 目标类型 |
| `@PostConstruct` | 属性注入完成后执行初始化方法 |
| `BeanPostProcessor` | Bean 初始化前后扩展点 |
| `DisposableBean` | 容器关闭时释放 Bean 持有的资源 |
| `close()` | 关闭容器并销毁 singleton Bean |
| 简化版 AOP | 基于 JDK 动态代理增强实现了接口的 Bean |
| `@Log` | 标注类或方法后自动打印入参、返回值和耗时 |
| 事件机制 | 支持同步发布事件和按泛型匹配监听器 |
| `ApplicationEvent` | 应用事件基类 |
| `ApplicationListener` | 应用事件监听器 |
| `publishEvent()` | 发布事件并同步通知匹配监听器 |
| `getBean(String)` | 按名称获取 Bean |
| `getBean(String, Class<T>)` | 按名称和类型获取 Bean |
| `getBean(Class<T>)` | 按类型获取 Bean |

## 运行

在项目根目录执行：

```bash
./gradlew :mini-spring:run
```

预期输出：

```text
[test] BeanPostProcessor before: mysqlUserRepository
[test] BeanPostProcessor after: mysqlUserRepository
[test] BeanPostProcessor before: userRepository
[test] BeanPostProcessor after: userRepository
[test] BeanPostProcessor before: manualBeanConfig
[test] BeanPostProcessor after: manualBeanConfig
[test] BeanPostProcessor before: externalMessageClient
[test] BeanPostProcessor after: externalMessageClient
[test] BeanPostProcessor before: resourceHolder
[test] BeanPostProcessor after: resourceHolder
[test] BeanPostProcessor before: userService
[test] UserService @PostConstruct
[test] BeanPostProcessor after: userService
[test] BeanPostProcessor before: circularAService
[test] BeanPostProcessor after: circularAService
[test] BeanPostProcessor before: environmentDemoService
[test] BeanPostProcessor after: environmentDemoService
[test] BeanPostProcessor before: appInfoService
[test] AppInfoService @PostConstruct, appName=mini-spring, appVersion=1.0.0
[test] BeanPostProcessor after: appInfoService
[test] BeanPostProcessor before: defaultGreetingService
[test] BeanPostProcessor after: defaultGreetingService
[test] BeanPostProcessor before: qualifiedUserService
[test] BeanPostProcessor after: qualifiedUserService
[test] BeanPostProcessor before: circularBService
[test] BeanPostProcessor after: circularBService
[test] BeanPostProcessor before: userCreatedLogListener
[test] BeanPostProcessor after: userCreatedLogListener
[test] BeanPostProcessor before/after executed
[test] @PostConstruct executed
[test] constructor injection injected dependencies
[test] @Autowired injected dependencies
[test] @Value injected configuration values
[test] Environment + ConversionService passed
[test] @ComponentScan scanned test package
[test] @Component registered beans
[test] @Primary selected default dependency
[test] getBean(String), getBean(String, Class), getBean(Class) passed
[test] @Qualifier selected named dependency
[test] @Configuration + @Bean registered manual bean
[aop] before defaultGreetingService.greet(args=[mini-spring])
[aop] after defaultGreetingService.greet, result=Hello mini-spring, cost=...ms
[test] AOP JDK proxy and @Log passed
[test] UserRegistrationService register userId=2001
[event] user created, userId=2001, username=event-user
[test] ApplicationEvent publishEvent/ApplicationListener passed
[test] circular dependency field injection passed
[test] BeanPostProcessor before: requestIdGenerator
[test] RequestIdGenerator @PostConstruct, requestId=...
[test] BeanPostProcessor after: requestIdGenerator
[test] BeanPostProcessor before: requestIdGenerator
[test] RequestIdGenerator @PostConstruct, requestId=...
[test] BeanPostProcessor after: requestIdGenerator
[test] @Scope singleton/prototype passed
[test] Hello user-1001 from mini-spring 1.0.0
[test] ResourceHolder DisposableBean.destroy
[test] close() called DisposableBean.destroy
```

## 示例代码

配置类：

```java
@ComponentScan("com.example.minispring")
public class AppConfig {
}
```

Repository：

```java
@Component
public class UserRepository {
}
```

Service：

```java
@Component
public class UserService {
    private final UserRepository userRepository;

    @Value("${app.name}")
    private String appName;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void init() {
        System.out.println("UserService initialized");
    }
}
```

多个实现时指定依赖：

```java
@Component("userRepository")
@Primary
public class MemoryUserRepository implements UserRepository {
}

@Component("mysqlUserRepository")
public class MysqlUserRepository implements UserRepository {
}

@Component
public class QualifiedUserService {
    private final UserRepository userRepository;

    public QualifiedUserService(@Qualifier("mysqlUserRepository") UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

手动声明 Bean：

```java
public class ExternalMessageClient {
    private final UserRepository userRepository;

    public ExternalMessageClient(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}

@Configuration
public class ManualBeanConfig {
    @Bean
    public ExternalMessageClient externalMessageClient(UserRepository userRepository) {
        return new ExternalMessageClient(userRepository);
    }
}
```

配置读取和类型转换：

```properties
server.port=8080
feature.enabled=true
timeout.millis=3000
sample.rate=0.75
app.mode=DEV
```

```java
@Component
public class EnvironmentDemoService {
    @Value("${server.port}")
    private int serverPort;

    @Value("${feature.enabled}")
    private boolean featureEnabled;

    @Value("${app.mode}")
    private AppMode appMode;

    @Value("${missing.message:hello-default}")
    private String defaultMessage;

    @Autowired
    private Environment environment;
}
```

字段注入循环依赖：

```java
@Component
public class CircularAService {
    @Autowired
    private CircularBService circularBService;
}

@Component
public class CircularBService {
    @Autowired
    private CircularAService circularAService;
}
```

mini-spring 会在实例化 singleton 后先把“半成品 Bean”提前暴露出来，再执行字段注入，所以 A 和 B 可以互相注入。

启动：

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
UserService userService = context.getBean(UserService.class);
context.close();
```

关闭容器时释放资源：

```java
@Component
public class ResourceHolder implements DisposableBean {
    @Override
    public void destroy() {
        System.out.println("release resource");
    }
}
```

AOP：

```java
public interface GreetingService {
    String greet(String name);
}

@Component
public class DefaultGreetingService implements GreetingService {
    @Override
    @Log
    public String greet(String name) {
        return "Hello " + name;
    }
}

GreetingService greetingService = context.getBean(GreetingService.class);
greetingService.greet("mini-spring");
```

事件机制：

```java
public class UserCreatedEvent extends ApplicationEvent {
    private final long userId;

    public UserCreatedEvent(Object source, long userId) {
        super(source);
        this.userId = userId;
    }
}

@Component
public class UserCreatedLogListener implements ApplicationListener<UserCreatedEvent> {
    @Override
    public void onApplicationEvent(UserCreatedEvent event) {
        System.out.println("user created: " + event.getUserId());
    }
}

@Component
public class UserRegistrationService {
    @Autowired
    private ApplicationContext applicationContext;

    public void register(long userId) {
        applicationContext.publishEvent(new UserCreatedEvent(this, userId));
    }
}
```

## test 包覆盖的功能

当前测试代码位于：

```text
mini-spring/src/main/java/com/example/minispring/test
```

覆盖内容：

| 文件 | 覆盖功能 |
| --- | --- |
| `config/AppConfig.java` | `@ComponentScan` |
| `config/ManualBeanConfig.java` | `@Configuration`、`@Bean`、@Bean 方法参数注入 |
| `external/ExternalMessageClient.java` | 没有 `@Component` 的普通类，通过 `@Bean` 进入容器 |
| `repository/MemoryUserRepository.java` | `@Component("userRepository")` 自定义 Bean 名称、`@Primary` |
| `repository/MysqlUserRepository.java` | 第二个 `UserRepository` 实现，用于测试同类型多 Bean |
| `event/UserCreatedEvent.java` | 自定义 `ApplicationEvent` |
| `event/UserCreatedLogListener.java` | `ApplicationListener<UserCreatedEvent>` 泛型监听器 |
| `service/AppInfoService.java` | `@Component`、`@Value`、`@PostConstruct` |
| `service/AppMode.java` | enum 类型转换测试 |
| `service/CircularAService.java` | 字段注入循环依赖 A |
| `service/CircularBService.java` | 字段注入循环依赖 B |
| `service/EnvironmentDemoService.java` | `Environment`、`ConversionService`、多类型 `@Value` 注入 |
| `service/GreetingService.java` | AOP 用接口，演示 JDK 动态代理 |
| `service/DefaultGreetingService.java` | `@Log` 方法级增强 |
| `service/UserService.java` | `@Component`、构造器注入、`@Autowired`、`@PostConstruct` |
| `service/QualifiedUserService.java` | 构造器参数 `@Qualifier` |
| `service/UserRegistrationService.java` | 注入 `ApplicationContext` 并发布事件 |
| `service/RequestIdGenerator.java` | `@Scope("prototype")` |
| `service/ResourceHolder.java` | `DisposableBean`、`close()` 销毁回调 |
| `processor/LifecycleTraceBeanPostProcessor.java` | `BeanPostProcessor` |
| `aop/LogAnnotationBeanPostProcessor.java` | 基于 BeanPostProcessor 创建 JDK 动态代理 |
| `context/event/ApplicationEvent.java` | 事件基类 |
| `context/event/ApplicationListener.java` | 事件监听器接口 |
| `context/env/Environment.java` | 配置环境接口 |
| `context/env/StandardEnvironment.java` | 标准配置环境实现 |
| `context/env/ConversionService.java` | 类型转换接口 |
| `context/env/DefaultConversionService.java` | 默认类型转换实现 |
| `annotation/Configuration.java` | Java 配置类注解 |
| `annotation/Bean.java` | 配置方法 Bean 注解 |
| `resources/application.properties` | 测试配置项 |
| `helpers/MiniSpringFeatureTests.java` | 覆盖所有已实现功能的测试逻辑 |
| `helpers/TestAssertions.java` | 简单断言方法 |
| `Main.java` | 启动容器并调用 helpers |

## 当前简化点

- 构造器选择规则很简单：唯一构造器优先，否则使用无参构造器
- 循环依赖只支持 singleton 字段注入，不支持 prototype 循环依赖
- 构造器循环依赖仍然会报错，因为对象还没创建出来，无法提前暴露
- `@Autowired` 只支持字段注入，不支持方法注入
- `@Configuration` 配置类暂时不会像真实 Spring 一样被 CGLIB 代理
- `@Bean` 方法可以声明参数注入，但不要在方法里依赖尚未初始化完成的字段状态
- `close()` 只销毁 singleton Bean，不统一销毁 prototype Bean
- AOP 只支持 JDK 动态代理，所以目标 Bean 必须实现接口
- AOP 目前只增强“从容器获取到的代理对象”的方法调用，不处理目标类内部自调用
- 事件机制目前是同步调用监听器，不支持异步事件线程池
- 事件监听器目前通过 `ApplicationListener<E>` 泛型匹配事件类型，不支持注解式监听方法
- Environment 当前支持 JVM 系统属性、环境变量和 `application.properties`，不支持 profile
- ConversionService 当前内置常见类型和 enum 转换，暂不支持用户注册自定义 Converter
- 只扫描文件系统 class，不扫描 jar
