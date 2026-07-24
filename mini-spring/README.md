# mini-spring

一个用于新手学习 Spring IoC 原理的极简项目。

## 已实现功能

| 功能 | 说明 |
| --- | --- |
| `ApplicationContext` | 容器入口 |
| `AnnotationConfigApplicationContext` | 基于注解配置启动容器 |
| `BeanDefinition` | 保存 Bean 名称和 Class |
| `@ComponentScan` | 指定扫描包 |
| `@Component` | 标记 Bean 类 |
| 单例 Bean | 容器启动时创建所有 Bean |
| `@Scope` | 支持 `singleton` 和 `prototype` |
| 构造器注入 | 单构造器参数按类型注入 |
| `@Autowired` | 字段依赖注入 |
| `@Value` | 从 `application.properties` 注入配置 |
| `@PostConstruct` | 属性注入完成后执行初始化方法 |
| `BeanPostProcessor` | Bean 初始化前后扩展点 |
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
[test] BeanPostProcessor before: userRepository
[test] BeanPostProcessor after: userRepository
[test] BeanPostProcessor before: userService
[test] UserService @PostConstruct
[test] BeanPostProcessor after: userService
[test] BeanPostProcessor before: appInfoService
[test] AppInfoService @PostConstruct, appName=mini-spring, appVersion=1.0.0
[test] BeanPostProcessor after: appInfoService
[test] BeanPostProcessor before/after executed
[test] @PostConstruct executed
[test] constructor injection injected dependencies
[test] @Autowired injected dependencies
[test] @Value injected configuration values
[test] @ComponentScan scanned test package
[test] @Component registered beans
[test] getBean(String), getBean(String, Class), getBean(Class) passed
[test] BeanPostProcessor before: requestIdGenerator
[test] RequestIdGenerator @PostConstruct, requestId=...
[test] BeanPostProcessor after: requestIdGenerator
[test] BeanPostProcessor before: requestIdGenerator
[test] RequestIdGenerator @PostConstruct, requestId=...
[test] BeanPostProcessor after: requestIdGenerator
[test] @Scope singleton/prototype passed
[test] Hello user-1001 from mini-spring 1.0.0
```

## 示例代码

配置类：

```java
@ComponentScan("com.example.minispring.test")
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

启动：

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
UserService userService = context.getBean(UserService.class);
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
| `repository/MemoryUserRepository.java` | `@Component("userRepository")` 自定义 Bean 名称 |
| `service/AppInfoService.java` | `@Component`、`@Value`、`@PostConstruct` |
| `service/UserService.java` | `@Component`、构造器注入、`@Autowired`、`@PostConstruct` |
| `service/RequestIdGenerator.java` | `@Scope("prototype")` |
| `processor/LifecycleTraceBeanPostProcessor.java` | `BeanPostProcessor` |
| `helpers/MiniSpringFeatureTests.java` | 覆盖所有已实现功能的测试逻辑 |
| `helpers/TestAssertions.java` | 简单断言方法 |
| `Main.java` | 启动容器并调用 helpers |

## 当前简化点

- 只支持字段注入
- 只扫描文件系统 class，不扫描 jar
- 不支持循环依赖
- 不支持 AOP
- 不支持构造器注入
- 不支持复杂类型转换
