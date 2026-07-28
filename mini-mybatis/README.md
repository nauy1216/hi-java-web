# mini-mybatis

这个项目用于学习 MyBatis 的核心原理。

第一目标不是功能完整，而是把 MyBatis 最关键的执行链路实现出来：

```text
Mapper 接口
-> 动态代理
-> MappedStatement
-> SQL 参数解析
-> JDBC 执行
-> ResultSet 映射
-> 返回 Java 对象
```

详细规划见 [todo.md](/Users/liuchengyuan2025/Documents/java/hi-java-web/mini-mybatis/todo.md)。

## 运行测试

在 `hi-java-web` 根目录执行：

```bash
./gradlew :mini-mybatis:test
```
