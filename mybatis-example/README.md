# mybatis-example

这个项目用于在学完 `jdbc-example` 后继续学习 MyBatis。

它连接同一个 `library_system` 图书管理系统数据库，方便你对比两种写法：

- JDBC：自己创建 `Connection`、自己创建 `PreparedStatement`、自己绑定参数、自己遍历 `ResultSet`。
- MyBatis：自己写 SQL，但连接管理、参数绑定、结果映射、Mapper 代理、动态 SQL 由 MyBatis 帮你完成。

参考资料主要来自 MyBatis 官方文档：

- [MyBatis 官方入门文档](https://mybatis.org/mybatis-3/getting-started.html)
- [MyBatis XML Configuration](https://mybatis.org/mybatis-3/configuration.html)
- [MyBatis XML Mapper](https://mybatis.org/mybatis-3/sqlmap-xml.html)
- [MyBatis Dynamic SQL](https://mybatis.org/mybatis-3/dynamic-sql.html)
- [MyBatis Java API](https://mybatis.org/mybatis-3/java-api.html)

## 项目定位

这个项目不是生产项目模板，而是学习项目。

为了能看清 MyBatis 原理，项目没有接入 Spring，也没有接入 Web 服务器。所有功能都通过 JUnit 测试运行。

## 依赖说明

当前项目使用：

- MyBatis
- MySQL JDBC Driver
- SLF4J
- Logback
- JUnit 5

依赖使用标准 Maven 坐标，Gradle 会从 Maven Central 下载：

```groovy
implementation 'org.mybatis:mybatis:3.5.19'
runtimeOnly 'mysql:mysql-connector-java:5.1.49'
implementation 'org.slf4j:slf4j-api:2.0.13'
runtimeOnly 'ch.qos.logback:logback-classic:1.5.6'
```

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
MYBATIS_EXAMPLE_DB_URL
MYBATIS_EXAMPLE_DB_USER
MYBATIS_EXAMPLE_DB_PASSWORD
```

## 准备数据库

在图形客户端里按顺序执行：

```text
learn-docs/sql/01-create-library-system.sql
learn-docs/sql/02-init-library-system-data.sql
```

## 运行测试

在 `hi-java-web` 根目录执行：

```bash
./gradlew :mybatis-example:test
```

如果想强制重新执行：

```bash
./gradlew :mybatis-example:cleanTest :mybatis-example:test
```

## SQL 日志

MyBatis 已配置为使用 SLF4J 输出 SQL。

日志配置文件：

```text
mybatis-example/src/main/resources/logback.xml
```

测试输出中会看到类似内容：

```text
Preparing: SELECT id, isbn, title FROM book WHERE title LIKE CONCAT('%', ?, '%')
Parameters: Java(String)
Total: 5
```

新增、修改、删除会看到：

```text
Preparing: UPDATE book SET price = ? WHERE isbn = ?
Parameters: 99.00(BigDecimal), 978-7-MYBATIS-TEST(String)
Updates: 1
```

## 代码结构

```text
mybatis-example
├── build.gradle
├── README.md
└── src
    ├── main
    │   ├── java/com/example/mybatisexample
    │   │   ├── config
    │   │   │   └── DatabaseConfig.java
    │   │   ├── factory
    │   │   │   └── MyBatisSqlSessionFactory.java
    │   │   ├── mapper
    │   │   │   ├── BookTagMapper.java
    │   │   │   ├── BookXmlMapper.java
    │   │   │   └── ReaderAnnotationMapper.java
    │   │   └── model
    │   └── resources
    │       ├── db.properties
    │       ├── logback.xml
    │       ├── mybatis-config.xml
    │       └── com/example/mybatisexample/mapper
    │           ├── BookTagMapper.xml
    │           └── BookXmlMapper.xml
    └── test
        └── java/com/example/mybatisexample/test
```

## 核心概念

### SqlSessionFactory

`SqlSessionFactory` 是 MyBatis 的核心工厂。

通常一个应用只创建一个 `SqlSessionFactory`。

本项目位置：

```text
mybatis-example/src/main/java/com/example/mybatisexample/factory/MyBatisSqlSessionFactory.java
```

它演示了两种创建方式：

- `buildFromXml()`：读取 `mybatis-config.xml` 创建。
- `buildFromJavaConfig()`：用 Java 代码创建 `Configuration`。

### SqlSession

`SqlSession` 类似 MyBatis 版的数据库会话。

它内部会使用 JDBC `Connection`，并提供这些常用 API：

- `selectOne()`：查询单条记录。
- `selectList()`：查询列表。
- `selectMap()`：查询列表并转成 Map。
- `selectCursor()`：游标查询，适合大结果集逐行读取。
- `insert()`：执行新增。
- `update()`：执行修改。
- `delete()`：执行删除。
- `commit()`：提交事务。
- `rollback()`：回滚事务。
- `clearCache()`：清理当前 SqlSession 的一级缓存。
- `getMapper()`：获取 Mapper 接口代理对象。
- `getConnection()`：获取底层 JDBC 连接。

对应测试：

```text
mybatis-example/src/test/java/com/example/mybatisexample/test/SqlSessionApiTest.java
```

### Mapper 接口

Mapper 接口是 MyBatis 最常用的开发方式。

你写一个 Java 接口：

```java
Book selectById(long id);
```

再在 XML 中写同名 SQL：

```xml
<select id="selectById" resultMap="BookResultMap">
    SELECT ...
</select>
```

MyBatis 会在运行时生成代理对象。

你调用：

```java
BookXmlMapper mapper = sqlSession.getMapper(BookXmlMapper.class);
Book book = mapper.selectById(1L);
```

本质上 MyBatis 会找到对应 SQL，绑定参数，执行查询，再把结果映射成 `Book`。

### XML Mapper

XML Mapper 适合复杂 SQL。

本项目位置：

```text
mybatis-example/src/main/resources/com/example/mybatisexample/mapper/BookXmlMapper.xml
```

项目中演示了：

- `<resultMap>`：手动定义字段映射。
- `<sql>`：抽取可复用 SQL 片段。
- `<include>`：引用 SQL 片段。
- `<insert>`：新增。
- `<select>`：查询。
- `<update>`：修改。
- `<delete>`：删除。
- `useGeneratedKeys`：获取自增主键。
- `#{}`：安全参数绑定。
- `@Param`：多个参数命名。
- `resultType`：简单结果类型映射。
- `resultMap`：复杂结果映射。

### 注解 Mapper

注解 Mapper 适合简单 SQL。

本项目位置：

```text
mybatis-example/src/main/java/com/example/mybatisexample/mapper/ReaderAnnotationMapper.java
```

项目中演示了：

- `@Select`
- `@Results`
- `@Result`

简单查询写注解会很方便，但复杂 SQL 放在 XML 里更清晰。

### 动态 SQL

MyBatis 动态 SQL 可以减少 Java 里手动拼接 SQL 的代码。

本项目演示了：

- `<where>`：自动处理 WHERE 和多余 AND。
- `<if>`：条件成立才拼接 SQL。
- `<foreach>`：遍历集合，常用于批量插入或 `IN` 查询。

对应文件：

```text
mybatis-example/src/main/resources/com/example/mybatisexample/mapper/BookXmlMapper.xml
mybatis-example/src/main/resources/com/example/mybatisexample/mapper/BookTagMapper.xml
```

## 和 jdbc-example 的对比

JDBC 查询通常是：

```java
Connection connection = DriverManager.getConnection(...);
PreparedStatement statement = connection.prepareStatement(sql);
statement.setString(1, keyword);
ResultSet rs = statement.executeQuery();
```

MyBatis 查询通常是：

```java
try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
    BookXmlMapper mapper = sqlSession.getMapper(BookXmlMapper.class);
    List<Book> books = mapper.selectByTitleKeyword("Java", 10, 0);
}
```

你仍然要写 SQL，但不用手动写大量重复 JDBC 模板代码。

## 推荐学习顺序

1. 先看 `mybatis-config.xml`，理解 MyBatis 如何配置数据库和 Mapper。
2. 再看 `MyBatisSqlSessionFactory`，理解 `SqlSessionFactory` 和 `SqlSession`。
3. 再看 `BookXmlMapper.selectById()`，理解 Mapper 接口和 XML SQL 如何对应。
4. 再看 `BookXmlMapper.insert()`，理解新增和自增主键回填。
5. 再看 `BookXmlMapper.search()`，理解动态 SQL。
6. 再看 `BookTagMapper.batchInsert()`，理解 `<foreach>` 批量插入。
7. 再看 `ReaderAnnotationMapper`，理解注解写法。
8. 最后看 `SqlSessionApiTest`，系统理解官方 Java API。

## 本项目覆盖的官方 API 用法

`SqlSessionFactoryBuilder`

- `build(inputStream, environment, properties)`：从 XML 配置构建工厂。
- `build(configuration)`：从 Java 配置构建工厂。

`SqlSessionFactory`

- `openSession()`：打开默认会话。
- `openSession(boolean autoCommit)`：打开指定自动提交行为的会话。

`SqlSession`

- `selectOne(statement)`
- `selectOne(statement, parameter)`
- `selectList(statement, parameter)`
- `selectList(statement, parameter, rowBounds)`
- `selectMap(statement, mapKey)`
- `selectCursor(statement)`
- `insert(statement, parameter)`
- `update(statement, parameter)`
- `delete(statement, parameter)`
- `commit()`
- `rollback()`
- `clearCache()`
- `getMapper(type)`
- `getConnection()`

XML 标签：

- `<configuration>`
- `<properties>`
- `<settings>`
- `<typeAliases>`
- `<environments>`
- `<environment>`
- `<transactionManager>`
- `<dataSource>`
- `<mappers>`
- `<mapper>`
- `<resultMap>`
- `<id>`
- `<result>`
- `<sql>`
- `<include>`
- `<insert>`
- `<select>`
- `<update>`
- `<delete>`
- `<where>`
- `<if>`
- `<foreach>`

注解：

- `@Select`
- `@Results`
- `@Result`
- `@Param`
- `@MapKey`

## 重要提醒

MyBatis 不是“不用 SQL”。

MyBatis 的核心价值是：

- SQL 仍然由你控制。
- 重复 JDBC 模板代码由框架处理。
- 参数绑定更安全。
- 结果映射更清晰。
- 动态 SQL 更容易维护。
- Mapper 接口让数据库访问代码更像普通 Java 方法调用。
