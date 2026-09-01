# XXL-JOB 学习示例实施计划

> 按任务逐项执行；本计划不包含 Git 操作，临时测试在收尾阶段删除。

**Goal:** 在现有 Gradle 仓库中新增一个隔离的 `xxl-job-example` 学习子项目，完成 XXL-JOB Docker 部署与 Spring Boot 执行器整合示例。

**Architecture:** 根工程只负责注册子项目和提供仓库，所有 XXL-JOB 源码、Docker 资源、SQL、配置和中文文档都位于 `xxl-job-example`。Docker Compose 启动专用 MySQL 与 Admin，本机 Spring Boot 执行器通过 Admin 地址自动注册并处理四类任务。

**Tech Stack:** JDK 17、Gradle、Spring Boot 4.1.1、`xxl-job-core` 3.4.2、Docker Compose、MySQL 8.4。

---

### Task 1: 注册学习子项目并建立 Gradle 配置

**Files:**
- Modify: `settings.gradle`
- Modify: `build.gradle`
- Create: `xxl-job-example/build.gradle`

- [ ] **Step 1: 在 `settings.gradle` 注册 `xxl-job-example`**

在现有 include 列表末尾增加：

```groovy
include 'xxl-job-example'
```

- [ ] **Step 2: 为子项目声明 Spring Boot 与 XXL-JOB 依赖**

配置 Java 17、Spring Boot Gradle 插件 4.1.1、`spring-boot-starter-web`、`xxl-job-core:3.4.2`、中文日志依赖和测试依赖。保持仓库其他模块使用的 UTF-8 编译设置。

- [ ] **Step 3: 验证 Gradle 配置**

运行 `./gradlew :xxl-job-example:dependencies`，确认解析到 Spring Boot 4.1.1 和 `xxl-job-core` 3.4.2。

### Task 2: 创建隔离 Docker 部署

**Files:**
- Create: `xxl-job-example/docker/docker-compose.yml`
- Create: `xxl-job-example/docker/.env.example`
- Create: `xxl-job-example/docker/initdb/tables_xxl_job.sql`

- [ ] **Step 1: 编写模块专用环境变量文件**

提供 MySQL 密码、Admin 端口和日志目录变量，默认 Admin `8080`、MySQL 宿主端口 `3307`。

- [ ] **Step 2: 编写 Compose 服务**

定义 `xxl-job-example-mysql` 和 `xxl-job-example-admin`，使用独立网络 `xxl-job-example-network` 和卷 `xxl-job-example-mysql-data`。Admin 的 `PARAMS` 指向 `jdbc:mysql://mysql:3306/xxl_job`，并依赖 MySQL 健康检查。

- [ ] **Step 3: 放入 XXL-JOB 3.4.2 官方初始化 SQL**

复制官方 `tables_xxl_job.sql`，保持表结构和默认执行器数据，文件只用于本模块容器首次初始化。

- [ ] **Step 4: 检查 Docker 配置隔离性**

运行 `docker compose -f xxl-job-example/docker/docker-compose.yml config`，确认服务名、卷名、网络名和端口没有引用仓库其他 Docker 目录。

### Task 3: 实现 Spring Boot 执行器基础代码

**Files:**
- Create: `xxl-job-example/src/main/java/com/example/xxljobexample/XxlJobExampleApplication.java`
- Create: `xxl-job-example/src/main/java/com/example/xxljobexample/config/XxlJobExecutorConfig.java`
- Create: `xxl-job-example/src/main/resources/application.yml`

- [ ] **Step 1: 创建 Spring Boot 启动类**

使用 `@SpringBootApplication`，主方法调用 `SpringApplication.run`，类和方法注释使用中文。

- [ ] **Step 2: 创建 `XxlJobSpringExecutor` Bean**

使用 `@Value` 或 `@ConfigurationProperties` 注入 Admin 地址、执行器名称、Token、端口、日志目录等配置，逐项调用 `XxlJobSpringExecutor` 的 setter，并用中文说明自动注册和生命周期。

- [ ] **Step 3: 编写默认配置**

配置 `server.port=8081`、Admin 地址 `http://127.0.0.1:8080`、执行器 `xxl-job-example-executor`、执行器端口 `9999` 和日志目录，同时允许环境变量覆盖。

- [ ] **Step 4: 编写临时上下文验证**

临时创建测试验证 Spring 容器可启动且执行器 Bean 存在，运行 `./gradlew :xxl-job-example:test`，确认通过后保留结果供后续排错。

### Task 4: 实现四个中文注释任务处理器

**Files:**
- Create: `xxl-job-example/src/main/java/com/example/xxljobexample/job/BasicJobHandler.java`
- Create: `xxl-job-example/src/main/java/com/example/xxljobexample/job/ShardingJobHandler.java`
- Create: `xxl-job-example/src/main/java/com/example/xxljobexample/job/RetryJobHandler.java`
- Create: `xxl-job-example/src/main/java/com/example/xxljobexample/web/DemoController.java`

- [ ] **Step 1: 实现 `helloJobHandler`**

使用 `@XxlJob("helloJobHandler")` 输出当前时间和线程信息，并调用 `XxlJobHelper.handleSuccess`。

- [ ] **Step 2: 实现 `parameterJobHandler`**

通过 `XxlJobHelper.getJobParam()` 读取后台参数，空参数时使用中文提示，成功后回写处理结果。

- [ ] **Step 3: 实现 `shardingJobHandler`**

读取 `getShardIndex()` 与 `getShardTotal()`，输出 `当前分片/总分片`，说明只有配置分片广播并存在多个执行器实例时才会看到多个分片。

- [ ] **Step 4: 实现 `retryJobHandler`**

读取任务参数中的尝试次数；第一次执行返回失败，后续执行返回成功，便于在 Admin 中观察失败重试。代码注释说明这只是教学演示，生产任务必须保证幂等。

- [ ] **Step 5: 添加只读验证接口**

提供 `/demo/status` 返回应用和执行器基本信息，不直接调用任务处理方法，避免混淆“HTTP 调用”和“调度中心触发”。

### Task 5: 编写小白中文文档

**Files:**
- Create: `xxl-job-example/README.md`
- Create: `xxl-job-example/docs/01-docker部署.md`
- Create: `xxl-job-example/docs/02-springboot整合.md`
- Create: `xxl-job-example/docs/03-后台创建任务.md`
- Create: `xxl-job-example/docs/04-四个任务示例.md`
- Create: `xxl-job-example/docs/05-常见问题.md`

- [ ] **Step 1: 编写总入口 README**

按 Docker 启动、Admin 登录、应用启动、后台建任务、查看日志的顺序给出可复制命令和预期现象。

- [ ] **Step 2: 解释 Docker 文件**

说明 Compose 服务、初始化 SQL、健康检查、端口、网络、数据卷和 `down -v` 的数据删除影响。

- [ ] **Step 3: 解释 Spring Boot 整合**

说明依赖、配置键、`XxlJobSpringExecutor`、自动注册、回调地址和本机执行器端口。

- [ ] **Step 4: 说明 Admin 页面操作**

解释执行器新增、BEAN 任务新增、Cron、路由策略、失败重试次数、启动停止和手动触发。

- [ ] **Step 5: 逐个说明四个任务**

为每个 Handler 给出处理器名称、后台字段、参数示例、预期日志和观察重点。

- [ ] **Step 6: 编写常见问题排查**

覆盖端口占用、Docker 未启动、MySQL 未就绪、Admin 登录失败、执行器未注册、任务失败、分片为空和初始化 SQL 未重新执行。

### Task 6: 集成验证与清理

**Files:**
- Delete: `xxl-job-example/src/test/**`（仅删除本次任务创建的临时测试源码）

- [ ] **Step 1: 验证源码编译**

运行 `./gradlew :xxl-job-example:build`，确认 Java 编译和 Spring Boot 打包通过。

- [ ] **Step 2: 验证 Docker Compose**

运行模块内 Compose 启停命令，检查 `docker compose ps`、MySQL 健康状态、Admin 日志和 `http://127.0.0.1:8080/xxl-job-admin` 页面可访问。

- [ ] **Step 3: 验证执行器注册与任务**

启动 `./gradlew :xxl-job-example:bootRun`，在 Admin 创建并手动触发四个任务，检查注册列表、任务日志、参数、分片和重试记录。

- [ ] **Step 4: 删除临时测试源码**

删除本次创建的 `src/test` 文件，确认最终模块不保留单元测试用例。

- [ ] **Step 5: 做最终文件检查**

运行 `find xxl-job-example -maxdepth 5 -type f`，确认所有 XXL-JOB 资源均在模块目录，并人工检查文档没有未完成占位内容。
