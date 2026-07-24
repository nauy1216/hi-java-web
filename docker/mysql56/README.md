# MySQL 5.6 Docker 新手使用指南

这个目录用于在 macOS 上通过 Docker 启动一个本地学习用的 MySQL 5.6。

你不需要每次手写很长的 `docker run ...` 命令，只需要使用这里已经写好的 `docker-compose.yml`。

## 1. 这个目录里有什么

```text
docker/mysql56/
├── Dockerfile
├── docker-compose.yml
├── my.cnf
├── initdb/
│   ├── 01-create-example.sql
│   └── README.md
└── README.md
```

各文件作用：

| 文件 | 作用 |
| --- | --- |
| `Dockerfile` | 定义自己的 MySQL 5.6 镜像，基于官方 `mysql:5.6` |
| `docker-compose.yml` | 定义容器名、端口、root 密码、数据卷等运行配置 |
| `my.cnf` | MySQL 配置文件，这里设置了默认字符集为 UTF-8 |
| `initdb/01-create-example.sql` | 第一次启动时自动执行的初始化 SQL |
| `README.md` | 当前说明文档 |

## 2. 前置条件

先确认 Docker 可以使用：

```bash
docker --version
docker compose version
docker ps
```

如果 `docker ps` 能正常输出类似下面的表格，说明 Docker 已经运行：

```text
CONTAINER ID   IMAGE     COMMAND   CREATED   STATUS    PORTS     NAMES
```

如果看到：

```text
Cannot connect to the Docker daemon
```

说明 Docker Desktop 还没有启动。先打开 Docker Desktop，等它启动完成后再试。

## 3. 第一次启动 MySQL 5.6

进入这个目录：

```bash
cd /Users/liuchengyuan2025/Documents/java/hi-java-web/docker/mysql56
```

启动：

```bash
docker compose up -d
```

这条命令会做几件事：

1. 根据 `Dockerfile` 构建本地镜像 `local/mysql56:1.0`
2. 如果本地没有 `mysql:5.6`，会先下载官方 MySQL 5.6 镜像
3. 创建名为 `mysql56` 的容器
4. 创建名为 `mysql56-data` 的数据卷
5. 把容器内 MySQL 的 `3306` 端口映射到本机 `3306`
6. 第一次初始化数据目录时，自动执行 `initdb/` 里的 SQL

`-d` 表示后台运行。执行成功后，终端会回到命令行，不会一直卡住。

## 4. 查看容器是否启动成功

```bash
docker compose ps
```

也可以用：

```bash
docker ps
```

如果成功，会看到类似：

```text
NAME      IMAGE                STATUS         PORTS
mysql56   local/mysql56:1.0    Up ...         0.0.0.0:3306->3306/tcp
```

## 5. 查看启动日志

如果你不确定 MySQL 是否初始化完成，可以看日志：

```bash
docker compose logs -f mysql56
```

看到类似下面内容，通常说明 MySQL 已经启动完成：

```text
mysqld: ready for connections.
```

退出日志查看：

```text
Ctrl + C
```

这只是退出日志查看，不会停止 MySQL 容器。

## 6. 连接 MySQL

如果你的 macOS 本机已经安装了 `mysql` 客户端，可以执行：

```bash
mysql -h 127.0.0.1 -P 3306 -u root -p
```

输入密码：

```text
123456
```

注意：终端输入密码时不会显示字符，这是正常的。输入完直接按回车。

连接成功后，会进入 MySQL 命令行，看到类似：

```text
mysql>
```

## 7. 如果本机没有 mysql 客户端

可以直接进入 Docker 容器里的 MySQL 客户端：

```bash
docker exec -it mysql56 mysql -uroot -p
```

然后输入密码：

```text
123456
```

这个方式不要求你的 macOS 单独安装 MySQL 客户端。

## 8. 初始化好的数据库和表

第一次启动时，会自动执行：

```text
initdb/01-create-example.sql
```

它会创建数据库：

```sql
example
```

里面有两张表：

```sql
student
teacher
```

进入 MySQL 后可以执行：

```sql
SHOW DATABASES;
```

切换到 `example` 数据库：

```sql
USE example;
```

查看表：

```sql
SHOW TABLES;
```

查看学生表结构：

```sql
DESC student;
```

查看老师表结构：

```sql
DESC teacher;
```

查询学生数据：

```sql
SELECT * FROM student;
```

查询老师数据：

```sql
SELECT * FROM teacher;
```

## 9. 停止和再次启动

停止容器：

```bash
docker compose stop
```

再次启动：

```bash
docker compose start
```

这种方式不会删除数据库数据。

## 10. 删除容器，但保留数据

```bash
docker compose down
```

这会删除容器和网络，但不会删除数据卷。

下次再执行：

```bash
docker compose up -d
```

数据库数据还在。

## 11. 删除容器和数据

如果你想完全重来，删除容器和数据库数据：

```bash
docker compose down -v
```

`-v` 表示同时删除 volume，也就是 MySQL 真正保存数据的地方。

注意：这个命令会删除 `example` 数据库、`student` 表、`teacher` 表以及你自己插入的数据。

重新初始化：

```bash
docker compose up -d
```

这时 `initdb/01-create-example.sql` 会重新执行。

## 12. 为什么 initdb 里的 SQL 没有生效

官方 MySQL 镜像只会在“第一次初始化空数据目录”时执行：

```text
/docker-entrypoint-initdb.d/
```

本项目的 `Dockerfile` 会把：

```text
initdb/
```

复制到容器里的：

```text
/docker-entrypoint-initdb.d/
```

所以这些 SQL 只会在第一次创建数据卷时执行。

如果你已经启动过容器，后来又修改了 `initdb/01-create-example.sql`，不会自动重新执行。

要重新执行初始化 SQL，需要：

```bash
docker compose down -v
docker compose up -d
```

## 13. 常用命令速查

| 操作 | 命令 |
| --- | --- |
| 启动 | `docker compose up -d` |
| 查看状态 | `docker compose ps` |
| 查看日志 | `docker compose logs -f mysql56` |
| 停止 | `docker compose stop` |
| 再次启动 | `docker compose start` |
| 删除容器，保留数据 | `docker compose down` |
| 删除容器和数据 | `docker compose down -v` |
| 进入容器 MySQL 客户端 | `docker exec -it mysql56 mysql -uroot -p` |

## 14. docker-compose.yml 配置解释

当前配置：

```yaml
services:
  mysql56:
    build:
      context: .
      dockerfile: Dockerfile
    image: local/mysql56:1.0
    container_name: mysql56
    environment:
      MYSQL_ROOT_PASSWORD: "123456"
    ports:
      - "3306:3306"
    volumes:
      - mysql56-data:/var/lib/mysql
    restart: unless-stopped

volumes:
  mysql56-data:
```

说明：

| 配置 | 含义 |
| --- | --- |
| `mysql56` | 服务名 |
| `build.context: .` | 使用当前目录作为构建上下文 |
| `dockerfile: Dockerfile` | 使用当前目录下的 Dockerfile |
| `image: local/mysql56:1.0` | 构建出的本地镜像名 |
| `container_name: mysql56` | 容器名 |
| `MYSQL_ROOT_PASSWORD` | root 用户密码 |
| `"3306:3306"` | 本机 3306 映射到容器 3306 |
| `mysql56-data:/var/lib/mysql` | 使用数据卷保存 MySQL 数据 |
| `restart: unless-stopped` | Docker 启动后自动恢复容器，除非手动 stop |

## 15. Dockerfile 配置解释

当前 Dockerfile：

```dockerfile
FROM mysql:5.6

COPY my.cnf /etc/mysql/conf.d/my.cnf

COPY initdb/ /docker-entrypoint-initdb.d/
```

说明：

| 配置 | 含义 |
| --- | --- |
| `FROM mysql:5.6` | 基于官方 MySQL 5.6 镜像 |
| `COPY my.cnf ...` | 复制 MySQL 配置文件 |
| `COPY initdb/ ...` | 复制初始化 SQL |

## 16. 常见问题

### Apple Silicon 报 no match for platform

如果你的 Mac 是 M1/M2/M3/M4，执行启动时可能看到：

```text
no match for platform in manifest
```

原因是 MySQL 5.6 很老，官方 `mysql:5.6` 镜像没有 `arm64` 版本。

本项目已经在 `Dockerfile` 和 `docker-compose.yml` 中指定：

```text
linux/amd64
```

这样 Docker Desktop 会用兼容模式运行 MySQL 5.6。

修改后重新执行：

```bash
docker compose build --no-cache
docker compose up -d
```

如果仍然失败，先确认 Docker Desktop 已经完全启动，并且网络可以访问 Docker Hub。

### 端口 3306 被占用

如果启动时报错类似：

```text
Bind for 0.0.0.0:3306 failed: port is already allocated
```

说明你的 Mac 上已经有程序占用了 3306，可能是本机 MySQL 或另一个 Docker 容器。

可以把 `docker-compose.yml` 里的端口改成：

```yaml
ports:
  - "3307:3306"
```

然后连接时使用：

```bash
mysql -h 127.0.0.1 -P 3307 -u root -p
```

### 忘记 root 密码

当前密码写在 `docker-compose.yml`：

```yaml
MYSQL_ROOT_PASSWORD: "123456"
```

如果你已经初始化过数据库，直接改这个值不会修改已有数据库的 root 密码。

学习项目里最简单的重置方式是删除数据卷后重建：

```bash
docker compose down -v
docker compose up -d
```

### 修改 SQL 后没有变化

原因是初始化 SQL 只在第一次创建数据卷时执行。

解决：

```bash
docker compose down -v
docker compose up -d
```

### 中文乱码

当前已经在 `my.cnf` 中配置：

```ini
[mysqld]
character-set-server=utf8
collation-server=utf8_general_ci

[client]
default-character-set=utf8
```

如果客户端仍然乱码，连接后可以执行：

```sql
SHOW VARIABLES LIKE 'character%';
```

确认字符集是否为 `utf8`。

## 17. 推荐学习顺序

1. 执行 `docker compose up -d`
2. 执行 `docker compose ps`
3. 执行 `docker compose logs -f mysql56`
4. 使用 `docker exec -it mysql56 mysql -uroot -p` 进入 MySQL
5. 执行 `SHOW DATABASES;`
6. 执行 `USE example;`
7. 执行 `SHOW TABLES;`
8. 执行 `SELECT * FROM student;`
9. 执行 `SELECT * FROM teacher;`
10. 自己尝试 `INSERT`、`UPDATE`、`DELETE`
