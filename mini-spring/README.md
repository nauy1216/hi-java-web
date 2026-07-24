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
| 单例 Bean | 容器启动时创建所有 Bean |
| `@Scope` | 支持 `singleton` 和 `prototype` |
| 构造器注入 | 单构造器参数按类型注入 |
| `@Autowired` | 字段依赖注入 |
| `@Qualifier` | 同类型多个 Bean 时，按 Bean 名称指定注入对象 |
| `@Primary` | 同类型多个 Bean 时，指定默认优先 Bean |
| `@Value` | 从 `application.properties` 注入配置 |
| `@PostConstruct` | 属性注入完成后执行初始化方法 |
| `BeanPostProcessor` | Bean 初始化前后扩展点 |
| `DisposableBean` | 容器关闭时释放 Bean 持有的资源 |
| `close()` | 关闭容器并销毁 singleton Bean |
| 简化版 AOP | 基于 JDK 动态代理增强实现了接口的 Bean |
| `@Log` | 标注类或方法后自动打印入参、返回值和耗时 |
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
[test] BeanPostProcessor before: resourceHolder
[test] BeanPostProcessor after: resourceHolder
[test] BeanPostProcessor before: userService
[test] UserService @PostConstruct
[test] BeanPostProcessor after: userService
[test] BeanPostProcessor before: appInfoService
[test] AppInfoService @PostConstruct, appName=mini-spring, appVersion=1.0.0
[test] BeanPostProcessor after: appInfoService
[test] BeanPostProcessor before: defaultGreetingService
[test] BeanPostProcessor after: defaultGreetingService
[test] BeanPostProcessor before: qualifiedUserService
[test] BeanPostProcessor after: qualifiedUserService
[test] BeanPostProcessor before/after executed
[test] @PostConstruct executed
[test] constructor injection injected dependencies
[test] @Autowired injected dependencies
[test] @Value injected configuration values
[test] @ComponentScan scanned test package
[test] @Component registered beans
[test] @Primary selected default dependency
[test] getBean(String), getBean(String, Class), getBean(Class) passed
[test] @Qualifier selected named dependency
[aop] before defaultGreetingService.greet(args=[mini-spring])
[aop] after defaultGreetingService.greet, result=Hello mini-spring, cost=...ms
[test] AOP JDK proxy and @Log passed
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

## test 包覆盖的功能

当前测试代码位于：

```text
mini-spring/src/main/java/com/example/minispring/test
```

覆盖内容：

| 文件 | 覆盖功能 |
| --- | --- |
| `config/AppConfig.java` | `@ComponentScan` |
| `repository/MemoryUserRepository.java` | `@Component("userRepository")` 自定义 Bean 名称、`@Primary` |
| `repository/MysqlUserRepository.java` | 第二个 `UserRepository` 实现，用于测试同类型多 Bean |
| `service/AppInfoService.java` | `@Component`、`@Value`、`@PostConstruct` |
| `service/GreetingService.java` | AOP 用接口，演示 JDK 动态代理 |
| `service/DefaultGreetingService.java` | `@Log` 方法级增强 |
| `service/UserService.java` | `@Component`、构造器注入、`@Autowired`、`@PostConstruct` |
| `service/QualifiedUserService.java` | 构造器参数 `@Qualifier` |
| `service/RequestIdGenerator.java` | `@Scope("prototype")` |
| `service/ResourceHolder.java` | `DisposableBean`、`close()` 销毁回调 |
| `processor/LifecycleTraceBeanPostProcessor.java` | `BeanPostProcessor` |
| `aop/LogAnnotationBeanPostProcessor.java` | 基于 BeanPostProcessor 创建 JDK 动态代理 |
| `helpers/MiniSpringFeatureTests.java` | 覆盖所有已实现功能的测试逻辑 |
| `helpers/TestAssertions.java` | 简单断言方法 |
| `Main.java` | 启动容器并调用 helpers |

## 当前简化点

- 构造器选择规则很简单：唯一构造器优先，否则使用无参构造器
- `@Autowired` 只支持字段注入，不支持方法注入
- `close()` 只销毁 singleton Bean，不统一销毁 prototype Bean
- AOP 只支持 JDK 动态代理，所以目标 Bean 必须实现接口
- AOP 目前只增强“从容器获取到的代理对象”的方法调用，不处理目标类内部自调用
- 只扫描文件系统 class，不扫描 jar
- 不支持循环依赖
- 不支持复杂类型转换
