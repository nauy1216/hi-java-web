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

## 当前进度

已完成阶段 1：最小闭环。

已完成阶段 2：Mapper XML 能力。

已完成阶段 3：增删改查和事务。

当前已经支持：

- 模仿 MyBatis 官方 API：`Resources.getResourceAsStream(...)`。
- 读取 `mybatis-config.xml`。
- 支持 MyBatis 风格 `<configuration>`。
- 支持 MyBatis 风格 `<properties resource="..."/>`。
- 支持 `${}` 属性占位符。
- 支持 MyBatis 风格 `<environments default="...">`。
- 支持 MyBatis 风格 `<environment id="...">`。
- 支持 MyBatis 风格 `<transactionManager type="JDBC"/>` 配置形状。
- 支持 MyBatis 风格 `<dataSource type="UNPOOLED">` 配置形状。
- 支持 MyBatis 风格 `<mappers>` 和 `<mapper resource="..."/>`。
- 支持 MyBatis 风格 Mapper XML 的 `DOCTYPE`。
- 读取 Mapper XML。
- 把 `<select>` 解析成 `MappedStatement`。
- 通过 `SqlSessionFactoryBuilder` 创建 `SqlSessionFactory`。
- 通过 `SqlSessionFactory.openSession()` 打开 `SqlSession`。
- 通过 `SqlSession.selectOne()` 查询单条记录。
- 通过 `SqlSession.selectList()` 查询多条记录。
- 通过 `SqlSession.getMapper()` 获取 Mapper 动态代理。
- 通过 `statementId = namespace + "." + methodName` 定位 SQL。
- 把 SQL 中的 `#{}` 解析成 JDBC `?`。
- 绑定简单参数和 JavaBean 参数。
- 使用 JDBC `PreparedStatement` 执行查询。
- 把 `ResultSet` 映射成 Java Bean。
- 支持 `SqlCommandType` 区分 `SELECT / INSERT / UPDATE / DELETE`。
- 支持 `MappedStatement` 保存 `namespace`、`id`、`statementId`。
- 支持 `MappedStatement` 保存 `parameterType`。
- 支持 `MappedStatement` 保存 `resultType`。
- 支持简化版 `resultMap`。
- 支持 `<select>` 使用 `resultType`。
- 支持 `<select>` 使用 `resultMap`。
- 支持解析 `<insert>`。
- 支持解析 `<update>`。
- 支持解析 `<delete>`。
- 支持 `ParameterMapping` 保存参数名和参数顺序。
- 支持 `SqlSessionFactory.getConfiguration()` 查看解析后的配置对象。
- 支持 `SqlSession.insert()` 执行新增。
- 支持 `SqlSession.update()` 执行修改。
- 支持 `SqlSession.delete()` 执行删除。
- 支持 Mapper 代理自动分发 `select / insert / update / delete`。
- 支持 `SqlSession.commit()` 提交事务。
- 支持 `SqlSession.rollback()` 回滚事务。
- 支持 `SqlSessionFactory.openSession()` 创建手动提交会话。
- 支持 `SqlSessionFactory.openSession(true)` 创建自动提交会话。
- 支持简化版 `useGeneratedKeys`，可以把自增主键写回参数对象。

## MyBatis 风格用法

现在测试里的使用方式已经和 MyBatis 官方入门示例保持同一种形状：

```java
String resource = "mybatis-config.xml";
InputStream inputStream = Resources.getResourceAsStream(resource);
SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
    BookMapper mapper = sqlSession.getMapper(BookMapper.class);
    Book book = mapper.selectById(1L);
}
```

配置文件也改成 MyBatis 风格：

```xml
<configuration>
    <properties resource="db.properties"/>
    <environments default="development">
        <environment id="development">
            <transactionManager type="JDBC"/>
            <dataSource type="UNPOOLED">
                <property name="driver" value="${jdbc.driver}"/>
                <property name="url" value="${jdbc.url}"/>
                <property name="username" value="${jdbc.username}"/>
                <property name="password" value="${jdbc.password}"/>
            </dataSource>
        </environment>
    </environments>
    <mappers>
        <mapper resource="com/example/minimybatis/test/fixture/BookMapper.xml"/>
    </mappers>
</configuration>
```

Mapper XML 示例：

```xml
<mapper namespace="com.example.minimybatis.test.fixture.BookMapper">
    <resultMap id="BookResultMap" type="com.example.minimybatis.test.fixture.Book">
        <id column="id" property="id"/>
        <result column="isbn" property="isbn"/>
        <result column="category_id" property="categoryId"/>
        <result column="publisher_id" property="publisherId"/>
        <result column="title" property="title"/>
        <result column="price" property="price"/>
        <result column="status" property="status"/>
    </resultMap>

    <select id="selectById" parameterType="java.lang.Long" resultMap="BookResultMap">
        SELECT id, isbn, title, category_id, publisher_id, price, status
        FROM book
        WHERE id = #{id}
    </select>

    <insert id="insert"
            parameterType="com.example.minimybatis.test.fixture.Book"
            useGeneratedKeys="true"
            keyProperty="id"
            keyColumn="id">
        INSERT INTO book (isbn, title, category_id, publisher_id, price, status)
        VALUES (#{isbn}, #{title}, #{categoryId}, #{publisherId}, #{price}, #{status})
    </insert>
</mapper>
```

增删改和事务示例：

```java
try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
    BookMapper mapper = sqlSession.getMapper(BookMapper.class);
    Book book = new Book();
    book.setIsbn("978-demo");
    book.setTitle("mini-mybatis demo");
    book.setCategoryId(1L);
    book.setPublisherId(1L);
    book.setPrice(new BigDecimal("39.90"));
    book.setStatus("published");

    mapper.insert(book);
    book.setTitle("mini-mybatis updated");
    mapper.updateTitleById(book);
    mapper.deleteById(book.getId());

    sqlSession.commit();
}
```

`openSession()` 默认是手动提交，适合学习事务边界；`openSession(true)` 是自动提交，执行每条增删改后数据库会立即提交。

## 运行测试

在 `hi-java-web` 根目录执行：

```bash
./gradlew :mini-mybatis:test
```
