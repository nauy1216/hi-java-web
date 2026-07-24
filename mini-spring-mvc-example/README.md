# mini-spring-mvc-example

`mini-spring-mvc-example` 是一个用于学习 Web RESTful API 开发的示例项目。

它使用当前仓库中的：

- `mini-spring`：负责 IoC、Bean 创建、依赖注入。
- `mini-spring-mvc`：负责 DispatcherServlet、Controller 映射、参数绑定、响应处理。

为了让示例更接近真实开源项目，除了 Spring 本身不引入之外，本项目会使用常见开源库：

- Jackson：解析 JSON 请求体。
- SLF4J：日志门面。
- Logback：日志实现。

## 项目结构

```text
mini-spring-mvc-example
├── src/main/java/com/example/minispringmvcexample
│   ├── config        # WebAppConfig，类似标准 Spring 配置类
│   ├── controller    # RESTful Controller
│   ├── service       # 业务逻辑
│   ├── repository    # 数据访问，当前用内存 Map 模拟数据库
│   └── model         # API 响应对象和资源模型
└── src/main/webapp/WEB-INF/web.xml
```

这个结构和常见 Spring MVC / Spring Boot 项目保持接近，方便后续对照开源项目学习。

## 已使用的 MVC 能力

当前 mini-spring-mvc 还不是完整 Spring MVC，所以示例只使用已经支持的功能：

- `@Controller`
- `@ResponseBody`
- `@RequestMapping`
- `@GetMapping`
- `@PostMapping`
- `@PathVariable`
- `@RequestBody`
- `@ExceptionHandler`
- 构造器注入
- 返回 Java 对象并输出简化 JSON

## 接口列表

健康检查：

```http
GET /mini-spring-mvc-example/api/health
```

查询学生列表：

```http
GET /mini-spring-mvc-example/api/students
```

根据 ID 查询学生：

```http
GET /mini-spring-mvc-example/api/students/1
```

创建学生：

```http
POST /mini-spring-mvc-example/api/students
```

请求体暂时使用简单格式：

```json
{"name":"Jack","age":20,"className":"Class C"}
```

说明：

- 当前 `mini-spring-mvc` 的 `@RequestBody` 只负责读取原始 body 字符串。
- 示例项目使用 Jackson 把 body 字符串解析成 `StudentCreateRequest`。
- 后续如果 `mini-spring-mvc` 实现对象绑定，可以把 Jackson 整合进框架层。

## 构建

在仓库根目录执行：

```bash
./gradlew :mini-spring-mvc-example:build
```

构建成功后，WAR 文件位于：

```text
mini-spring-mvc-example/build/libs/mini-spring-mvc-example.war
```

## 在 IDEA / Tomcat 中运行

1. 使用 IDEA 打开仓库根目录 `hi-java-web`。
2. 等待 Gradle 刷新完成。
3. 配置本地 Tomcat 9。
4. 添加部署工件：`mini-spring-mvc-example:war`。
5. Application context 建议设置为：

```text
/mini-spring-mvc-example
```

6. 启动 Tomcat 后访问：

```text
http://localhost:8080/mini-spring-mvc-example/api/health
```

## 和标准 Spring MVC 的对应关系

| 标准 Spring MVC | 当前示例 |
|---|---|
| `DispatcherServlet` | `com.example.minispringmvc.servlet.DispatcherServlet` |
| `@Controller` | `com.example.minispringmvc.annotation.Controller` |
| `@ResponseBody` | `com.example.minispringmvc.annotation.ResponseBody` |
| `@GetMapping` | `com.example.minispringmvc.annotation.GetMapping` |
| `@PostMapping` | `com.example.minispringmvc.annotation.PostMapping` |
| `@PathVariable` | `com.example.minispringmvc.annotation.PathVariable` |
| `@RequestBody` | 当前框架只支持原始字符串，示例用 Jackson 手动解析 JSON |
| `@ExceptionHandler` | 当前只支持 Controller 内部局部异常处理 |

包名不同，但 API 名称和使用方式尽量贴近 Spring MVC，方便以后迁移认知。
