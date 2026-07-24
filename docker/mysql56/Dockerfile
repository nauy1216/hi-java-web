# 基于官方 MySQL 5.6 镜像构建自己的学习镜像。
#
# 注意：
# 1. Dockerfile 负责定义镜像内容。
# 2. 容器名、端口映射、数据卷这些运行参数更适合放到 docker-compose.yml。
# 3. MySQL 5.6 官方镜像没有 Apple Silicon/arm64 版本，所以在 M 系列 Mac 上使用 amd64 镜像。
FROM --platform=linux/amd64 mysql:5.6

# 设置默认字符集相关配置。
# 官方 MySQL 镜像会读取 /etc/mysql/conf.d/ 下的 .cnf 文件。
COPY my.cnf /etc/mysql/conf.d/my.cnf

# 初始化 SQL 可以放到 initdb 目录。
# 第一次创建数据库目录时，官方镜像会自动执行 /docker-entrypoint-initdb.d/ 下的 .sql 文件。
COPY initdb/ /docker-entrypoint-initdb.d/
