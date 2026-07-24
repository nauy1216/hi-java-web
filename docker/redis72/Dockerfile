# 基于官方 Redis 7.2 镜像构建本地学习镜像。
#
# Redis 官方镜像支持 Apple Silicon 和 Intel Mac，不需要额外指定 linux/amd64。
FROM redis:7.2

# 使用自定义 redis.conf，方便学习 Redis 配置项。
COPY redis.conf /usr/local/etc/redis/redis.conf

# 按指定配置启动 Redis。
CMD ["redis-server", "/usr/local/etc/redis/redis.conf"]
