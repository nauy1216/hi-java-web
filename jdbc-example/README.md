# jdbc-example

这个项目用于学习 Java Web 中最底层的数据库访问方式：原生 JDBC。

它只包含数据库访问代码和 JUnit 测试，不包含 Spring，也不启动服务器。这样做的好处是：你可以先把数据库连接、SQL 执行、结果集读取、事务这些基础动作看清楚，再去学习 MyBatis、MyBatis-Plus 或 Spring JDBC。

## 学习目标

通过这个项目，你可以练习这些常用 JDBC 用法：

- 使用 `DriverManager` 获取数据库连接。
- 使用 `PreparedStatement` 执行带参数的 SQL。
- 使用 `ResultSet` 读取查询结果。
- 完成单表 CRUD：新增、按 ID 查询、按条件查询、更新、删除、统计。
- 获取数据库自增主键。
- 编写动态 SQL：根据不为空的查询条件拼接 `WHERE`。
- 编写分页查询：`LIMIT ? OFFSET ?`。
- 编写多表 `JOIN` 查询。
- 编写多对多关系查询，例如管理员、角色、权限。
- 编写 `GROUP BY` 聚合统计。
- 使用 `executeBatch` 做批量插入。
- 使用 `setAutoCommit(false)`、`commit()`、`rollback()` 控制事务。
- 使用 SLF4J + Logback 打印 SQL、参数、影响行数、查询行数和耗时。

参考资料主要来自 Oracle 官方 JDBC 教程：

- [JDBC Basics](https://docs.oracle.com/javase/tutorial/jdbc/basics/index.html)
- [Using Prepared Statements](https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html)
- [Retrieving and Modifying Values from Result Sets](https://docs.oracle.com/javase/tutorial/jdbc/basics/retrieving.html)
- [Using Transactions](https://docs.oracle.com/javase/tutorial/jdbc/basics/transactions.html)

## 默认数据库

默认连接的是前面创建的图书管理系统数据库：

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

例如：

```bash
export JDBC_EXAMPLE_DB_URL='jdbc:mysql://127.0.0.1:3306/library_system?useUnicode=true&characterEncoding=utf8&useSSL=false'
export JDBC_EXAMPLE_DB_USER='root'
export JDBC_EXAMPLE_DB_PASSWORD='123456'
```

## 先准备数据

在 DBeaver、DataGrip、Navicat 等图形客户端里按顺序执行：

```text
learn-docs/sql/01-create-library-system.sql
learn-docs/sql/02-init-library-system-data.sql
```

如果你有 `mysql` 命令，也可以在 `hi-java-web` 根目录执行：

```bash
mysql -uroot -p < learn-docs/sql/01-create-library-system.sql
mysql -uroot -p < learn-docs/sql/02-init-library-system-data.sql
```

## 运行测试

在 `hi-java-web` 根目录执行：

```bash
./gradlew :jdbc-example:test
```

如果本地数据库没有启动，测试会自动跳过。

## SQL 日志

原生 JDBC 不会自动打印 SQL，所以项目里增加了 `JdbcSqlLogger`。

每次 DAO 执行 SQL 时，会输出类似日志：

```text
[JDBC SQL] SELECT id, isbn, title FROM book WHERE title LIKE ? LIMIT ? OFFSET ?
[JDBC PARAMS] [%Java%, 10, 0]
[JDBC QUERY] rows=10, cost=8ms
```

更新、删除、插入会打印影响行数：

```text
[JDBC UPDATE] rows=1, cost=4ms
```

批处理会打印每条批处理结果：

```text
[JDBC BATCH] results=[1, 1, 1], cost=6ms
```

事务会打印开始、提交、回滚：

```text
[JDBC TX] BEGIN borrowBook
[JDBC TX] COMMIT borrowBook
```

日志配置在：

```text
jdbc-example/src/main/resources/logback.xml
```

## 代码结构

```text
jdbc-example
├── build.gradle
├── README.md
└── src
    ├── main
    │   ├── java/com/example/jdbcexample
    │   │   ├── config
    │   │   │   └── DatabaseConfig.java
    │   │   ├── jdbc
    │   │   │   ├── JdbcConnectionFactory.java
    │   │   │   └── JdbcSqlLogger.java
    │   │   ├── dao
    │   │   │   ├── BookDao.java
    │   │   │   ├── BookCopyDao.java
    │   │   │   ├── BookTagDao.java
    │   │   │   ├── LibraryQueryDao.java
    │   │   │   └── ReaderDao.java
    │   │   ├── model
    │   │   └── service
    │   │       └── BorrowService.java
    │   └── resources
    │       └── logback.xml
    └── test
        └── java/com/example/jdbcexample/test
```

## 核心类说明

`DatabaseConfig`

读取数据库连接配置。默认使用本地 `library_system`，也支持环境变量覆盖。

`JdbcConnectionFactory`

统一创建 `Connection`。学习 JDBC 时先用这种简单工厂即可，后面学到连接池时再替换成 HikariCP、Druid 等。

常用方法：

- `getConnection()`：获取一个普通连接，适合最基础的 JDBC 示例。
- `getReadOnlyConnection()`：获取只读连接，适合查询场景。
- `getManualCommitConnection()`：获取 `autoCommit=false` 的连接，适合手动练习事务。
- `canConnect()`：检查数据库能不能连上。
- `describeConnection()`：查看当前连接目标，不会打印密码。
- `executeWithConnection()`：用回调方式执行普通 JDBC 代码，方法结束自动关闭连接。
- `executeReadOnly()`：用回调方式执行只读查询，方法结束自动关闭连接。
- `executeInTransaction()`：用回调方式执行事务，成功自动 `commit()`，失败自动 `rollback()`。
- `closeQuietly()`：演示老式 `finally` 关闭连接时的安全关闭写法。

普通连接写法：

```java
try (Connection connection = JdbcConnectionFactory.getConnection()) {
    // 使用 connection 创建 PreparedStatement。
}
```

只读查询写法：

```java
Long count = JdbcConnectionFactory.executeReadOnly(connection -> {
    try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM book");
         ResultSet rs = statement.executeQuery()) {
        rs.next();
        return rs.getLong(1);
    }
});
```

事务模板写法：

```java
JdbcConnectionFactory.executeInTransaction(connection -> {
    // 这里可以执行多条 SQL。
    // 全部成功时，executeInTransaction 会 commit。
    // 抛出 SQLException 或 RuntimeException 时，executeInTransaction 会 rollback。
    return null;
});
```

`JdbcSqlLogger`

统一打印 SQL 日志。DAO 里执行 SQL 前调用 `before()`，执行后调用 `afterQuery()`、`afterUpdate()` 或 `afterBatch()`。

`BookDao`

演示单表 CRUD：

- `insert()`：新增图书，并通过 `Statement.RETURN_GENERATED_KEYS` 获取自增 ID。
- `findById()`：按主键查询。
- `findByIsbn()`：按唯一键查询。
- `findByTitleKeyword()`：模糊查询和分页。
- `updatePriceByIsbn()`：更新价格。
- `updateStatusByIsbn()`：更新状态。
- `deleteByIsbn()`：删除图书。
- `countByStatus()`：统计数量。

`LibraryQueryDao`

演示更接近日常开发的查询：

- `searchBooks()`：动态 SQL 查询。
- `findBookDetails()`：图书、分类、出版社、作者、馆藏副本多表 JOIN。
- `countBooksByCategory()`：按分类聚合统计。
- `findActiveBorrowRecords()`：借阅列表 JOIN 查询。
- `findPermissionsByAdminUsername()`：管理员、角色、权限多对多查询。

`BookTagDao`

演示批处理：

- `batchInsert()`：使用 `addBatch()` 和 `executeBatch()` 批量新增标签。
- `deleteByCodePrefix()`：清理测试数据。
- `countByCodePrefix()`：验证批量新增结果。

`BorrowService`

演示事务：

- 借书时先检查副本是否可借。
- 插入一条借阅记录。
- 更新馆藏副本状态为 `borrowed`。
- 三步全部成功才 `commit()`。
- 中间任何一步失败都 `rollback()`。

## 推荐学习顺序

1. 先看 `JdbcConnectionFactory`，理解 JDBC 连接从哪里来。
2. 再看 `BookDao.findById()`，这是最小查询流程。
3. 再看 `BookDao.insert()`，理解参数绑定和自增主键。
4. 再看 `BookDao.findByTitleKeyword()`，理解模糊查询和分页。
5. 再看 `LibraryQueryDao.searchBooks()`，理解动态 SQL。
6. 再看 `LibraryQueryDao.findBookDetails()`，理解多表 JOIN。
7. 再看 `LibraryQueryDao.countBooksByCategory()`，理解聚合统计。
8. 再看 `BookTagDao.batchInsert()`，理解批处理。
9. 最后看 `BorrowService.borrowBook()`，理解事务。

## 为什么都用 PreparedStatement

项目里所有带外部参数的 SQL 都使用 `PreparedStatement`，原因有两个：

1. 参数和 SQL 模板分开，能降低 SQL 注入风险。
2. 数据库可以预编译 SQL 模板，重复执行时更友好。

不要这样拼接用户输入：

```java
String sql = "SELECT * FROM book WHERE title = '" + title + "'";
```

应该这样写：

```java
String sql = "SELECT * FROM book WHERE title = ?";
PreparedStatement statement = connection.prepareStatement(sql);
statement.setString(1, title);
```

## JDBC 的固定流程

大多数 JDBC 查询都是这个形状：

```java
try (Connection connection = JdbcConnectionFactory.getConnection();
     PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, keyword);
    try (ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
            // 从 ResultSet 读取字段，组装 Java 对象。
        }
    }
}
```

更新类 SQL 是这个形状：

```java
try (Connection connection = JdbcConnectionFactory.getConnection();
     PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, status);
    statement.setLong(2, id);
    int rows = statement.executeUpdate();
}
```

事务是这个形状：

```java
Connection connection = JdbcConnectionFactory.getConnection();
boolean oldAutoCommit = connection.getAutoCommit();
connection.setAutoCommit(false);
try {
    // 执行多条必须一起成功的 SQL。
    connection.commit();
} catch (SQLException ex) {
    connection.rollback();
    throw ex;
} finally {
    connection.setAutoCommit(oldAutoCommit);
    connection.close();
}
```
