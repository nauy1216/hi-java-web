# mini-spring TODO

这个文档记录 `mini-spring` 后续可以逐步完善的功能。目标不是一次性复刻完整 Spring，而是按学习曲线一点点补齐核心机制。

## 第一阶段：IoC 核心增强

### 1. BeanPostProcessor

状态：已实现。

目标：

- [x] 新增 `BeanPostProcessor` 接口
- [x] 支持初始化前增强
- [x] 支持初始化后增强
- [x] 为后续 AOP 做准备

参考生命周期：

```text
实例化 Bean
-> @Value 注入
-> @Autowired 注入
-> BeanPostProcessor before
-> @PostConstruct
-> BeanPostProcessor after
-> 放入单例池
```

### 2. Bean Scope

状态：已实现。

目标：

- [x] 新增 `@Scope`
- [x] 支持 `singleton`
- [x] 支持 `prototype`

示例：

```java
@Component
@Scope("prototype")
public class UserTask {
}
```

### 3. 构造器注入

状态：已实现。

目标：

- [x] 支持单构造器自动注入
- [x] 支持构造器参数按类型查找 Bean
- [x] 保留字段注入作为学习对比

示例：

```java
@Component
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

### 4. @Qualifier 和 @Primary

状态：已实现。

目标：

- [x] 解决同一个接口有多个实现时无法按类型唯一匹配的问题
- [x] 支持字段注入时指定 Bean 名称
- [x] 支持构造器参数指定 Bean 名称
- [x] 支持默认优先 Bean

示例：

```java
@Autowired
@Qualifier("memoryUserRepository")
private UserRepository userRepository;
```

## 第二阶段：生命周期完善

### 5. InitializingBean

目标：

- 新增 `InitializingBean`
- 在属性注入后调用 `afterPropertiesSet`
- 对比 `@PostConstruct`

示例：

```java
public interface InitializingBean {
    void afterPropertiesSet() throws Exception;
}
```

### 6. DisposableBean 和 close()

状态：已实现。

目标：

- [x] 新增 `DisposableBean`
- [x] `ApplicationContext` 支持 `close()`
- [x] 容器关闭时销毁单例 Bean
- [x] `close()` 重复调用不会重复销毁 Bean

示例：

```java
public interface DisposableBean {
    void destroy() throws Exception;
}
```

## 第三阶段：AOP 简化版

### 7. JDK 动态代理

状态：已实现。

目标：

- [x] 只代理实现了接口的 Bean
- [x] 理解“从容器拿到的 Bean 可能是代理对象”
- [x] 可基于 `BeanPostProcessor` 实现

### 8. 简单 @Log 注解

状态：已实现。

目标：

- [x] 新增 `@Log`
- [x] 标注方法后自动打印方法入参、返回值、耗时

示例：

```java
@Log
public String hello(long userId) {
    return "hello";
}
```

### 9. 简化版 @Aspect / @Around

目标：

- 支持简单切面类
- 不实现完整 AspectJ 表达式
- 可以先按注解或包名前缀匹配

## 第四阶段：事件机制

### 10. ApplicationEvent

状态：已实现。

目标：

- [x] 新增事件基类
- [x] 支持自定义事件

### 11. ApplicationListener

状态：已实现。

目标：

- [x] 支持注册事件监听器
- [x] 支持 `publishEvent`
- [x] 支持按监听器泛型匹配事件类型
- [x] 支持把 `ApplicationContext` 注入业务 Bean 后发布事件

示例：

```java
context.publishEvent(new UserCreatedEvent(userId));
```

## 第五阶段：配置能力增强

### 12. @Configuration 和 @Bean

状态：已实现。

目标：

- [x] 支持配置类声明 Bean
- [x] 不只依赖 `@Component` 扫描
- [x] 支持 @Bean 方法参数从容器注入
- [x] 支持 @Bean 默认使用方法名作为 Bean 名称

示例：

```java
@Configuration
public class AppConfig {
    @Bean
    public UserService userService() {
        return new UserService();
    }
}
```

### 13. Environment

状态：已实现。

目标：

- [x] 抽象配置读取
- [x] 合并 properties、环境变量、系统属性
- [x] 替代原来的简单 `PropertyResolver`
- [x] 支持 `${key:defaultValue}` 默认值

### 14. 类型转换 ConversionService

状态：已实现。

目标：

- [x] 抽象字符串到目标类型的转换
- [x] 增强 `@Value`
- [x] 支持 `String`
- [x] 支持 `int / Integer`
- [x] 支持 `long / Long`
- [x] 支持 `boolean / Boolean`
- [x] 支持 `double / Double`
- [x] 支持 enum
- [ ] 支持用户注册自定义 Converter

## 第六阶段：高级扩展

### 15. 循环依赖

状态：已实现。

目标：

- [x] 理解 Spring 三级缓存思想
- [x] 支持简单 setter/field 注入循环依赖
- [x] 构造器循环依赖继续明确报错

参考概念：

```text
singletonObjects
earlySingletonObjects
singletonFactories
```

### 16. BeanFactoryPostProcessor

目标：

- 在 Bean 实例化前修改 BeanDefinition
- 理解 Spring 创建 Bean 前的扩展点

### 17. 简单事务 @Transactional

前置条件：

- 已实现 AOP
- 已有 JDBC 示例

目标：

- 方法执行前开启事务
- 成功提交
- 异常回滚

## 推荐实现顺序

```text
1. BeanPostProcessor
2. @Scope singleton/prototype
3. 构造器注入
4. @Qualifier / @Primary
5. close() + DisposableBean
6. AOP 简化版
7. 事件机制
8. @Configuration + @Bean
9. Environment / ConversionService
10. 循环依赖
```
