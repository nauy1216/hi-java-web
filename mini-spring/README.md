# mini-spring

`mini-spring` 是一个用于新手学习 Spring 核心原理的极简 IoC 容器。

当前项目已经按“开发库”的方式整理：

- 框架源码位于 `src/main/java`
- 测试代码位于 `src/test/java`
- 测试配置位于 `src/test/resources`
- 构建插件使用 `java-library`
- 功能验证使用 JUnit 5

后续其他模块，例如 `mini-spring-mvc`，可以直接依赖 `mini-spring`。

```groovy
dependencies {
    implementation project(':mini-spring')
}
```

## 运行测试

在项目根目录执行：

```bash
./gradlew :mini-spring:test
```

当前覆盖测试入口：

```text
mini-spring/src/test/java/com/example/minispring/test/MiniSpringFeatureTests.java
```

## 源码结构

```text
mini-spring
├── src/main/java/com/example/minispring
│   ├── annotation
│   ├── aop
│   ├── beans
│   ├── context
│   └── util
├── src/test/java/com/example/minispring/test
└── src/test/resources/application.properties
```

`src/main/java` 只保留框架代码，不再包含演示 main 方法或测试 Bean。

## 核心入口

### ApplicationContext

`ApplicationContext` 是使用 mini-spring 的主要入口。

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

UserService userService = context.getBean(UserService.class);
UserService namedUserService = context.getBean("userService", UserService.class);

context.publishEvent(new UserCreatedEvent(this, 1001L, "tom"));
context.close();
```

核心方法：

| 方法 | 说明 |
| --- | --- |
| `getBean(String)` | 按 Bean 名称获取对象 |
| `getBean(String, Class<T>)` | 按 Bean 名称和类型获取对象 |
| `getBean(Class<T>)` | 按类型获取对象 |
| `publishEvent(ApplicationEvent)` | 发布应用事件 |
| `close()` | 关闭容器，销毁 singleton Bean |

### AnnotationConfigApplicationContext

`AnnotationConfigApplicationContext` 是当前唯一的容器实现。

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
```

它会完成：

```text
读取 @ComponentScan
-> 扫描 @Component / @Configuration
-> 注册 BeanDefinition
-> 注册 @Bean 方法
-> 创建 BeanPostProcessor
-> 创建 singleton Bean
-> 注入 @Value / @Autowired
-> 执行 BeanPostProcessor before
-> 执行 @PostConstruct
-> 执行 BeanPostProcessor after
-> 对需要 AOP 的 Bean 返回代理对象
```

## 组件扫描

### @ComponentScan

`@ComponentScan` 用在配置类上，指定扫描包。

```java
@ComponentScan("com.example.app")
public class AppConfig {
}
```

### @Component

`@Component` 用来把类注册成 Bean。

```java
@Component
public class UserService {
}
```

默认 Bean 名称是类名首字母小写：

```text
UserService -> userService
```

也可以显式指定名称：

```java
@Component("userRepository")
public class MemoryUserRepository implements UserRepository {
}
```

## 依赖注入

### 构造器注入

如果 Bean 只有一个构造器，mini-spring 会自动按参数类型注入。

```java
@Component
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

当前构造器选择规则：

- 只有一个构造器时使用它
- 多个构造器时优先使用无参构造器
- 多个有参构造器且没有无参构造器时抛异常

### @Autowired

`@Autowired` 当前支持字段注入。

```java
@Component
public class UserService {
    @Autowired
    private AppInfoService appInfoService;
}
```

### @Qualifier

当同一个接口有多个实现时，可以用 `@Qualifier` 指定 Bean 名称。

```java
@Component
public class QualifiedUserService {
    private final UserRepository userRepository;

    public QualifiedUserService(@Qualifier("mysqlUserRepository") UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

字段注入也支持：

```java
@Autowired
@Qualifier("mysqlUserRepository")
private UserRepository userRepository;
```

### @Primary

如果按类型查找时匹配到多个 Bean，容器会优先选择唯一的 `@Primary` Bean。

```java
@Component("userRepository")
@Primary
public class MemoryUserRepository implements UserRepository {
}

@Component("mysqlUserRepository")
public class MysqlUserRepository implements UserRepository {
}
```

此时：

```java
UserRepository repository = context.getBean(UserRepository.class);
```

会返回 `MemoryUserRepository`。

## Bean Scope

### singleton

默认 scope 是 `singleton`。

```java
@Component
public class UserService {
}
```

同一个 Bean 多次获取返回同一个对象。

### prototype

使用 `@Scope("prototype")` 后，每次 `getBean` 都会创建新对象。

```java
@Component
@Scope("prototype")
public class RequestIdGenerator {
}
```

```java
RequestIdGenerator first = context.getBean(RequestIdGenerator.class);
RequestIdGenerator second = context.getBean(RequestIdGenerator.class);
```

`first` 和 `second` 是两个不同实例。

## 配置读取

### @Value

`@Value` 支持 `${key}` 和 `${key:defaultValue}`。

```properties
app.name=mini-spring
server.port=8080
feature.enabled=true
app.mode=DEV
```

```java
@Component
public class EnvironmentDemoService {
    @Value("${app.name}")
    private String appName;

    @Value("${server.port}")
    private int serverPort;

    @Value("${feature.enabled}")
    private boolean featureEnabled;

    @Value("${app.mode}")
    private AppMode appMode;

    @Value("${missing.message:hello-default}")
    private String defaultMessage;
}
```

### Environment

`Environment` 是统一配置读取入口。

```java
@Autowired
private Environment environment;
```

也可以直接从容器获取：

```java
Environment environment = context.getBean(Environment.class);
Integer port = environment.getProperty("server.port", Integer.class);
```

当前配置来源优先级：

```text
JVM 系统属性
-> 操作系统环境变量
-> application.properties
```

环境变量会把配置 key 转成大写下划线形式：

```text
server.port -> SERVER_PORT
```

### ConversionService

`ConversionService` 负责把字符串配置转成目标类型。

```java
ConversionService conversionService = context.getBean(ConversionService.class);
Boolean enabled = conversionService.convert("true", Boolean.class);
```

当前支持：

| 类型 | 示例 |
| --- | --- |
| `String` | `"mini-spring"` |
| `int / Integer` | `"8080"` |
| `long / Long` | `"3000"` |
| `boolean / Boolean` | `"true"` |
| `double / Double` | `"0.75"` |
| `enum` | `"DEV"` |

## Java 配置

### @Configuration

`@Configuration` 标记 Java 配置类。

```java
@Configuration
public class ManualBeanConfig {
}
```

配置类本身也会注册为 Bean。

### @Bean

`@Bean` 标记配置方法，方法返回值会交给容器管理。

```java
public class ExternalMessageClient {
    private final UserRepository userRepository;

    public ExternalMessageClient(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

```java
@Configuration
public class ManualBeanConfig {
    @Bean
    public ExternalMessageClient externalMessageClient(UserRepository userRepository) {
        return new ExternalMessageClient(userRepository);
    }
}
```

`@Bean` 方法支持：

- 默认使用方法名作为 Bean 名称
- 使用 `@Bean("customName")` 自定义名称
- 方法参数按类型注入
- 方法参数配合 `@Qualifier` 指定 Bean 名称
- 方法上使用 `@Scope`
- 方法上使用 `@Primary`

## 生命周期

### @PostConstruct

`@PostConstruct` 标记初始化方法。

```java
@Component
public class AppInfoService {
    @PostConstruct
    public void init() {
        System.out.println("initialized");
    }
}
```

要求：

- 方法不能有参数
- 在 `@Value` 和 `@Autowired` 注入后执行
- 在 `BeanPostProcessor before` 之后执行
- 在 `BeanPostProcessor after` 之前执行

### BeanPostProcessor

`BeanPostProcessor` 是 Bean 初始化前后的扩展点。

```java
public interface BeanPostProcessor {
    default Object postProcessBeforeInitialization(Object bean, String beanName) {
        return bean;
    }

    default Object postProcessAfterInitialization(Object bean, String beanName) {
        return bean;
    }
}
```

实现类加上 `@Component` 后会被容器优先创建。

```java
@Component
public class LifecycleTraceBeanPostProcessor implements BeanPostProcessor {
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        System.out.println("before: " + beanName);
        return bean;
    }
}
```

### DisposableBean 和 close()

Bean 实现 `DisposableBean` 后，容器关闭时会调用 `destroy()`。

```java
@Component
public class ResourceHolder implements DisposableBean {
    @Override
    public void destroy() {
        System.out.println("release resource");
    }
}
```

关闭容器：

```java
context.close();
```

当前只销毁 singleton Bean，不统一销毁 prototype Bean。

## AOP 简化版

### @Log

`@Log` 可以标记在类或方法上。

```java
public interface GreetingService {
    String greet(String name);
}
```

```java
@Component
public class DefaultGreetingService implements GreetingService {
    @Override
    @Log
    public String greet(String name) {
        return "Hello " + name;
    }
}
```

调用时会输出：

```text
[aop] before defaultGreetingService.greet(args=[mini-spring])
[aop] after defaultGreetingService.greet, result=Hello mini-spring, cost=1ms
```

实现方式：

- 基于 `BeanPostProcessor`
- 初始化后返回 JDK 动态代理对象
- 只代理实现了接口的 Bean
- 不处理目标类内部自调用

## 事件机制

### ApplicationEvent

事件表示“系统里发生了一件事”。

```java
public class UserCreatedEvent extends ApplicationEvent {
    private final long userId;

    public UserCreatedEvent(Object source, long userId) {
        super(source);
        this.userId = userId;
    }
}
```

### ApplicationListener

监听器处理自己关心的事件。

```java
@Component
public class UserCreatedLogListener implements ApplicationListener<UserCreatedEvent> {
    @Override
    public void onApplicationEvent(UserCreatedEvent event) {
        System.out.println("user created: " + event.getUserId());
    }
}
```

### publishEvent()

业务代码可以注入 `ApplicationContext` 并发布事件。

```java
@Component
public class UserRegistrationService {
    @Autowired
    private ApplicationContext applicationContext;

    public void register(long userId) {
        applicationContext.publishEvent(new UserCreatedEvent(this, userId));
    }
}
```

当前事件机制是同步调用：

```text
publishEvent()
-> 查找匹配 ApplicationListener<E> 的 Bean
-> 当前线程依次调用 onApplicationEvent()
```

## 循环依赖

mini-spring 支持 `singleton + 字段注入` 循环依赖。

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

核心思想：

```text
实例化 A
-> 提前暴露 A 的半成品对象
-> 实例化 B
-> 给 B 注入提前暴露的 A
-> 给 A 注入 B
-> 初始化 A 和 B
```

容器里对应三个缓存概念：

| 缓存 | 说明 |
| --- | --- |
| `singletonObjects` | 初始化完成的 singleton Bean |
| `earlySingletonObjects` | 提前暴露的半成品 singleton Bean |
| `singletonFactories` | 可以提前暴露 Bean 的工厂 |

不支持：

- 构造器循环依赖
- prototype 循环依赖

## 测试覆盖

测试代码位于：

```text
mini-spring/src/test/java/com/example/minispring/test
```

测试资源位于：

```text
mini-spring/src/test/resources/application.properties
```

当前 JUnit 5 覆盖：

| 测试内容 | 覆盖功能 |
| --- | --- |
| `MiniSpringFeatureTests` | 覆盖当前所有已实现功能 |
| `AppConfig` | `@ComponentScan` |
| `ManualBeanConfig` | `@Configuration`、`@Bean` |
| `MemoryUserRepository` | `@Component("name")`、`@Primary` |
| `MysqlUserRepository` | 多实现配合 `@Qualifier` |
| `UserService` | 构造器注入、字段注入、业务调用 |
| `AppInfoService` | `@Value`、`@PostConstruct` |
| `EnvironmentDemoService` | `Environment`、`ConversionService` |
| `RequestIdGenerator` | `prototype` |
| `ResourceHolder` | `DisposableBean`、`close()` |
| `DefaultGreetingService` | `@Log` AOP |
| `UserCreatedLogListener` | 事件监听 |
| `CircularAService / CircularBService` | 字段注入循环依赖 |

## 当前限制

- 构造器选择规则仍然很简单
- `@Autowired` 只支持字段注入，不支持方法注入
- `@Configuration` 配置类暂时不会像真实 Spring 一样被 CGLIB 代理
- `@Bean` 方法可以声明参数注入，但不要在方法里依赖尚未初始化完成的字段状态
- `close()` 只销毁 singleton Bean
- AOP 只支持 JDK 动态代理
- AOP 不处理目标类内部自调用
- 事件机制是同步调用，不支持异步线程池
- 事件监听器只支持 `ApplicationListener<E>`，不支持注解式监听方法
- Environment 不支持 profile
- ConversionService 暂不支持用户注册自定义 Converter
- 只扫描文件系统 class，不扫描 jar
- 不支持构造器循环依赖和 prototype 循环依赖
