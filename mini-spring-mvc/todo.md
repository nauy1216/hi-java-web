# mini-spring-mvc TODO

本文档用于规划一个教学版 `mini-spring-mvc`。目标不是完整复制 Spring MVC，而是让新手能够看懂一次 HTTP 请求从 Tomcat 进入、被框架分发、调用业务代码、再返回响应的完整过程。

## 0. 项目基础

- [x] 新建 `mini-spring-mvc` 子项目。
- [x] 在根目录 `settings.gradle` 中注册 `mini-spring-mvc`。
- [x] 在 `mini-spring-mvc/build.gradle` 中依赖 `:mini-spring`。
- [x] 添加 `javax.servlet-api` 作为 `compileOnly` 依赖。
- [x] 使用 JUnit 5 作为测试框架。
- [x] 创建清晰的包结构：
  - `com.example.minispringmvc.annotation`：MVC 注解。
  - `com.example.minispringmvc.servlet`：核心 Servlet 入口。
  - `com.example.minispringmvc.handler`：请求映射与方法调用。
  - `com.example.minispringmvc.binding`：请求参数绑定。
  - `com.example.minispringmvc.view`：视图相关能力。
  - `com.example.minispringmvc.exception`：异常处理。

## 1. 最小 MVC 闭环

目标：先跑通最小链路。

```text
浏览器请求
  -> Tomcat
  -> DispatcherServlet
  -> HandlerMapping 找到 Controller 方法
  -> HandlerAdapter 调用方法
  -> 把返回值写入 HttpServletResponse
```

需要实现：

- [x] `DispatcherServlet`
  - 继承 `HttpServlet`。
  - 在 `init()` 中启动或获取 `mini-spring` 容器。
  - 在 `service()` / `doGet()` / `doPost()` 中统一分发请求。
  - 负责处理找不到接口、调用异常、响应写出等基础逻辑。

- [x] `@Controller`
  - 标记一个类是 MVC 控制器。
  - 本质上它也应该是一个 `mini-spring` Bean。
  - 后续可以考虑让 `@Controller` 具备类似 `@Component` 的效果。

- [x] `@RequestMapping`
  - 可以标在类上，表示统一路径前缀。
  - 可以标在方法上，表示具体接口路径。
  - 支持 GET、POST 两种请求方法即可。

- [x] `RequestMethod`
  - 定义 `GET`、`POST` 枚举值。
  - 让 `@RequestMapping(method = RequestMethod.GET)` 更清晰。

- [x] `HandlerMethod`
  - 保存 Controller Bean、目标方法、请求路径、HTTP 方法等信息。
  - 这是后续参数绑定和方法调用的核心元数据对象。

- [x] `HandlerMapping`
  - 启动时扫描所有 Controller Bean。
  - 解析类和方法上的 `@RequestMapping`。
  - 建立 `请求方法 + 请求路径 -> HandlerMethod` 的映射关系。

- [x] `HandlerAdapter`
  - 根据 `HandlerMethod` 调用真正的 Controller 方法。
  - 初期可以只支持无参数方法。
  - 后续再扩展参数绑定。

- [x] `@ResponseBody`
  - 标记方法返回值直接写入 HTTP 响应体。
  - 初期返回 `String` 即可。
  - 如果没有 `@ResponseBody`，后续可以按视图名处理。

## 2. 请求参数绑定

目标：让 Controller 方法可以声明参数，框架自动从请求中取值。

示例：

```java
@RequestMapping(value = "/students", method = RequestMethod.GET)
@ResponseBody
public String list(@RequestParam("name") String name) {
    return "student name = " + name;
}
```

需要实现：

- [x] `@RequestParam`
  - 指定请求参数名。
  - 支持 `required`。
  - 支持 `defaultValue`。

- [x] `MethodArgumentResolver`
  - 判断某个方法参数是否支持解析。
  - 从 `HttpServletRequest` 中读取值。
  - 转换成目标 Java 类型。

- [x] 集成 `mini-spring` 的 `ConversionService`
  - `String -> Integer`
  - `String -> Long`
  - `String -> Boolean`
  - `String -> Double`

- [x] 基础 Servlet 对象注入
  - Controller 方法参数支持 `HttpServletRequest`。
  - Controller 方法参数支持 `HttpServletResponse`。

## 3. Student / Teacher 示例接口

目标：为后续学习 `mini-spring-mvc` 提供真实业务例子。

建议接口：

- [x] `GET /students`
  - 查询学生列表。
  - 通过 Service 调用 Repository。
  - 示例测试中先使用内存 Repository 模拟 `student` 表；后续可替换成原生 JDBC 查询。

- [x] `GET /students?id=1`
  - 根据 ID 查询单个学生。

- [x] `GET /teachers`
  - 查询老师列表。
  - 通过 Service 调用 Repository。
  - 示例测试中先使用内存 Repository 模拟 `teacher` 表；后续可替换成原生 JDBC 查询。

- [x] `GET /teachers?id=1`
  - 根据 ID 查询单个老师。

注意：

- 框架本身不应该强依赖 MySQL。
- JDBC 示例可以放到后续单独的 example/test 模块中。
- `mini-spring-mvc` 作为框架库，只提供 Web 分发能力。

## 4. REST 风格注解

目标：让使用体验更接近 Spring MVC。

- [x] `@GetMapping`
  - 等价于 `@RequestMapping(method = RequestMethod.GET)`。

- [x] `@PostMapping`
  - 等价于 `@RequestMapping(method = RequestMethod.POST)`。

- [x] `@PathVariable`
  - 支持 `/students/{id}` 这类路径变量。
  - `GET /students/1` 可以绑定到 `@PathVariable("id") Integer id`。

- [x] `@RequestBody`
  - 简化版只支持读取原始 JSON 字符串。
  - JSON 响应序列化已经改为使用 Jackson。
  - 后续如需把请求体自动绑定成对象，可以继续把 Jackson 整合到参数绑定阶段。

## 5. 响应处理

目标：从只返回字符串，扩展到更接近真实 MVC。

- [x] `ReturnValueHandler`
  - 判断 Controller 方法返回值如何处理。
  - 不同返回类型交给不同处理器。

- [x] `StringReturnValueHandler`
  - 有 `@ResponseBody` 时作为普通文本写入响应体。
  - 没有 `@ResponseBody` 时可以理解为视图名。

- [x] `JsonReturnValueHandler`
  - 对对象、集合、Map 做简单 JSON 输出。
  - 初期可以自己实现非常小的 JSON 序列化工具。
  - 只覆盖学习项目常见类型，不追求完整 JSON 标准。

- [x] `ModelAndView`
  - 保存视图名与模型数据。
  - 为学习传统 Spring MVC 的视图渲染做准备。

## 6. 视图解析

目标：理解 Spring MVC 不仅能返回 JSON，也能返回页面。

- [ ] `ViewResolver`
  - 根据视图名找到真实页面路径。

- [ ] `InternalResourceViewResolver`
  - 支持 `prefix` 和 `suffix`。
  - 例如视图名 `student/list` 转成 `/WEB-INF/views/student/list.jsp`。

- [ ] `View`
  - 负责把模型数据放入 request。
  - 使用 `RequestDispatcher.forward()` 转发到 JSP 或 HTML。

## 7. 异常与状态码

目标：让错误行为清晰可控。

- [x] 找不到接口时返回 404。
- [x] 请求方法不匹配时返回 405。
- [x] Controller 执行异常时返回 500。
- [x] 参数缺失时返回 400。
- [x] 简化版 `@ExceptionHandler`。
- [x] 统一错误响应结构，例如：

```json
{
  "status": 404,
  "message": "No handler found for GET /unknown"
}
```

## 8. 和 mini-spring 的整合点

目标：让 MVC 层真正复用 IoC 容器，而不是自己创建对象。

- [x] `DispatcherServlet` 初始化时创建 `ApplicationContext`。
- [x] Controller 必须从 `ApplicationContext` 中获取。
- [x] Controller 中可以注入 Service。
- [x] Service 中可以注入 Repository。
- [x] 支持 `@Autowired`、构造器注入、`@Qualifier`、`@Primary`。
- [x] 支持 Bean 生命周期。
- [x] 支持 AOP 对 Controller / Service 生效。
- [x] 支持 Environment 读取配置，例如：
  - 端口不由 MVC 控制，由 Tomcat 控制。
  - 视图前缀、后缀属于视图解析阶段，暂未实现。
  - 数据库连接配置可以由业务层读取。

## 9. 测试规划

目标：按照开发库标准编写测试，避免只靠手动启动 Tomcat 验证。

- [x] `HandlerMappingTest`
  - 测试 Controller 扫描。
  - 测试路径映射。
  - 测试 GET/POST 区分。

- [x] `HandlerAdapterTest`
  - 测试无参数方法调用。
  - 测试 `@RequestParam` 参数绑定。
  - 测试类型转换。

- [x] `ReturnValueHandlerTest`
  - 测试字符串响应。
  - 测试 JSON 响应。
  - 测试视图名返回。

- [x] `DispatcherServletTest`
  - 测试 404。
  - 测试 405。
  - 测试 400。
  - 测试 500。

- [x] 示例 Controller 测试
  - 覆盖 `@Controller`。
  - 覆盖 `@RequestMapping`。
  - 覆盖 `@GetMapping`。
  - 覆盖 `@PostMapping`。
  - 覆盖 `@RequestParam`。
  - 覆盖 `@PathVariable`。

## 10. 建议实现顺序

建议严格按下面顺序写，避免一次性铺太大：

1. `@Controller`、`@RequestMapping`、`RequestMethod`。
2. `HandlerMethod`。
3. `HandlerMapping`。
4. `DispatcherServlet`。
5. 只支持无参数 Controller 方法。
6. 只支持返回 `String`。
7. 加 `@ResponseBody`。
8. 加 `@RequestParam`。
9. 加类型转换。
10. 加 `@GetMapping`、`@PostMapping`。
11. 加 404、405、500。
12. 加 Student / Teacher 示例。
13. 加 `@PathVariable`。
14. 加 JSON 返回。
15. 加视图解析。
16. 加异常处理扩展。

## 11. 和真实 Spring MVC 的差距

这个学习项目会刻意简化很多能力：

- 不实现完整 Servlet 规范。
- 不实现完整注解合成能力。
- 不实现复杂内容协商。
- 不实现完整 JSON 序列化与反序列化。
- 不实现文件上传。
- 不实现拦截器链的全部细节。
- 不实现复杂数据绑定，例如对象嵌套、集合绑定、校验框架。
- 不实现异步请求。
- 不实现 WebSocket。
- 不实现国际化。
- 不实现完整模板引擎。

这些简化是为了突出主线：一次 HTTP 请求如何被 MVC 框架接住、匹配、绑定参数、调用业务方法、生成响应。
