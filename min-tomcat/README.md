# min-tomcat

一个只使用 JDK 标准库实现的简易 Tomcat，用 Gradle 构建。

## 结构

- `Bootstrap`: 启动入口，负责组装服务并注册示例 Servlet。
- `StandardServer`: 简化版 Server，管理一个或多个 Service。
- `StandardService`: 连接 Connector 和容器层 Engine。
- `HttpConnector`: 监听端口并接收 Socket。
- `HttpProcessor`: 解析请求、查找 Servlet、写回响应。
- `StandardEngine / StandardHost / StandardContext / StandardWrapper`: 简化版容器层。
- `HttpServlet`: 支持 `GET` 和 `POST` 的基础 Servlet。

## 在 IDEA 中运行

1. 打开 `/Users/liuchengyuan2025/Documents/java/hi-java-web`。
2. 选择 JDK 17。
3. 等 IDEA 导入 Gradle 工程。
4. 运行 Gradle 任务 `:min-tomcat:run`，或直接运行 `com.example.minitomcat.bootstrap.Bootstrap`。

## 命令行运行

如果本机已安装 Gradle：

```bash
gradle :min-tomcat:run
```

启动后默认监听 `8080` 端口，也可以通过参数指定：

```bash
gradle :min-tomcat:run --args="--port 9090"
```

## 试一下

```bash
curl 'http://localhost:8080/'
curl 'http://localhost:8080/echo?name=codex'
curl -X POST http://localhost:8080/echo -d "name=codex&lang=java"
```
