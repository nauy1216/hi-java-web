# XXL-JOB 学习示例

这个项目用最小可运行例子学习两件事：

1. 用 Docker 启动 XXL-JOB 调度中心和它自己的 MySQL。
2. 把 XXL-JOB 执行器整合到 Spring Boot 项目中。

## 版本

- JDK 17
- Spring Boot 4.1.1
- XXL-JOB 3.4.2
- MySQL 8.4
- Gradle 9.3（使用仓库根目录的 Gradle Wrapper）

## 先理解三个角色

| 角色 | 作用 |
|---|---|
| 调度中心 Admin | 保存任务配置，按 Cron 时间发起调用，记录执行日志 |
| 执行器 Executor | 运行你的 Spring Boot 应用，向 Admin 注册并接收任务 |
| 任务处理器 Handler | 被 `@XxlJob` 标记的 Java 方法，真正完成业务动作 |

## 环境准备

请先安装并启动：

- JDK 17，执行 `java -version` 检查。
- Docker Desktop，执行 `docker ps` 检查。

## 第一次运行

### 1. 启动调度中心

```bash
cd xxl-job-example/docker
cp .env.example .env
docker compose up -d
docker compose ps
```

等待 `mysql` 状态变为 `healthy`，然后打开：

<http://127.0.0.1:8080/xxl-job-admin>

默认账号：`admin`，默认密码：`123456`。

### 2. 启动 Spring Boot 执行器

在仓库根目录执行：

```bash
./gradlew :xxl-job-example:bootRun
```

看到执行器注册相关日志后，访问：

<http://127.0.0.1:8081/demo/status>

### 3. 在 Admin 创建第一个任务

进入“执行器”菜单，新增执行器：

- AppName：`xxl-job-example-executor`
- 名称：`XXL-JOB 学习执行器`
- 注册方式：自动注册

进入“任务管理”，新增 BEAN 任务：

- 执行器：`XXL-JOB 学习执行器`
- 任务描述：`普通任务`
- Cron：`0/10 * * * * ?`
- JobHandler：`helloJobHandler`
- 路由策略：首个
- 阻塞处理策略：单机串行
- 失败重试次数：`0`

保存后点击“启动”，再点击“执行一次”，到“执行日志”查看结果。

## 学习顺序

1. [Docker 部署](docs/01-docker部署.md)
2. [Spring Boot 整合](docs/02-springboot整合.md)
3. [后台创建任务](docs/03-后台创建任务.md)
4. [四个任务示例](docs/04-四个任务示例.md)
5. [常见问题](docs/05-常见问题.md)

## 常用命令

```bash
# 查看容器状态和日志
docker compose -f xxl-job-example/docker/docker-compose.yml ps
docker compose -f xxl-job-example/docker/docker-compose.yml logs -f xxl-job-admin

# 停止但保留数据
docker compose -f xxl-job-example/docker/docker-compose.yml stop

# 删除容器但保留数据卷
docker compose -f xxl-job-example/docker/docker-compose.yml down

# 删除本示例数据库，下一次启动会重新执行 SQL
docker compose -f xxl-job-example/docker/docker-compose.yml down -v
```
