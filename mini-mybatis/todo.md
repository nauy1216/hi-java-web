# mini-mybatis TODO

这个项目用于学习 MyBatis 的核心原理，不追求完整复刻 MyBatis，而是按阶段实现一条足够清晰的主链路。

## 阶段 1：最小闭环

目标：能通过 Mapper 接口调用 SQL，并返回 Java 对象。

- [x] 实现 `SqlSessionFactoryBuilder`。
- [x] 实现 `SqlSessionFactory`。
- [x] 实现 `SqlSession`。
- [x] 实现 `Configuration`，保存全局配置和所有 SQL 映射。
- [x] 实现 `MappedStatement`，表示一条 Mapper SQL。
- [x] 实现 XML 配置读取。
- [x] 实现 Mapper XML 读取。
- [x] 实现 Mapper 接口动态代理。
- [x] 实现 `MapperProxy`。
- [x] 实现 `statementId = namespace + "." + methodName` 的定位规则。
- [x] 实现 `selectOne`。
- [x] 实现 `selectList`。
- [x] 实现 `#{}` 参数占位符解析。
- [x] 实现 JDBC 执行 SQL。
- [x] 实现 `ResultSet -> Java Bean` 简化映射。

目标写法：

```java
BookMapper mapper = sqlSession.getMapper(BookMapper.class);
Book book = mapper.selectById(1L);
```

目标流程：

```text
Mapper 接口方法
-> 动态代理拦截
-> 生成 statementId
-> 找到 MappedStatement
-> 读取原始 SQL
-> 解析 #{id}
-> 生成 BoundSql
-> PreparedStatement 绑定参数
-> 执行 SQL
-> ResultSet 映射成 Book
```

## 阶段 2：Mapper XML 能力

目标：理解 MyBatis 如何管理 SQL。

- [ ] 实现 `SqlCommandType`，区分 `SELECT / INSERT / UPDATE / DELETE`。
- [ ] 实现 `ParameterMapping`，保存参数名和参数顺序。
- [ ] 实现 `BoundSql`，保存最终 SQL 和参数映射。
- [ ] 支持 Mapper `namespace`。
- [ ] 支持 statement `id`。
- [ ] 支持 `parameterType`。
- [ ] 支持 `resultType`。
- [ ] 支持简化版 `resultMap`。
- [ ] 支持 `<select>`。
- [ ] 支持 `<insert>`。
- [ ] 支持 `<update>`。
- [ ] 支持 `<delete>`。

示例：

```xml
<select id="selectById" resultType="Book">
    SELECT * FROM book WHERE id = #{id}
</select>
```

这条 XML 最终应该被解析成内存中的 `MappedStatement`。

## 阶段 3：增删改查和事务

目标：从查询扩展到完整数据库操作。

- [ ] 实现 `insert`。
- [ ] 实现 `update`。
- [ ] 实现 `delete`。
- [ ] 实现 `commit`。
- [ ] 实现 `rollback`。
- [ ] 实现 `openSession()`。
- [ ] 实现 `openSession(true)`。
- [ ] 实现 `autoCommit` 控制。
- [ ] 支持简化版 `useGeneratedKeys`。

目标 API：

```java
sqlSession.insert("book.insert", book);
sqlSession.update("book.update", book);
sqlSession.delete("book.delete", id);
sqlSession.commit();
sqlSession.rollback();
```

## 阶段 4：动态 SQL

目标：理解 MyBatis XML 动态 SQL 如何生成最终 SQL。

- [ ] 实现 `<where>`。
- [ ] 实现 `<if test="">`。
- [ ] 实现 `<foreach>`。
- [ ] 实现 `<set>`。
- [ ] 支持简单表达式：`name != null`。
- [ ] 支持简单表达式：`name != null and name != ''`。
- [ ] 支持集合遍历：`collection / item / open / separator / close`。

示例：

```xml
<where>
    <if test="name != null">
        AND name = #{name}
    </if>
</where>
```

示例：

```xml
<foreach collection="ids" item="id" open="(" separator="," close=")">
    #{id}
</foreach>
```

## 阶段 5：增强功能

这些功能不是第一版必须完成，但适合在最小闭环稳定后继续扩展。

- [ ] 实现一级缓存。
- [ ] 实现 `TypeHandler` 简化版。
- [ ] 实现插件机制 `Interceptor` 简化版。
- [ ] 支持注解 Mapper：`@Select`。
- [ ] 支持 `@Param`。
- [ ] 支持 `typeAliases`。
- [ ] 支持 `mapUnderscoreToCamelCase`。
- [ ] 支持 SQL 日志输出。
- [ ] 支持 Mapper 扫描。
- [ ] 实现简化版连接池。
- [ ] 实现 `selectMap`。
- [ ] 实现 `selectCursor`。
- [ ] 实现分页 `RowBounds`。

## 推荐实现顺序

1. `SqlSessionFactoryBuilder`
2. `SqlSessionFactory`
3. `SqlSession`
4. `Configuration`
5. `MappedStatement`
6. XML 配置解析
7. Mapper XML 解析
8. Mapper 动态代理
9. `selectOne`
10. `selectList`
11. `#{}` 参数解析
12. 单对象结果映射
13. 增删改
14. 事务
15. 动态 SQL
16. 缓存、TypeHandler、插件等扩展能力

## 暂不实现

为了保持学习项目清晰，第一阶段暂不实现：

- 完整 OGNL 表达式。
- 嵌套结果映射。
- 关联查询自动映射。
- 二级缓存。
- 多数据库厂商适配。
- 完整连接池。
- Spring 集成。
- MyBatis Generator。
