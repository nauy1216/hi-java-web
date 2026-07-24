# Redis 7.2 Docker 新手使用指南

这个目录用于在 macOS 上通过 Docker 启动一个本地学习用的 Redis 7.2。

## 1. 这个目录里有什么

```text
docker/redis72/
├── Dockerfile
├── docker-compose.yml
├── redis.conf
└── README.md
```

各文件作用：

| 文件 | 作用 |
| --- | --- |
| `Dockerfile` | 基于官方 `redis:7.2` 构建本地学习镜像 |
| `docker-compose.yml` | 定义容器名、端口映射、数据卷等运行配置 |
| `redis.conf` | Redis 配置文件 |
| `README.md` | 当前说明文档 |

## 2. 启动 Redis

进入当前目录：

```bash
cd /Users/liuchengyuan2025/Documents/java/hi-java-web/docker/redis72
```

启动：

```bash
docker compose up -d
```

这条命令会：

1. 根据 `Dockerfile` 构建本地镜像 `local/redis72:1.0`
2. 如果本地没有 `redis:7.2`，自动下载官方 Redis 镜像
3. 创建名为 `redis72` 的容器
4. 把容器内 Redis 的 `6379` 端口映射到本机 `6379`
5. 创建 `redis72-data` 数据卷保存 Redis 数据

## 3. 查看状态

```bash
docker compose ps
```

或者：

```bash
docker ps
```

看到 `redis72` 容器状态为 `Up`，说明已经启动。

## 4. 查看日志

```bash
docker compose logs -f redis72
```

退出日志查看：

```text
Ctrl + C
```

这不会停止 Redis。

## 5. 连接 Redis

如果本机安装了 `redis-cli`：

```bash
redis-cli -h 127.0.0.1 -p 6379
```

如果本机没有 `redis-cli`，可以直接使用容器里的客户端：

```bash
docker exec -it redis72 redis-cli
```

连接成功后会看到：

```text
127.0.0.1:6379>
```

## 6. 测试 Redis

进入 `redis-cli` 后执行：

```redis
PING
```

正常返回：

```text
PONG
```

写入一个 key：

```redis
SET name codex
```

读取：

```redis
GET name
```

删除：

```redis
DEL name
```

退出：

```redis
exit
```

## 7. 停止和再次启动

停止：

```bash
docker compose stop
```

再次启动：

```bash
docker compose start
```

这种方式不会删除 Redis 数据。

## 8. 删除容器但保留数据

```bash
docker compose down
```

下次再执行：

```bash
docker compose up -d
```

数据仍然保存在 `redis72-data` 数据卷里。

## 9. 删除容器和数据

如果你想完全重来：

```bash
docker compose down -v
```

`-v` 会删除数据卷，Redis 里的数据会丢失。

## 10. 常用命令速查

| 操作 | 命令 |
| --- | --- |
| 启动 | `docker compose up -d` |
| 查看状态 | `docker compose ps` |
| 查看日志 | `docker compose logs -f redis72` |
| 停止 | `docker compose stop` |
| 再次启动 | `docker compose start` |
| 删除容器，保留数据 | `docker compose down` |
| 删除容器和数据 | `docker compose down -v` |
| 进入容器 redis-cli | `docker exec -it redis72 redis-cli` |

## 11. docker-compose.yml 配置解释

```yaml
services:
  redis72:
    build:
      context: .
      dockerfile: Dockerfile
    image: local/redis72:1.0
    container_name: redis72
    ports:
      - "6379:6379"
    volumes:
      - redis72-data:/data
    restart: unless-stopped

volumes:
  redis72-data:
```

| 配置 | 含义 |
| --- | --- |
| `redis72` | 服务名 |
| `build.context: .` | 使用当前目录作为构建上下文 |
| `dockerfile: Dockerfile` | 使用当前目录下的 Dockerfile |
| `image: local/redis72:1.0` | 构建出的本地镜像名 |
| `container_name: redis72` | 容器名 |
| `"6379:6379"` | 本机 6379 映射到容器 6379 |
| `redis72-data:/data` | 使用数据卷保存 Redis 数据 |
| `restart: unless-stopped` | Docker 启动后自动恢复容器，除非手动 stop |

## 12. 常见问题

### 端口 6379 被占用

如果启动时报错类似：

```text
Bind for 0.0.0.0:6379 failed: port is already allocated
```

说明本机已经有 Redis 或其他程序占用了 6379。

可以把 `docker-compose.yml` 改成：

```yaml
ports:
  - "6380:6379"
```

然后连接：

```bash
redis-cli -h 127.0.0.1 -p 6380
```

### 为什么没有设置密码

当前配置是本机学习环境，为了入门简单，没有设置 Redis 密码。

如果你想设置密码，可以在 `redis.conf` 中增加：

```conf
requirepass 123456
```

然后重建并启动：

```bash
docker compose down
docker compose up -d --build
```

连接后认证：

```redis
AUTH 123456
```
