# jdbc-example

这个项目用于学习 Java Web 中最底层的数据库访问方式：原生 JDBC。

它只包含数据库访问代码和 JUnit 测试，不包含 Spring，也不启动服务器。

## 默认数据库

默认连接：

```text
jdbc:mysql://127.0.0.1:3306/library_system?useUnicode=true&characterEncoding=utf8&useSSL=false
```

默认账号：

```text
root / 123456
```

如果你的本地配置不同，可以用环境变量覆盖：

```text
JDBC_EXAMPLE_DB_URL
JDBC_EXAMPLE_DB_USER
JDBC_EXAMPLE_DB_PASSWORD
```

## 先准备数据

在图形客户端里按顺序执行：

```text
learn-docs/sql/01-create-library-system.sql
learn-docs/sql/02-init-library-system-data.sql
```

## 运行测试

```bash
./gradlew :jdbc-example:test
```

如果本地数据库没有启动，测试会自动跳过。
