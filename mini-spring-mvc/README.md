# mini-spring-mvc

`mini-spring-mvc` 是一个用于学习 Spring MVC 核心原理的简化项目。

它会基于当前仓库中的 `mini-spring` 实现 MVC 层能力，例如：

- `DispatcherServlet`
- `@Controller`
- `@RequestMapping`
- 请求参数绑定
- 调用 Controller 方法
- 返回文本、JSON 或视图
- 异常处理

当前阶段只创建项目骨架，具体实现计划见 [todo.md](todo.md)。

## 项目定位

`mini-spring` 负责管理对象：

- 扫描 Bean
- 创建 Bean
- 依赖注入
- 生命周期
- AOP
- 事件机制
- 配置与环境变量

`mini-spring-mvc` 负责处理 Web 请求：

- 接收浏览器或客户端发来的 HTTP 请求
- 根据 URL 找到 Controller 方法
- 从请求中解析参数
- 调用 Controller 方法
- 把返回值写回 HTTP 响应

可以把二者的关系理解为：

```text
Tomcat -> mini-spring-mvc -> mini-spring -> Controller / Service / Repository
```

## 常用命令

在仓库根目录执行：

```bash
./gradlew :mini-spring-mvc:test
```

构建当前模块：

```bash
./gradlew :mini-spring-mvc:build
```
