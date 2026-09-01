# Docker 部署调度中心

## 文件说明

- `docker-compose.yml`：定义 MySQL 和 XXL-JOB Admin 两个服务。
- `.env.example`：本示例的密码和端口模板。
- `initdb/tables_xxl_job.sql`：XXL-JOB 3.4.2 官方数据库表结构。

## 启动

```bash
cd xxl-job-example/docker
cp .env.example .env
docker compose up -d
docker compose ps
```

Compose 中 MySQL 的容器端口仍是 `3306`，但映射到本机 `3307`，所以不会影响仓库已有的 MySQL。Admin 通过 Compose 网络使用服务名 `mysql` 连接数据库，不要把连接地址写成 `127.0.0.1`。

如果你使用 Apple Silicon（arm64）Mac，Compose 会让 XXL-JOB Admin 使用 `linux/amd64` 兼容运行，因为官方 3.4.2 镜像目前提供 amd64 架构。首次启动可能比原生镜像稍慢。

`.env` 中的 `XXL_JOB_ACCESS_TOKEN` 会注入 Admin；它必须与 Spring Boot 配置中的 `XXL_JOB_ACCESS_TOKEN` 保持一致。

MySQL 第一次使用空数据卷启动时，会自动执行 `initdb/tables_xxl_job.sql`。后续重启不会重复执行，因为官方镜像只初始化空数据目录。

## 登录 Admin

浏览器打开 <http://127.0.0.1:8080/xxl-job-admin>，默认账号密码是 `admin/123456`。如果页面打不开，先执行：

```bash
docker compose logs -f xxl-job-admin
```

看到 Spring Boot 启动完成后再访问。

## 停止与清理

```bash
# 停止容器，数据保留
docker compose stop

# 删除容器和网络，数据卷保留
docker compose down

# 删除容器和数据卷，彻底重新初始化
docker compose down -v
```

`down -v` 会删除本示例的所有任务、执行器和日志记录，请确认没有需要保留的数据后再使用。
