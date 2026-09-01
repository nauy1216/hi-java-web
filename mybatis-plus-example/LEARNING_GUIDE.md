# MyBatis-Plus 学习指南

这份指南配合 `mybatis-plus-example` 的代码和测试使用。目标不是记住所有方法，而是建立一套清晰的判断方式：什么场景用 `BaseMapper`，什么场景用 Wrapper，插件改变了哪部分 SQL，以及写操作如何保证正确性。

## 1. 学习前准备

建议已经了解：

- Java 类、接口、泛型和方法引用。
- JDBC 的连接、事务和 PreparedStatement。
- MyBatis 的 `SqlSessionFactory`、`SqlSession`、Mapper 接口和参数绑定。
- 基础 SQL，包括 `SELECT`、`INSERT`、`UPDATE`、`DELETE`、`WHERE`、`ORDER BY`、`GROUP BY` 和 `LIMIT`。

数据库启动后，按顺序执行：

```text
learn-docs/sql/01-create-library-system.sql
learn-docs/sql/02-init-library-system-data.sql
mybatis-plus-example/src/main/resources/sql/01-create-mp-learning-user.sql
```

先确认代码能够编译：

```bash
./gradlew :mybatis-plus-example:testClasses
```

运行整个模块：

```bash
./gradlew :mybatis-plus-example:test
```

强制重新执行测试并显示 SQL：

```bash
./gradlew :mybatis-plus-example:cleanTest :mybatis-plus-example:test
```

## 2. 先建立整体认识

一次 Mapper 调用会经过以下路径：

```text
测试或业务代码
    -> Mapper 代理对象
    -> BaseMapper 注入的 MappedStatement
    -> MybatisPlusInterceptor 插件链
    -> MyBatis Executor
    -> Druid 获取 Connection
    -> MySQL
```

各部分职责：

| 组件 | 负责什么 | 本项目位置 |
| --- | --- | --- |
| `DruidDataSource` | 创建、复用和检查数据库连接 | `MybatisPlusFactory` |
| `MybatisConfiguration` | 注册 Mapper、日志和 MyBatis 全局行为 | `MybatisPlusFactory` |
| `GlobalConfig` | 主键策略、逻辑删除和自动填充 | `MybatisPlusFactory` |
| `BaseMapper<T>` | 注入常用单表 CRUD SQL | `BookMapper`、`LearningUserMapper` |
| Wrapper | 通过 Java API 构造字段、条件、排序和更新内容 | 各测试类 |
| InnerInterceptor | 在 SQL 执行前增加分页、乐观锁或安全检查 | `MybatisPlusFactory` |
| `MetaObjectHandler` | 在新增或更新前填充实体字段 | `AuditMetaObjectHandler` |

MyBatis-Plus 是 MyBatis 的增强层。Mapper 最终仍由 MyBatis 执行，事务最终仍由 JDBC Connection 提交或回滚。

## 3. 第一阶段：Druid 和工厂

先阅读：

```text
src/main/java/com/example/mybatisplusexample/config/DatabaseConfig.java
src/main/java/com/example/mybatisplusexample/factory/MybatisPlusFactory.java
src/test/java/com/example/mybatisplusexample/test/DruidAndFactoryTest.java
```

只运行这一组测试：

```bash
./gradlew :mybatis-plus-example:test \
  --tests com.example.mybatisplusexample.test.DruidAndFactoryTest
```

重点理解：

1. `DruidDataSource` 实现了标准 `DataSource` 接口，MyBatis 不需要知道连接池内部如何工作。
2. `initialSize` 不是并发上限，`maxActive` 才是最多可借出的连接数。
3. `maxWait` 到期仍拿不到连接时会抛出异常，不能把它设置成无限等待来掩盖连接泄漏。
4. `validationQuery` 应使用开销很小的语句，例如 MySQL 的 `SELECT 1`。
5. `SqlSession` 用完必须关闭，关闭后底层连接会归还 Druid，而不是直接销毁。

练习：

- 把 `maxActive` 临时改成 `2`，在调试器中观察 Druid 的 `getActiveCount()` 和 `getPoolingCount()`。
- 给 `DatabaseConfig` 设置环境变量，确认程序连接到覆盖后的地址。
- 思考为什么密码不能打印到日志，也不应提交真实生产密码。

## 4. 第二阶段：实体映射

阅读：

```text
src/main/java/com/example/mybatisplusexample/model/Book.java
src/main/java/com/example/mybatisplusexample/model/LearningUser.java
```

### 4.1 表和主键

```java
@TableName("book")
public class Book {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
}
```

- `@TableName` 指定表名。
- `@TableId` 指定主键字段和生成策略。
- `IdType.AUTO` 表示使用数据库自增值，插入成功后 MyBatis 会把主键写回实体。
- 开启下划线转驼峰后，`category_id` 可以自动映射到 `categoryId`。

### 4.2 特性注解

`LearningUser` 额外使用：

- `@TableLogic`：删除时更新标记，查询时自动排除已删除数据。
- `@Version`：更新时检查旧版本，避免覆盖其他事务已经完成的修改。
- `@TableField(fill = ...)`：声明字段在哪些操作发生前需要填充。

练习：

- 给 `LearningUser` 增加一个可空的 `remark` 字段，并同步修改建表 SQL。
- 去掉 `@TableName`，观察默认类名转表名后生成的 SQL，再恢复注解。

## 5. 第三阶段：BaseMapper 查询

阅读并运行：

```text
src/test/java/com/example/mybatisplusexample/test/BookMapperApiTest.java
```

```bash
./gradlew :mybatis-plus-example:test \
  --tests 'com.example.mybatisplusexample.test.BookMapperApiTest.shouldUseBaseMapperQueryMethods'
```

依次观察：

| API | 典型用途 | 结果 |
| --- | --- | --- |
| `selectById(id)` | 已知单个主键 | 一个实体或 `null` |
| `selectByIds(ids)` | 已知多个主键 | 实体列表 |
| `selectByMap(map)` | 多个字段都是等值条件 | 实体列表 |
| `selectOne(wrapper)` | 条件最多匹配一行 | 一个实体、`null`，多行会异常 |
| `selectList(wrapper)` | 普通列表查询 | 实体列表 |
| `selectCount(wrapper)` | 条件计数 | `long` |

关键点：

- `selectByMap` 的 key 是数据库列名，例如 `category_id`，不是 Java 属性名 `categoryId`。
- `selectOne` 不会自动添加 `LIMIT 1`。如果条件可能匹配多条，应完善唯一条件；只有明确接受任意一条时才使用固定的 `last("LIMIT 1")`。
- 不要先 `selectList()` 再调用 Java 的 `size()` 做数据库计数，应该让数据库执行 `COUNT(*)`。

练习：

- 用 `selectByMap(Map.of("status", "published", "category_id", 6L))` 查询图书。
- 用 `selectCount` 分别统计 published 和 offline 的数量。
- 传入一个不存在的 ID，确认 `selectById` 返回 `null`。

## 6. 第四阶段：条件构造器

### 6.1 QueryWrapper

`QueryWrapper` 使用字符串形式的数据库列名：

```java
new QueryWrapper<Book>()
        .select("id", "isbn", "title", "price")
        .eq("status", "published")
        .like("title", "Java")
        .between("price", 30, 200)
        .orderByDesc("price");
```

适合：

- 动态指定查询字段。
- 聚合表达式，例如 `COUNT(*) AS book_count`。
- 需要直接表达数据库列或 SQL 函数的场景。

风险是字符串不能被编译器检查，重命名字段时容易漏改。

### 6.2 LambdaQueryWrapper

```java
Wrappers.<Book>lambdaQuery()
        .eq(Book::getStatus, "published")
        .like(Book::getTitle, "Java")
        .in(Book::getCategoryId, List.of(6L, 7L, 8L))
        .orderByAsc(Book::getId);
```

方法引用会根据实体映射获得数据库列名，适合绝大多数实体查询。

### 6.3 按条件决定是否拼接

Wrapper 的多数方法都有一个 boolean 重载：

```java
wrapper.like(keyword != null && !keyword.isBlank(), Book::getTitle, keyword)
       .eq(status != null, Book::getStatus, status)
       .ge(minPrice != null, Book::getPrice, minPrice);
```

这比在外层写很多 `if` 更紧凑，但条件过多时仍应抽取为含义明确的查询方法。

### 6.4 条件分组

```java
wrapper.eq(Book::getStatus, "published")
       .and(group -> group
               .like(Book::getTitle, "Java")
               .or()
               .like(Book::getSubtitle, "Java"));
```

对应：

```sql
WHERE status = 'published'
  AND (title LIKE '%Java%' OR subtitle LIKE '%Java%')
```

练习：

- 实现“标题或副标题包含 Java，并且价格大于 50”的查询。
- 使用 `allEq` 从 Map 生成多个等值条件，分别尝试是否过滤 null。
- 使用 `isNull`、`isNotNull`、`notIn` 和 `orderBy`，观察生成的 SQL。

安全提醒：Wrapper 字段名、`apply`、`last`、`orderBy` 等 SQL 片段不能直接使用前端传来的字符串。值参数通常会走预编译绑定，但 SQL 结构片段不会。

## 7. 第五阶段：投影、聚合和分页

运行 `BookMapperApiTest` 中的：

- `shouldReturnMapAndSingleColumnResults`
- `shouldUsePaginationInterceptor`

### 7.1 返回类型选择

```java
List<Book> entities = mapper.selectList(wrapper);
List<Map<String, Object>> rows = mapper.selectMaps(wrapper);
List<Object> firstColumn = mapper.selectObjs(wrapper);
```

- 查询完整或稳定的实体字段时用 `selectList`。
- 动态投影、聚合结果没有对应 DTO 时可用 `selectMaps`。
- 只要一列时可用 `selectObjs`，但返回 `Object`，调用方要正确转换类型。
- 生产代码中的固定复杂结果通常更适合定义 DTO 和自定义 Mapper SQL，而不是长期传播 Map。

### 7.2 分页

```java
Page<Book> request = Page.of(1, 5);
IPage<Book> result = mapper.selectPage(request, wrapper);
```

默认会执行两条 SQL：

1. `COUNT` 查询总记录数。
2. 带 `LIMIT` 的当前页查询。

如果页面不需要总数，可以关闭 count 查询以减少一次数据库访问：

```java
Page<Book> request = Page.of(1, 5, false);
```

分页插件应放在插件链靠后的位置，避免它改写 SQL 后影响其他插件的分析结果。本项目把它放在最后。

练习：

- 查询第 2 页，每页 3 条，打印 current、size、pages、total 和 records。
- 关闭 count 查询，比较日志中的 SQL 数量。
- 为分页条件中的字段建立或核对索引，使用 `EXPLAIN` 观察执行计划。

## 8. 第六阶段：新增、修改和逻辑删除

阅读并运行：

```text
src/test/java/com/example/mybatisplusexample/test/LearningUserCrudTest.java
```

### 8.1 insert

```java
LearningUser user = new LearningUser();
user.setUsername("demo");
user.setDisplayName("演示用户");
mapper.insert(user);
```

观察插入后：

- `id` 被数据库自增主键回填。
- `createdAt`、`updatedAt` 被自动填充。
- `version` 初始化为 0。
- `deleted` 初始化为 0。

### 8.2 updateById

```java
user.setDisplayName("新名称");
mapper.updateById(user);
```

默认只更新满足字段策略的属性。不要为更新操作随意构造一个包含默认值的完整实体，否则可能覆盖不应修改的数据。

### 8.3 LambdaUpdateWrapper

```java
mapper.update(Wrappers.<LearningUser>lambdaUpdate()
        .eq(LearningUser::getId, id)
        .set(LearningUser::getStatus, "disabled")
        .set(LearningUser::getEmail, null));
```

Wrapper 的 `set` 能明确表达更新字段，也能主动把字段更新成 null。

### 8.4 逻辑删除

```java
mapper.deleteById(id);
```

对 `LearningUser` 生成的是类似 SQL：

```sql
UPDATE mp_learning_user
SET deleted = 1
WHERE id = ? AND deleted = 0
```

之后普通查询会自动带上 `deleted = 0`。逻辑删除数据仍占用唯一索引，例如删除用户后用相同 username 再次插入仍可能冲突，表设计时必须考虑这一点。

练习：

- 用 `deleteByIds` 一次逻辑删除多条数据。
- 在数据库客户端直接查询 `deleted=1` 的行，确认它仍存在。
- 思考恢复逻辑删除数据需要哪些权限、审计信息和唯一键处理。

## 9. 第七阶段：插件

阅读并运行：

```text
src/test/java/com/example/mybatisplusexample/test/PluginAndBatchApiTest.java
```

### 9.1 乐观锁

对象读取时版本为 0，第一次更新大致生成：

```sql
UPDATE mp_learning_user
SET display_name = ?, version = 1, updated_at = ?
WHERE id = ? AND version = 0 AND deleted = 0
```

旧对象再次用 `version=0` 更新时影响行数为 0。正确的业务处理是：

1. 检查更新影响行数。
2. 为 0 时提示数据已变化，或重新读取后有限次数重试。
3. 不要把 0 行更新当成成功。

乐观锁适合冲突较少的场景。高冲突资源可能需要数据库悲观锁或重新设计并发模型。

### 9.2 防全表更新和删除

`BlockAttackInnerInterceptor` 拒绝没有有效 WHERE 的 UPDATE/DELETE。它是最后一道保护，不代表带 WHERE 的语句一定安全，例如一个始终为真的条件仍可能影响全表。

练习：

- 给全表更新示例增加明确的状态条件，确认不再被拦截。
- 在执行批量更新前先用同一个 Wrapper 执行 `selectCount`，展示预计影响行数。

## 10. 第八阶段：批处理和事务

### 10.1 MybatisBatch

```java
MybatisBatch.Method<LearningUser> method =
        new MybatisBatch.Method<>(LearningUserMapper.class);

List<BatchResult> results = new MybatisBatch<>(
        MybatisPlusFactory.getSqlSessionFactory(), users, 100
).execute(method.insert());
```

注意：

- 批处理使用 `ExecutorType.BATCH`，不是把多个值拼成一条超长 INSERT。
- 合理拆分批次，避免内存占用、超时和单事务日志过大。
- 检查 `BatchResult`，不要只假设全部成功。
- 大批量任务需要设计幂等、失败重试和断点续传。

### 10.2 事务边界

```java
MybatisPlusFactory.executeInTransaction(sqlSession -> {
    LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
    mapper.insert(first);
    mapper.insert(second);
    return null;
});
```

事务原则：

- 同一事务中的 Mapper 必须来自同一个 `SqlSession`。
- 所有操作成功才提交。
- 失败时回滚并继续向上抛出异常。
- 不要在一个数据库事务里执行耗时网络请求。
- 事务越长，持有连接和数据库锁的时间越长。

练习：

- 在两次 insert 之间主动抛异常，确认两条数据都不存在。
- 制造唯一键冲突，观察异常和回滚结果。
- 把两个 Mapper 从不同 SqlSession 获取，说明为什么它们不属于同一个事务。

## 11. API 选择速查

| 需求 | 推荐 API |
| --- | --- |
| 按主键查询 | `selectById` |
| 按多个主键查询 | `selectByIds` |
| 简单动态列表 | `selectList` + `LambdaQueryWrapper` |
| 只查一条且条件唯一 | `selectOne` |
| 只统计数量 | `selectCount` |
| 动态投影或临时聚合 | `selectMaps` |
| 只返回一列 | `selectObjs` |
| 标准分页 | `selectPage` |
| 新增一行 | `insert` |
| 按主键修改实体字段 | `updateById` |
| 明确更新某几个字段 | `update` + `LambdaUpdateWrapper` |
| 按主键删除 | `deleteById` |
| 按多个主键删除 | `deleteByIds` |
| 多条同构写操作 | `MybatisBatch` |
| 复杂 JOIN、窗口函数或数据库特有 SQL | 自定义 Mapper SQL/XML |

不要为了“全程零 SQL”而强行使用 Wrapper。复杂 SQL 用 XML 或注解写清楚，通常比层层嵌套的构造器更容易维护和优化。

## 12. 常见问题

### Mapper 方法启动时报 Invalid bound statement

检查：

- Mapper 是否继承 `BaseMapper<T>`。
- 是否使用 `MybatisConfiguration` 和 `MybatisSqlSessionFactoryBuilder`。
- Mapper 是否通过 `configuration.addMapper` 注册。
- 实体泛型、表名和主键注解是否正确。

### 分页没有生效

检查：

- 是否引入 `mybatis-plus-jsqlparser`。
- 是否注册 `PaginationInnerInterceptor`。
- 是否使用 MyBatis-Plus 的 `Page`/`IPage` 参数。
- 分页插件是否位于插件链靠后位置。

### 自动填充没有生效

检查：

- 字段是否添加 `@TableField(fill = ...)`。
- `MetaObjectHandler` 是否放入 `GlobalConfig`。
- Java 属性名是否与 handler 中的字符串完全一致。
- 使用 `update(wrapper)` 时没有实体参数，因此无法依赖实体自动填充；需要传实体或在 Wrapper 中明确 `set`。

### 乐观锁没有阻止覆盖

检查：

- 字段是否标注 `@Version`。
- 是否注册 `OptimisticLockerInnerInterceptor`。
- 更新对象是否带有查询时读取到的旧版本号。
- 是否检查了更新影响行数。

### 删除后数据库中仍有数据

这是逻辑删除的预期行为。普通查询自动隐藏 `deleted=1` 的行；管理、恢复和清理逻辑需要单独设计。

### 数据库没有启动时测试如何处理

`TestDatabaseSupport` 会检查连接、book 初始数据和学习表。条件不满足时使用 JUnit assumption 跳过测试，而不是把环境未准备好报告成代码失败。

## 13. 推荐练习路线

完成现有用例后，可以依次增加：

1. `BookSearchCondition`，根据非空字段动态构造 Lambda Wrapper。
2. 自定义 Mapper 方法，完成图书、分类、出版社的 JOIN 查询并映射到 DTO。
3. 使用 `ResultHandler` 或 Cursor 处理较大的查询结果。
4. 给 `mp_learning_user` 增加唯一键冲突测试和事务回滚测试。
5. 增加一个审计字段，记录逻辑删除时间，并研究带填充的删除 API。
6. 使用 Testcontainers 建立自动启动的 MySQL 集成测试环境。
7. 新建 Spring Boot 示例，对比自动装配、Mapper 扫描和 `@Transactional` 与当前纯 Java写法的差别。

学习时始终同时看三样东西：Java 调用、日志中的最终 SQL、数据库中的最终数据。只看 API 名称，很容易忽略字段策略、插件改写和事务边界带来的真实行为。
