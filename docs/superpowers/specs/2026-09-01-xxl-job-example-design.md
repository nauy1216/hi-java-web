# XXL-JOB 学习示例设计

## 目标

创建 `xxl-job-example` 学习子项目，演示 XXL-JOB 3.4.2 与 Spring Boot 4.1.1 的整合，以及使用 Docker 部署调度中心和独立 MySQL。项目使用 JDK 17，并遵循当前仓库的 Gradle 多模块结构。

用户可以在本机启动 Spring Boot 执行器，在 Docker 中启动 XXL-JOB Admin 和本示例专用 MySQL，然后通过 Admin 页面创建并触发四类任务：普通任务、参数任务、分片广播、失败重试。

## 范围与隔离

- 新增 `xxl-job-example` 目录，并在根 `settings.gradle` 注册该子项目。
- 根 `build.gradle` 仅补充该子项目所需的统一仓库或插件配置，不新增 XXL-JOB 业务代码。
- Docker Compose、初始化 SQL、Java 源码、配置文件和学习文档全部放在 `xxl-job-example` 内。
- Docker 使用独立容器名、网络名和数据卷名。
- MySQL 映射到宿主机 `3307`，Admin 映射到宿主机 `8080`，避免影响现有 Docker 示例。
- 不执行 Git 操作。
- 源码注释、README 和教程全部使用中文。
- 验证用测试源码仅在开发期间使用，任务完成后删除，不作为最终项目内容保留。

## 项目结构

```text
xxl-job-example/
├── build.gradle
├── README.md
├── docs/
│   ├── 01-docker部署.md
│   ├── 02-springboot整合.md
│   ├── 03-后台创建任务.md
│   ├── 04-四个任务示例.md
│   └── 05-常见问题.md
├── docker/
│   ├── docker-compose.yml
│   ├── .env.example
│   └── initdb/tables_xxl_job.sql
└── src/
    └── main/
        ├── java/com/example/xxljobexample/
        │   ├── XxlJobExampleApplication.java
        │   ├── config/XxlJobExecutorConfig.java
        │   ├── job/BasicJobHandler.java
        │   ├── job/ShardingJobHandler.java
        │   ├── job/RetryJobHandler.java
        │   └── web/DemoController.java
        └── resources/application.yml
```

## 运行链路

1. 在 `xxl-job-example/docker` 执行 `docker compose up -d`。
2. 专用 MySQL 首次启动时执行 XXL-JOB 官方表结构 SQL。
3. Admin 容器连接 Compose 网络内的 MySQL 并启动 Web 管理端。
4. 本机启动 Spring Boot 执行器。
5. 执行器通过 `http://127.0.0.1:8080` 注册到 Admin。
6. Admin 调度任务，通过执行器注册地址回调本机任务处理器。
7. 处理器执行 `@XxlJob` 方法，并通过 `XxlJobHelper` 写入成功、失败、参数和分片信息。

## 代码设计

- `XxlJobExampleApplication`：Spring Boot 启动入口。
- `XxlJobExecutorConfig`：创建并配置 `XxlJobSpringExecutor`，解释配置项与生命周期。
- `BasicJobHandler`：提供 `helloJobHandler` 和 `parameterJobHandler`。
- `ShardingJobHandler`：读取 `XxlJobHelper.getShardIndex()` 与 `getShardTotal()`，展示分片广播。
- `RetryJobHandler`：通过执行上下文控制演示失败与重试，并明确说明生产环境需要幂等设计。
- `DemoController`：提供执行器状态等只读验证接口，不绕过调度中心直接执行任务。
- `application.yml`：配置 Admin 地址、执行器名称、端口、日志目录和 Token，并支持环境变量覆盖。

## Docker 设计

Compose 仅包含：

- `xxl-job-example-mysql`：MySQL 8.4，数据库名 `xxl_job`，数据卷 `xxl-job-example-mysql-data`。
- `xxl-job-example-admin`：XXL-JOB Admin 3.4.2，使用 `PARAMS` 注入数据库连接配置。

两者加入 `xxl-job-example-network`。Admin 依赖 MySQL 健康检查后启动。数据库密码通过模块内 `.env.example` 提供示例，禁止在 Java 源码中硬编码生产密码。

## 学习任务

| 处理器 | 学习重点 | 建议后台配置 |
|---|---|---|
| `helloJobHandler` | 最基本的 BEAN 任务 | 每 10 秒执行 |
| `parameterJobHandler` | 读取任务参数 | 参数 `张三` |
| `shardingJobHandler` | 分片索引与分片总数 | 路由策略“分片广播” |
| `retryJobHandler` | 失败结果与自动重试 | 失败重试次数 2 |

## 错误处理

- 配置错误在应用启动阶段暴露。
- 任务失败使用 `XxlJobHelper.handleFail`，成功使用 `handleSuccess`。
- Docker 端口、容器状态、Admin 日志和执行器注册日志均提供排查步骤。
- 数据卷默认持久化，只有 `docker compose down -v` 才删除本示例数据。
- 修改初始化 SQL 后必须解释“只在空数据目录首次初始化时执行”的行为。

## 验证

- 使用 Gradle 编译并启动应用上下文，确认依赖、配置和执行器 Bean 正常。
- 启动 Docker Compose，确认 MySQL 健康、Admin 可访问。
- 启动执行器，确认注册成功。
- 在 Admin 页面手动触发四个任务，检查参数、分片、失败和重试日志。
- 验证完成后删除临时测试源码，不保留单元测试文件。

## 文档要求

`README.md` 面向小白，给出从环境准备到第一次成功调度的完整路径。`docs/` 按 Docker 部署、Spring Boot 整合、后台建任务、四个案例、常见问题分章，每章解释命令、配置、预期现象和排错方法。
