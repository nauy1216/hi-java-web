# min-tomcat

一个用于学习 Web 容器原理的简易 Tomcat，用 Gradle 构建。

核心容器代码只使用 JDK 标准库。数据库访问代码使用原生 JDBC API，也就是 `java.sql.Connection`、`PreparedStatement`、`ResultSet`。

注意：JDK 只提供 JDBC 接口，不内置 MySQL 驱动实现，所以运行查询接口时需要 MySQL Connector/J。当前项目在 Gradle 中配置了运行时依赖：

```gradle
runtimeOnly 'mysql:mysql-connector-java:5.1.49'
```

## 结构

- `Bootstrap`: 启动入口，负责组装服务并注册示例 Servlet。
- `StandardServer`: 简化版 Server，管理一个或多个 Service。
- `StandardService`: 连接 Connector 和容器层 Engine。
- `HttpConnector`: 监听端口并接收 Socket。
- `HttpProcessor`: 解析请求、查找 Servlet、写回响应。
- `StandardEngine / StandardHost / StandardContext / StandardWrapper`: 简化版容器层。
- `HttpServlet`: 支持 `GET` 和 `POST` 的基础 Servlet。
- `Filter / FilterChain / ApplicationFilterChain`: 简化版过滤器链。
- `ContextListener / RequestListener`: 简化版监听器机制。
- `Database / DatabaseConfig`: 原生 JDBC 数据库连接工具。
- `StudentServlet`: 学生表单表查询接口。
- `TeacherServlet`: 老师表单表查询接口。
- `RedisClient / RedisConfig`: 基于 JDK Socket 和 Redis RESP 协议的原生 Redis 客户端。
- `RedisGetServlet / RedisSetServlet`: Redis 字符串读写接口。
- `LoggingFilter / HeaderFilter`: 示例 Filter，用于打印请求日志和添加响应 Header。
- `AppLifecycleListener / RequestLogListener`: 示例 Listener，用于观察应用生命周期和请求生命周期。

## 数据库配置

默认连接 Docker 中的 MySQL 5.6：

| 配置 | 默认值 |
| --- | --- |
| JDBC URL | `jdbc:mysql://127.0.0.1:3306/example?useUnicode=true&characterEncoding=utf8&useSSL=false` |
| 用户名 | `root` |
| 密码 | `123456` |

可以通过环境变量覆盖：

```bash
export MIN_TOMCAT_DB_URL='jdbc:mysql://127.0.0.1:3306/example?useUnicode=true&characterEncoding=utf8&useSSL=false'
export MIN_TOMCAT_DB_USER='root'
export MIN_TOMCAT_DB_PASSWORD='123456'
```

启动 `min-tomcat` 前，先确认 MySQL 已经启动：

```bash
cd /Users/liuchengyuan2025/Documents/java/hi-java-web/docker/mysql56
docker compose up -d
docker compose ps
```

## Redis 配置

默认连接 Docker 中的 Redis 7.2：

| 配置 | 默认值 |
| --- | --- |
| Host | `127.0.0.1` |
| Port | `6379` |
| Password | 空 |
| Timeout | `3000` 毫秒 |

可以通过环境变量覆盖：

```bash
export MIN_TOMCAT_REDIS_HOST='127.0.0.1'
export MIN_TOMCAT_REDIS_PORT='6379'
export MIN_TOMCAT_REDIS_PASSWORD=''
export MIN_TOMCAT_REDIS_TIMEOUT_MILLIS='3000'
```

启动 `min-tomcat` 前，先确认 Redis 已经启动：

```bash
cd /Users/liuchengyuan2025/Documents/java/hi-java-web/docker/redis72
docker compose up -d
docker compose ps
```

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

所有请求都会经过两个示例 Filter：

| Filter | 作用 |
| --- | --- |
| `LoggingFilter` | 在控制台打印请求进入和离开时的日志，以及耗时 |
| `HeaderFilter` | 给响应添加 `X-Mini-Tomcat: filter-enabled` |

可以用下面命令观察响应 Header：

```bash
curl -i 'http://localhost:8080/echo?name=codex'
```

启动和请求过程中也会触发示例 Listener：

| Listener | 触发时机 |
| --- | --- |
| `AppLifecycleListener` | Web 应用启动、停止 |
| `RequestLogListener` | 每个请求开始、结束 |

控制台会看到类似：

```text
[Listener] context initialized: ROOT
[Listener] request initialized: GET /echo
[Filter] before GET /echo
[Filter] after GET /echo, cost=...
[Listener] request destroyed: GET /echo
```

## JDBC 查询接口

### 查询学生列表

```bash
curl 'http://localhost:8080/students'
```

支持参数：

| 参数 | 含义 | 示例 |
| --- | --- | --- |
| `id` | 按学生 ID 精确查询 | `/students?id=1` |
| `student_no` | 按学号精确查询 | `/students?student_no=S20260001` |
| `name` | 按姓名模糊查询 | `/students?name=张` |
| `limit` | 限制返回条数，最大 500 | `/students?limit=10` |

示例：

```bash
curl 'http://localhost:8080/students?id=1'
curl 'http://localhost:8080/students?student_no=S20260001'
curl 'http://localhost:8080/students?name=张&limit=10'
```

返回 JSON 示例：

```json
[
  {
    "id": 1,
    "studentNo": "S20260001",
    "name": "张三",
    "gender": "male",
    "age": 18,
    "className": "一班",
    "phone": "13800000001",
    "email": "zhangsan@example.com",
    "createdAt": "2026-07-24 12:00:00.0",
    "updatedAt": "2026-07-24 12:00:00.0"
  }
]
```

### 查询老师列表

```bash
curl 'http://localhost:8080/teachers'
```

支持参数：

| 参数 | 含义 | 示例 |
| --- | --- | --- |
| `id` | 按老师 ID 精确查询 | `/teachers?id=1` |
| `teacher_no` | 按工号精确查询 | `/teachers?teacher_no=T20260001` |
| `name` | 按姓名模糊查询 | `/teachers?name=王` |
| `subject` | 按学科精确查询 | `/teachers?subject=Java` |
| `limit` | 限制返回条数，最大 500 | `/teachers?limit=10` |

示例：

```bash
curl 'http://localhost:8080/teachers?id=1'
curl 'http://localhost:8080/teachers?teacher_no=T20260001'
curl 'http://localhost:8080/teachers?subject=Java'
```

## Redis 读写接口

这两个接口使用的是原生 Socket 方式连接 Redis，没有引入 Jedis 或 Lettuce。

### 设置 Redis 字符串值

```bash
curl 'http://localhost:8080/redis/set?key=name&value=codex'
```

返回 JSON 示例：

```json
{
  "key": "name",
  "value": "codex",
  "result": "OK"
}
```

### 获取 Redis 字符串值

```bash
curl 'http://localhost:8080/redis/get?key=name'
```

返回 JSON 示例：

```json
{
  "key": "name",
  "exists": true,
  "value": "codex"
}
```

如果 key 不存在：

```json
{
  "key": "missing",
  "exists": false,
  "value": null
}
```
