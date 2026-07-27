# SQL 学习资料：图书管理系统版

> 本文档参考菜鸟教程 SQL / MySQL 教程的知识结构重新整理，并统一使用本项目新设计的 `library_system` 图书管理系统数据库作为练习环境。  
> 建议学习方式：每一节都打开 MySQL 客户端亲手执行 SQL，先看结果，再改条件，再观察变化。

## 1. 准备数据库

SQL 文件位置：

```text
learn-docs/sql/01-create-library-system.sql
learn-docs/sql/02-init-library-system-data.sql
```

如果终端有 `mysql` 命令，可以这样执行：

```bash
mysql -uroot -p < learn-docs/sql/01-create-library-system.sql
mysql -uroot -p < learn-docs/sql/02-init-library-system-data.sql
```

如果只使用图形客户端，按这个顺序执行：

1. 打开 `learn-docs/sql/01-create-library-system.sql`
2. 使用客户端的“执行脚本 / Execute Script”，从第一行执行完整文件
3. 执行完成后，打开 `learn-docs/sql/02-init-library-system-data.sql`
4. 再次使用“执行脚本 / Execute Script”执行完整文件

注意：

- 第二个初始化脚本已经改成普通 SQL，不使用存储过程，也不使用 `DELIMITER`。
- 不要只执行 SQL 文件中间的一段，否则可能出现 `No database selected`。
- 如果客户端没有自动切换数据库，可以先单独执行 `USE library_system;`。

进入数据库：

```sql
USE library_system;

SHOW TABLES;
```

查看核心表结构：

```sql
DESC book;
DESC book_copy;
DESC reader;
DESC borrow_record;
DESC role;
DESC permission;
```

## 2. 业务表关系

这套图书管理系统包含这些模块：

| 模块 | 主要表 |
| --- | --- |
| 图书资料 | `book_category`、`publisher`、`author`、`book` |
| 多对多关系 | `book_author`、`book_tag`、`book_tag_relation` |
| 馆藏位置 | `library_area`、`bookshelf`、`book_copy` |
| 读者 | `reader_level`、`reader` |
| 借阅预约 | `borrow_record`、`reservation` |
| 罚款支付 | `fine_record`、`payment_record` |
| 权限 | `admin_user`、`role`、`permission`、`admin_user_role`、`role_permission` |
| 日志 | `operation_log` |

核心关系：

```text
book_category 1 ---- N book
publisher     1 ---- N book
book          N ---- N author，通过 book_author
book          N ---- N book_tag，通过 book_tag_relation
library_area  1 ---- N bookshelf
bookshelf     1 ---- N book_copy
book          1 ---- N book_copy
reader_level  1 ---- N reader
reader        1 ---- N borrow_record
book_copy     1 ---- N borrow_record
reader        1 ---- N reservation
book          1 ---- N reservation
admin_user    N ---- N role，通过 admin_user_role
role          N ---- N permission，通过 role_permission
```

## 3. SQL 分类

| 分类 | 作用 | 常见语句 |
| --- | --- | --- |
| DQL | 查询数据 | `SELECT` |
| DML | 增删改数据 | `INSERT`、`UPDATE`、`DELETE` |
| DDL | 定义库表结构 | `CREATE`、`ALTER`、`DROP` |
| DCL | 权限控制 | `GRANT`、`REVOKE` |
| TCL | 事务控制 | `START TRANSACTION`、`COMMIT`、`ROLLBACK` |

学习顺序建议：

1. `SELECT`
2. `WHERE`
3. `ORDER BY`、`LIMIT`
4. `INSERT`、`UPDATE`、`DELETE`
5. 聚合函数、`GROUP BY`、`HAVING`
6. `JOIN`
7. 子查询
8. 索引
9. 事务

## 4. SELECT 基础查询

查询所有图书：

```sql
SELECT *
FROM book;
```

查询指定字段：

```sql
SELECT id, isbn, title, price
FROM book;
```

给字段起别名：

```sql
SELECT
  isbn AS isbnCode,
  title AS bookTitle,
  price AS bookPrice
FROM book;
```

日常开发不建议总写 `SELECT *`，因为字段多时会增加传输量，也不利于读代码。

## 5. WHERE 条件查询

按主键查图书：

```sql
SELECT id, isbn, title, price
FROM book
WHERE id = 1;
```

按 ISBN 查图书：

```sql
SELECT id, isbn, title, price
FROM book
WHERE isbn = '978-7-000001-037';
```

查询价格大于 80 的图书：

```sql
SELECT id, title, price
FROM book
WHERE price > 80;
```

多个条件同时满足：

```sql
SELECT id, title, price, language
FROM book
WHERE price >= 60
  AND language = '中文';
```

多个条件满足任意一个：

```sql
SELECT id, title, language
FROM book
WHERE language = '英文'
   OR status = 'offline';
```

## 6. LIKE 模糊查询

查询书名中包含 Java 的书：

```sql
SELECT id, isbn, title
FROM book
WHERE title LIKE '%Java%';
```

查询以 SQL 开头的书：

```sql
SELECT id, isbn, title
FROM book
WHERE title LIKE 'SQL%';
```

注意：

```sql
LIKE '%Java%'
```

这种前面带 `%` 的模糊查询通常很难利用普通索引。数据量大以后要谨慎。

## 7. IN / BETWEEN / IS NULL

查询多个状态的馆藏副本：

```sql
SELECT id, copy_code, status
FROM book_copy
WHERE status IN ('available', 'borrowed', 'reserved');
```

查询价格在 50 到 100 之间的图书：

```sql
SELECT id, title, price
FROM book
WHERE price BETWEEN 50 AND 100;
```

查询没有封面地址的图书：

```sql
SELECT id, title, cover_url
FROM book
WHERE cover_url IS NULL;
```

判断 NULL 不能写：

```sql
WHERE cover_url = NULL
```

应该写：

```sql
WHERE cover_url IS NULL
```

## 8. ORDER BY 排序

按价格升序：

```sql
SELECT id, title, price
FROM book
ORDER BY price ASC;
```

按价格降序：

```sql
SELECT id, title, price
FROM book
ORDER BY price DESC;
```

先按状态排序，再按价格降序：

```sql
SELECT id, title, status, price
FROM book
ORDER BY status ASC, price DESC;
```

## 9. LIMIT 分页

查询前 10 本书：

```sql
SELECT id, title, price
FROM book
ORDER BY id ASC
LIMIT 10;
```

查询第 2 页，每页 10 条：

```sql
SELECT id, title, price
FROM book
ORDER BY id ASC
LIMIT 10 OFFSET 10;
```

MySQL 也支持：

```sql
SELECT id, title, price
FROM book
ORDER BY id ASC
LIMIT 10, 10;
```

分页一定建议配合 `ORDER BY`，否则每页数据顺序不稳定。

## 10. DISTINCT 去重

查询图书有哪些语言：

```sql
SELECT DISTINCT language
FROM book;
```

查询馆藏有哪些状态：

```sql
SELECT DISTINCT status
FROM book_copy;
```

## 11. INSERT 新增数据

新增一个出版社：

```sql
INSERT INTO publisher (publisher_code, publisher_name, country, city)
VALUES ('PUB_TEST', '测试出版社', '中国', '杭州');
```

新增一个作者：

```sql
INSERT INTO author (author_code, author_name, country, biography)
VALUES ('AUTH_TEST', '测试作者', '中国', '用于 SQL 学习的作者');
```

新增一本书：

```sql
INSERT INTO book (
  isbn, title, subtitle, category_id, publisher_id,
  publish_date, language, edition, price, pages, description
)
VALUES (
  '978-7-TEST-001', 'SQL 学习实战', '图书管理系统案例',
  7, 1, '2026-07-01', '中文', '1版', 69.00, 320,
  '用于练习 INSERT 的图书'
);
```

## 12. UPDATE 修改数据

修改图书价格：

```sql
UPDATE book
SET price = 79.00
WHERE isbn = '978-7-TEST-001';
```

下架某本书：

```sql
UPDATE book
SET status = 'offline'
WHERE isbn = '978-7-TEST-001';
```

非常重要：`UPDATE` 一定要带 `WHERE`。否则会更新整张表。

更新前建议先查：

```sql
SELECT id, isbn, title, price, status
FROM book
WHERE isbn = '978-7-TEST-001';
```

## 13. DELETE 删除数据

删除测试图书：

```sql
DELETE FROM book
WHERE isbn = '978-7-TEST-001';
```

危险写法：

```sql
DELETE FROM book;
```

这会清空整张图书表。新手练习时删除前一定先 `SELECT` 确认目标数据。

## 14. 聚合函数

统计图书数量：

```sql
SELECT COUNT(*) AS totalBooks
FROM book;
```

统计馆藏副本数量：

```sql
SELECT COUNT(*) AS totalCopies
FROM book_copy;
```

统计图书价格：

```sql
SELECT
  COUNT(*) AS totalBooks,
  AVG(price) AS avgPrice,
  MAX(price) AS maxPrice,
  MIN(price) AS minPrice
FROM book;
```

`COUNT(*)` 和 `COUNT(column)` 的区别：

- `COUNT(*)` 统计行数
- `COUNT(column)` 统计该字段不为 NULL 的行数

## 15. GROUP BY 分组

按图书状态统计：

```sql
SELECT
  status,
  COUNT(*) AS bookCount
FROM book
GROUP BY status;
```

按馆藏状态统计：

```sql
SELECT
  status,
  COUNT(*) AS copyCount
FROM book_copy
GROUP BY status;
```

按读者等级统计读者数量：

```sql
SELECT
  level_id,
  COUNT(*) AS readerCount
FROM reader
GROUP BY level_id;
```

分组查询时，`SELECT` 中通常只放：

1. `GROUP BY` 后面的字段
2. 聚合函数

## 16. HAVING 分组后过滤

查询馆藏副本数超过 2 本的图书：

```sql
SELECT
  book_id,
  COUNT(*) AS copyCount
FROM book_copy
GROUP BY book_id
HAVING COUNT(*) > 2;
```

`WHERE` 是分组前过滤，`HAVING` 是分组后过滤。

## 17. INNER JOIN

查询图书及分类名称：

```sql
SELECT
  b.id,
  b.title,
  c.category_name
FROM book b
JOIN book_category c
  ON b.category_id = c.id
ORDER BY b.id ASC
LIMIT 20;
```

查询图书、出版社、分类：

```sql
SELECT
  b.id,
  b.title,
  p.publisher_name,
  c.category_name
FROM book b
JOIN publisher p
  ON b.publisher_id = p.id
JOIN book_category c
  ON b.category_id = c.id
ORDER BY b.id ASC
LIMIT 20;
```

## 18. LEFT JOIN

查询所有图书及作者。即使某本书没有作者关系，也希望图书仍然出现：

```sql
SELECT
  b.id,
  b.title,
  a.author_name
FROM book b
LEFT JOIN book_author ba
  ON b.id = ba.book_id
LEFT JOIN author a
  ON ba.author_id = a.id
ORDER BY b.id ASC, ba.author_order ASC
LIMIT 50;
```

`LEFT JOIN` 的重点：

```text
左表数据全部保留，右表匹配不到时右表字段为 NULL。
```

## 19. 多对多查询

查询一本书的所有标签：

```sql
SELECT
  b.title,
  t.tag_name
FROM book b
JOIN book_tag_relation btr
  ON b.id = btr.book_id
JOIN book_tag t
  ON btr.tag_id = t.id
WHERE b.id = 1;
```

查询带有 `Java` 标签的图书：

```sql
SELECT
  b.id,
  b.title,
  t.tag_name
FROM book b
JOIN book_tag_relation btr
  ON b.id = btr.book_id
JOIN book_tag t
  ON btr.tag_id = t.id
WHERE t.tag_name = 'Java';
```

## 20. 借阅业务查询

查询正在借阅中的记录：

```sql
SELECT
  br.borrow_no,
  r.reader_no,
  r.name AS readerName,
  bc.copy_code,
  b.title,
  br.borrowed_at,
  br.due_at
FROM borrow_record br
JOIN reader r
  ON br.reader_id = r.id
JOIN book_copy bc
  ON br.book_copy_id = bc.id
JOIN book b
  ON bc.book_id = b.id
WHERE br.status IN ('borrowing', 'overdue')
ORDER BY br.due_at ASC;
```

查询逾期未还：

```sql
SELECT
  br.borrow_no,
  r.name AS readerName,
  b.title,
  br.due_at
FROM borrow_record br
JOIN reader r ON br.reader_id = r.id
JOIN book_copy bc ON br.book_copy_id = bc.id
JOIN book b ON bc.book_id = b.id
WHERE br.status = 'overdue'
ORDER BY br.due_at ASC;
```

## 21. 权限模块查询

查询管理员拥有的角色：

```sql
SELECT
  u.username,
  u.real_name,
  r.role_code,
  r.role_name
FROM admin_user u
JOIN admin_user_role ur
  ON u.id = ur.admin_user_id
JOIN role r
  ON ur.role_id = r.id
WHERE u.username = 'booker';
```

查询某个角色拥有的权限：

```sql
SELECT
  r.role_name,
  p.permission_code,
  p.permission_name,
  p.permission_type
FROM role r
JOIN role_permission rp
  ON r.id = rp.role_id
JOIN permission p
  ON rp.permission_id = p.id
WHERE r.role_code = 'borrow_admin'
ORDER BY p.sort_order ASC;
```

查询拥有 `book:create` 权限的管理员：

```sql
SELECT DISTINCT
  u.username,
  u.real_name
FROM admin_user u
JOIN admin_user_role ur
  ON u.id = ur.admin_user_id
JOIN role_permission rp
  ON ur.role_id = rp.role_id
JOIN permission p
  ON rp.permission_id = p.id
WHERE p.permission_code = 'book:create';
```

## 22. 子查询

查询价格高于平均价格的图书：

```sql
SELECT id, title, price
FROM book
WHERE price > (
  SELECT AVG(price)
  FROM book
);
```

查询有借阅记录的读者：

```sql
SELECT id, reader_no, name
FROM reader
WHERE id IN (
  SELECT DISTINCT reader_id
  FROM borrow_record
);
```

查询从未被借过的馆藏副本：

```sql
SELECT id, copy_code, status
FROM book_copy
WHERE id NOT IN (
  SELECT DISTINCT book_copy_id
  FROM borrow_record
);
```

## 23. 建表语法

以读者等级表为例：

```sql
CREATE TABLE reader_level (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '等级ID',
  level_code VARCHAR(32) NOT NULL COMMENT '等级编码',
  level_name VARCHAR(64) NOT NULL COMMENT '等级名称',
  max_borrow_count INT NOT NULL DEFAULT 5 COMMENT '最多可借数量',
  max_borrow_days INT NOT NULL DEFAULT 30 COMMENT '最长借阅天数',
  PRIMARY KEY (id),
  UNIQUE KEY uk_reader_level_code (level_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='读者等级表';
```

常见字段约束：

| 写法 | 含义 |
| --- | --- |
| `AUTO_INCREMENT` | 自增 |
| `NOT NULL` | 不能为空 |
| `DEFAULT` | 默认值 |
| `PRIMARY KEY` | 主键 |
| `UNIQUE KEY` | 唯一索引 |
| `FOREIGN KEY` | 外键 |
| `COMMENT` | 注释 |

## 24. ALTER TABLE

给图书表增加推荐等级字段：

```sql
ALTER TABLE book
ADD COLUMN recommend_level INT NOT NULL DEFAULT 0 COMMENT '推荐等级';
```

修改字段：

```sql
ALTER TABLE book
MODIFY COLUMN recommend_level INT NOT NULL DEFAULT 1 COMMENT '推荐等级';
```

删除字段：

```sql
ALTER TABLE book
DROP COLUMN recommend_level;
```

大表执行 `ALTER TABLE` 要谨慎，可能会锁表或执行很久。

## 25. 索引

查看图书表索引：

```sql
SHOW INDEX FROM book;
```

给书名创建普通索引：

```sql
CREATE INDEX idx_book_title_test
ON book (title);
```

删除索引：

```sql
DROP INDEX idx_book_title_test
ON book;
```

适合建立索引的字段：

- 经常用于 `WHERE`
- 经常用于 `JOIN ON`
- 经常用于 `ORDER BY`
- 区分度比较高

不适合盲目加索引：

- 数据量很小的表
- 经常更新但很少查询的字段
- 区分度很低的字段，例如只有几个固定状态值

## 26. 事务

模拟一次借书流程：

```sql
START TRANSACTION;

INSERT INTO borrow_record (
  borrow_no, reader_id, book_copy_id, borrowed_at, due_at, status, created_by
)
VALUES (
  'BR_TEST_001', 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 'borrowing', 1
);

UPDATE book_copy
SET status = 'borrowed'
WHERE id = 1;

COMMIT;
```

如果中间发现问题：

```sql
ROLLBACK;
```

事务适合保证一组操作要么全部成功，要么全部失败。借书、还书、罚款支付都很适合用事务。

## 27. SQL 执行顺序

SQL 书写顺序：

```sql
SELECT ...
FROM ...
WHERE ...
GROUP BY ...
HAVING ...
ORDER BY ...
LIMIT ...
```

大致执行顺序：

```text
FROM
WHERE
GROUP BY
HAVING
SELECT
ORDER BY
LIMIT
```

理解执行顺序后，就容易明白：

- 聚合条件为什么要写在 `HAVING`
- `WHERE` 为什么不能直接使用 `COUNT(*)`
- 分页前为什么最好先排序

## 28. 综合练习

基础查询：

1. 查询前 20 本图书的 `id`、`isbn`、`title`、`price`
2. 查询所有可借馆藏副本
3. 查询所有正常状态的读者
4. 查询价格在 50 到 100 之间的中文图书
5. 查询书名包含 `Java` 的图书

分组统计：

1. 按分类统计图书数量
2. 按出版社统计图书平均价格
3. 按馆藏状态统计副本数量
4. 查询借阅次数最多的前 10 本书
5. 查询罚款总金额最高的前 10 个读者

JOIN 练习：

1. 查询图书、分类、出版社
2. 查询图书、作者、标签
3. 查询读者当前正在借阅的图书
4. 查询每个管理员拥有的角色
5. 查询拥有某个权限的管理员

事务练习：

1. 写一个借书事务
2. 写一个还书事务
3. 写一个罚款支付事务
4. 故意执行错误 SQL，观察 `ROLLBACK` 效果

## 29. 常见错误

忘记 `WHERE`：

```sql
UPDATE book
SET status = 'offline';
```

这会把所有图书都下架。

NULL 判断错误：

```sql
WHERE cover_url = NULL
```

应该写：

```sql
WHERE cover_url IS NULL
```

字符串忘记引号：

```sql
WHERE title = Java 实战
```

应该写：

```sql
WHERE title = 'Java 实战 第1册'
```

## 30. 参考资料

本文档参考并重新组织了菜鸟教程中的 SQL / MySQL 资料结构：

- [菜鸟教程 SQL 教程](https://www.runoob.com/sql/sql-tutorial.html)
- [菜鸟教程 SQL SELECT 语句](https://www.runoob.com/sql/sql-select.html)
- [菜鸟教程 SQL WHERE 子句](https://www.runoob.com/sql/sql-where.html)
- [菜鸟教程 SQL INSERT INTO 语句](https://www.runoob.com/sql/sql-insert.html)
- [菜鸟教程 SQL UPDATE 语句](https://www.runoob.com/sql/sql-update.html)
- [菜鸟教程 SQL DELETE 语句](https://www.runoob.com/sql/sql-delete.html)
- [菜鸟教程 SQL LIKE 操作符](https://www.runoob.com/sql/sql-like.html)
- [菜鸟教程 SQL ORDER BY 关键字](https://www.runoob.com/sql/sql-orderby.html)
- [菜鸟教程 SQL JOIN](https://www.runoob.com/sql/sql-join.html)
- [菜鸟教程 SQL GROUP BY 语句](https://www.runoob.com/sql/sql-groupby.html)
- [菜鸟教程 SQL HAVING 子句](https://www.runoob.com/sql/sql-having.html)
- [菜鸟教程 MySQL 教程](https://www.runoob.com/mysql/mysql-tutorial.html)
