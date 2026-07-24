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
| `@Autowired` | 字段依赖注入 |
| `@Value` | 从 `application.properties` 注入配置 |
| `@PostConstruct` | 属性注入完成后执行初始化方法 |
| `getBean(String)` | 按名称获取 Bean |
| `getBean(Class<T>)` | 按类型获取 Bean |

## 运行

在项目根目录执行：

```bash
./gradlew :mini-spring:run
```

预期输出：

```text
UserService initialized, appName=mini-spring
Hello user-1001 from mini-spring
```

## 示例代码

配置类：

```java
@ComponentScan("com.example.minispring.demo")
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
    @Autowired
    private UserRepository userRepository;

    @Value("${app.name}")
    private String appName;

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

## 当前简化点

- 只支持 singleton
- 只支持字段注入
- 只扫描文件系统 class，不扫描 jar
- 不支持循环依赖
- 不支持 AOP
- 不支持 BeanPostProcessor
- 不支持构造器注入
- 不支持复杂类型转换
