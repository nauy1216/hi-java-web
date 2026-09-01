# mybatis-plus-example

这个模块用于在 `mybatis-example` 之后继续学习 MyBatis-Plus 常用 API。

建议先阅读 [LEARNING_GUIDE.md](LEARNING_GUIDE.md)，它按学习顺序列出了每一步要运行的用例、应观察的 SQL 和配套练习。本 README 主要作为项目配置与 API 速查。

它沿用仓库现有学习项目的形式：

- 使用 Gradle 和 JDK 17。
- 连接同一个 MySQL 5.6 `library_system` 数据库。
- 不接入 Spring，不启动 Web 服务器，所有示例都放在 JUnit 中。
- 使用 Druid 管理数据库连接。
- 查询示例复用现有 `book` 表，高级写操作使用独立的 `mp_learning_user` 表。

## 依赖

```groovy
implementation 'com.baomidou:mybatis-plus-core:3.5.17'
implementation 'com.baomidou:mybatis-plus-extension:3.5.17'
implementation 'com.baomidou:mybatis-plus-jsqlparser:3.5.17'
implementation 'com.alibaba:druid:1.2.23'
runtimeOnly 'mysql:mysql-connector-java:5.1.49'
```

分页插件依赖 JSqlParser。MyBatis-Plus 3.5.9 起不再由 extension 模块自动携带它，所以这里显式声明 `mybatis-plus-jsqlparser`。

参考文档：

- [MyBatis-Plus 持久层接口](https://baomidou.com/guides/data-interface/)
- [条件构造器](https://baomidou.com/guides/wrapper/)
- [分页插件](https://baomidou.com/plugins/pagination/)
- [乐观锁插件](https://baomidou.com/plugins/optimistic-locker/)
- [逻辑删除](https://baomidou.com/guides/logic-delete/)
- [自动填充](https://baomidou.com/guides/auto-fill-field/)
- [批量操作](https://baomidou.com/guides/batch-operation/)
- [Druid](https://github.com/alibaba/druid)

## 默认数据库

```text
jdbc:mysql://127.0.0.1:3306/library_system?useUnicode=true&characterEncoding=utf8&useSSL=false
root / 123456
```

可以使用环境变量覆盖：

```text
MYBATIS_PLUS_EXAMPLE_DB_URL
MYBATIS_PLUS_EXAMPLE_DB_USER
MYBATIS_PLUS_EXAMPLE_DB_PASSWORD
```

## 准备数据库

先按仓库原有方式创建并初始化 `library_system`：

```text
learn-docs/sql/01-create-library-system.sql
learn-docs/sql/02-init-library-system-data.sql
```

再执行本模块的学习表脚本：

```text
mybatis-plus-example/src/main/resources/sql/01-create-mp-learning-user.sql
```

`mp_learning_user` 专门用于以下特性，不会改变现有业务表：

- `@TableLogic` 逻辑删除。
- `@Version` 乐观锁。
- `MetaObjectHandler` 字段自动填充。
- 批量新增和事务回滚。

## 运行

数据库准备好后，在仓库根目录执行：

```bash
./gradlew :mybatis-plus-example:test
```

只编译、不运行测试：

```bash
./gradlew :mybatis-plus-example:testClasses
```

如果数据库没有启动，集成测试会自动跳过。

## 代码结构

```text
mybatis-plus-example
├── build.gradle
├── README.md
└── src
    ├── main
    │   ├── java/com/example/mybatisplusexample
    │   │   ├── config
    │   │   │   ├── AuditMetaObjectHandler.java
    │   │   │   └── DatabaseConfig.java
    │   │   ├── factory
    │   │   │   └── MybatisPlusFactory.java
    │   │   ├── mapper
    │   │   │   ├── BookMapper.java
    │   │   │   └── LearningUserMapper.java
    │   │   └── model
    │   │       ├── Book.java
    │   │       └── LearningUser.java
    │   └── resources
    │       ├── logback.xml
    │       └── sql/01-create-mp-learning-user.sql
    └── test/java/com/example/mybatisplusexample/test
        ├── BookMapperApiTest.java
        ├── DruidAndFactoryTest.java
        ├── LearningUserCrudTest.java
        ├── PluginAndBatchApiTest.java
        └── TestDatabaseSupport.java
```

## Druid

`MybatisPlusFactory` 创建并配置一个 `DruidDataSource`：

```java
DruidDataSource dataSource = new DruidDataSource();
dataSource.setUrl(DatabaseConfig.getUrl());
dataSource.setUsername(DatabaseConfig.getUser());
dataSource.setPassword(DatabaseConfig.getPassword());
dataSource.setInitialSize(1);
dataSource.setMinIdle(1);
dataSource.setMaxActive(8);
dataSource.setValidationQuery("SELECT 1");
```

重点配置：

- `initialSize`：首次初始化的连接数。
- `minIdle`：连接池尽量保留的空闲连接数。
- `maxActive`：最多同时借出的连接数。
- `maxWait`：没有可用连接时的最长等待时间。
- `validationQuery`：连接有效性检查 SQL。
- `testWhileIdle`：空闲检查期间验证连接。

对应测试：`DruidAndFactoryTest`。

## BaseMapper

Mapper 只需继承：

```java
public interface BookMapper extends BaseMapper<Book> {
}
```

即可获得常用单表 API：

- `insert(entity)`：新增并回填自增主键。
- `deleteById(id)`：按主键删除；带 `@TableLogic` 时自动变成逻辑删除。
- `deleteByIds(ids)`：按多个主键删除。
- `updateById(entity)`：按主键更新非空字段。
- `update(wrapper)`：用 UpdateWrapper 指定 `SET` 和 `WHERE`。
- `selectById(id)`：按主键查询。
- `selectByIds(ids)`：按多个主键查询。
- `selectByMap(map)`：用数据库字段名组成等值条件。
- `selectOne(wrapper)`：查询单条记录。
- `selectList(wrapper)`：查询实体列表。
- `selectMaps(wrapper)`：查询 Map 列表，适合投影和聚合。
- `selectObjs(wrapper)`：查询第一列组成的列表。
- `selectCount(wrapper)`：统计数量。
- `selectPage(page, wrapper)`：分页查询。

对应测试：`BookMapperApiTest`、`LearningUserCrudTest`。

## 条件构造器

普通 `QueryWrapper` 使用数据库字段名，适合动态投影、聚合和复杂 SQL 片段：

```java
new QueryWrapper<Book>()
        .select("status", "COUNT(*) AS book_count")
        .eq("status", "published")
        .groupBy("status")
        .orderByAsc("status");
```

Lambda Wrapper 使用方法引用，重构字段时更安全：

```java
Wrappers.<Book>lambdaQuery()
        .eq(Book::getStatus, "published")
        .like(Book::getTitle, "Java")
        .in(Book::getCategoryId, List.of(6L, 7L, 8L))
        .orderByAsc(Book::getId);
```

更新条件也可以只写 Wrapper：

```java
mapper.update(Wrappers.<LearningUser>lambdaUpdate()
        .eq(LearningUser::getId, id)
        .set(LearningUser::getStatus, "disabled"));
```

`last("LIMIT 1")` 会把内容直接拼在 SQL 末尾，只应传入代码中固定的可信片段，不能接受用户输入。

## 分页

工厂把 `PaginationInnerInterceptor` 放在插件链末尾：

```java
Page<Book> request = Page.of(1, 5);
IPage<Book> result = mapper.selectPage(request, wrapper);
```

常用结果：

- `getRecords()`：当前页记录。
- `getTotal()`：总记录数。
- `getPages()`：总页数。
- `getCurrent()`：当前页码，从 1 开始。
- `getSize()`：每页数量。

示例限制单页最多 100 条，防止无意间读取过多数据。

## 自动填充

`LearningUser` 使用 `@TableField(fill = ...)` 声明填充时机，`AuditMetaObjectHandler` 提供具体值：

```java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createdAt;

@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updatedAt;
```

新增时还会初始化 `version=0` 和 `deleted=0`。

## 逻辑删除

```java
@TableLogic
private Integer deleted;
```

调用 `deleteById` 时实际执行 `UPDATE ... SET deleted=1`。之后 `selectById`、`selectList`、`selectCount` 等自动附加 `deleted=0`，业务查询不会再看到该记录。

测试清理方法刻意使用自定义物理删除 SQL，避免逻辑删除后的测试数据永久累积。

## 乐观锁

```java
@Version
private Integer version;
```

`OptimisticLockerInnerInterceptor` 更新时会把旧版本加入条件，并增加版本号：

```sql
UPDATE mp_learning_user
SET ..., version = version + 1
WHERE id = ? AND version = ? AND deleted = 0
```

两份对象先后更新时，第二份旧对象影响行数为 `0`，调用方应把它当作并发冲突处理。

## 防止全表更新

`BlockAttackInnerInterceptor` 会拒绝没有有效 `WHERE` 条件的更新或删除：

```java
mapper.update(Wrappers.<Book>lambdaUpdate()
        .set(Book::getStatus, "published"));
```

这个保护不能替代代码审查，但能拦住常见误操作。

## 批处理

纯 MyBatis 环境使用 `MybatisBatch`：

```java
MybatisBatch.Method<LearningUser> method =
        new MybatisBatch.Method<>(LearningUserMapper.class);

List<BatchResult> results = new MybatisBatch<>(
        MybatisPlusFactory.getSqlSessionFactory(), users, 100
).execute(method.insert());
```

批处理会使用 MyBatis 的 `ExecutorType.BATCH`。应控制批次大小，并检查 `BatchResult`；本项目用 `2` 只是为了让少量测试数据也能观察到分批行为。

## 事务

写操作默认打开 `autoCommit=false` 的 SqlSession：

```java
MybatisPlusFactory.executeInTransaction(sqlSession -> {
    LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
    mapper.insert(user);
    return user.getId();
});
```

回调正常结束会 `commit()`，抛出运行时异常会 `rollback()`，SqlSession 最终自动关闭。

## 为什么没有 IService 和 Db

这个模块的目标是展示 MyBatis-Plus 在无 Spring 容器下的核心行为，因此重点放在 `BaseMapper`、Wrapper 和插件。`IService`、Repository、`Db` 静态工具和 Spring Boot Starter 更适合后续单独建立 Spring 示例，否则会把自动装配、事务代理和组件扫描混入当前学习路径。

MyBatis-Plus 从 3.5.9 起也不再建议优先使用旧的通用 `IService` 抽象；实际项目应根据业务边界设计自己的 Service。
