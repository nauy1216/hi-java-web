-- 图书管理系统初始化数据脚本。
-- 执行前请先执行：
--   learn-docs/sql/01-create-library-system.sql
-- 使用方式：
--   mysql -uroot -p < learn-docs/sql/02-init-library-system-data.sql

USE library_system;

-- 基础分类。
INSERT INTO book_category (id, parent_id, category_code, category_name, sort_order) VALUES
  (1, NULL, 'CAT_COMPUTER', '计算机', 10),
  (2, NULL, 'CAT_LITERATURE', '文学', 20),
  (3, NULL, 'CAT_HISTORY', '历史', 30),
  (4, NULL, 'CAT_ECONOMY', '经济管理', 40),
  (5, NULL, 'CAT_SCIENCE', '自然科学', 50);

INSERT INTO book_category (id, parent_id, category_code, category_name, sort_order) VALUES
  (6, 1, 'CAT_JAVA', 'Java 编程', 11),
  (7, 1, 'CAT_DATABASE', '数据库', 12),
  (8, 1, 'CAT_WEB', 'Web 开发', 13),
  (9, 2, 'CAT_NOVEL', '小说', 21),
  (10, 2, 'CAT_POETRY', '诗歌', 22),
  (11, 3, 'CAT_CHINA_HISTORY', '中国史', 31),
  (12, 3, 'CAT_WORLD_HISTORY', '世界史', 32),
  (13, 4, 'CAT_MANAGEMENT', '管理学', 41),
  (14, 4, 'CAT_FINANCE', '金融', 42),
  (15, 5, 'CAT_MATH', '数学', 51);

-- 出版社。
INSERT INTO publisher (id, publisher_code, publisher_name, country, city, website) VALUES
  (1, 'PUB_RM', '人民邮电出版社', '中国', '北京', 'https://www.ptpress.com.cn'),
  (2, 'PUB_QH', '清华大学出版社', '中国', '北京', 'https://www.tup.tsinghua.edu.cn'),
  (3, 'PUB_JX', '机械工业出版社', '中国', '北京', 'https://www.cmpbook.com'),
  (4, 'PUB_DZ', '电子工业出版社', '中国', '北京', 'https://www.phei.com.cn'),
  (5, 'PUB_ZX', '中信出版社', '中国', '北京', 'https://www.citicpub.com'),
  (6, 'PUB_SW', '商务印书馆', '中国', '北京', NULL),
  (7, 'PUB_YL', '译林出版社', '中国', '南京', NULL),
  (8, 'PUB_SHWY', '上海文艺出版社', '中国', '上海', NULL),
  (9, 'PUB_BJDX', '北京大学出版社', '中国', '北京', 'https://www.pup.cn'),
  (10, 'PUB_ZHRM', '中国人民大学出版社', '中国', '北京', NULL),
  (11, 'PUB_OREILLY', 'OReilly Media', '美国', 'Sebastopol', 'https://www.oreilly.com'),
  (12, 'PUB_MANNING', 'Manning Publications', '美国', 'Shelter Island', 'https://www.manning.com');

-- 作者。
INSERT INTO author (id, author_code, author_name, country, biography) VALUES
  (1, 'AUTH_001', 'Joshua Bloch', '美国', 'Java 领域经典作者。'),
  (2, 'AUTH_002', 'Martin Fowler', '英国', '软件设计与重构领域作者。'),
  (3, 'AUTH_003', 'Robert C. Martin', '美国', '软件工程与代码整洁实践作者。'),
  (4, 'AUTH_004', 'Brian Goetz', '美国', 'Java 并发领域作者。'),
  (5, 'AUTH_005', '周志明', '中国', 'Java 虚拟机与架构领域作者。'),
  (6, 'AUTH_006', '高性能 MySQL 作者组', '美国', '数据库性能优化方向作者组。'),
  (7, 'AUTH_007', '鲁迅', '中国', '中国现代文学作家。'),
  (8, 'AUTH_008', '老舍', '中国', '中国现代文学作家。'),
  (9, 'AUTH_009', '钱钟书', '中国', '中国现代文学作家。'),
  (10, 'AUTH_010', '余华', '中国', '当代小说作家。'),
  (11, 'AUTH_011', '王小波', '中国', '当代文学作家。'),
  (12, 'AUTH_012', '司马迁', '中国', '史学家。'),
  (13, 'AUTH_013', '黄仁宇', '中国', '历史学者。'),
  (14, 'AUTH_014', '彼得·德鲁克', '美国', '管理学作者。'),
  (15, 'AUTH_015', '曼昆', '美国', '经济学作者。'),
  (16, 'AUTH_016', '吴军', '中国', '科技与商业作者。'),
  (17, 'AUTH_017', '刘慈欣', '中国', '科幻小说作家。'),
  (18, 'AUTH_018', '东野圭吾', '日本', '推理小说作家。'),
  (19, 'AUTH_019', '村上春树', '日本', '小说家。'),
  (20, 'AUTH_020', 'J.K. Rowling', '英国', '小说家。'),
  (21, 'AUTH_021', 'Donald Knuth', '美国', '计算机科学家。'),
  (22, 'AUTH_022', 'Andrew S. Tanenbaum', '荷兰', '计算机系统作者。'),
  (23, 'AUTH_023', 'Abraham Silberschatz', '美国', '数据库与操作系统作者。'),
  (24, 'AUTH_024', 'Erich Gamma', '瑞士', '设计模式作者之一。'),
  (25, 'AUTH_025', '李航', '中国', '机器学习作者。'),
  (26, 'AUTH_026', 'Ian Goodfellow', '美国', '深度学习作者。'),
  (27, 'AUTH_027', '陈皓', '中国', '技术文章作者。'),
  (28, 'AUTH_028', '侯捷', '中国', 'C++ 技术作者。'),
  (29, 'AUTH_029', 'Walter Isaacson', '美国', '传记作者。'),
  (30, 'AUTH_030', 'Yuval Noah Harari', '以色列', '历史与未来学作者。'),
  (31, 'AUTH_031', '王国维', '中国', '文学与史学作者。'),
  (32, 'AUTH_032', '费孝通', '中国', '社会学作者。'),
  (33, 'AUTH_033', '钱穆', '中国', '历史学者。'),
  (34, 'AUTH_034', 'Stephen Hawking', '英国', '物理学作者。'),
  (35, 'AUTH_035', 'Richard Feynman', '美国', '物理学作者。'),
  (36, 'AUTH_036', 'George Orwell', '英国', '小说家。'),
  (37, 'AUTH_037', '卡夫卡', '奥地利', '小说家。'),
  (38, 'AUTH_038', '加西亚·马尔克斯', '哥伦比亚', '小说家。'),
  (39, 'AUTH_039', 'Dan Brown', '美国', '小说家。'),
  (40, 'AUTH_040', 'Stephen King', '美国', '小说家。');

-- 标签。
INSERT INTO book_tag (id, tag_code, tag_name) VALUES
  (1, 'TAG_JAVA', 'Java'),
  (2, 'TAG_SQL', 'SQL'),
  (3, 'TAG_DATABASE', '数据库'),
  (4, 'TAG_WEB', 'Web'),
  (5, 'TAG_ARCH', '架构'),
  (6, 'TAG_CLASSIC', '经典'),
  (7, 'TAG_BEGINNER', '入门'),
  (8, 'TAG_ADVANCED', '进阶'),
  (9, 'TAG_NOVEL', '小说'),
  (10, 'TAG_HISTORY', '历史'),
  (11, 'TAG_MANAGEMENT', '管理'),
  (12, 'TAG_FINANCE', '金融'),
  (13, 'TAG_ALGORITHM', '算法'),
  (14, 'TAG_AI', '人工智能'),
  (15, 'TAG_POETRY', '诗歌'),
  (16, 'TAG_BIOGRAPHY', '传记'),
  (17, 'TAG_SCIENCE', '科学'),
  (18, 'TAG_DESIGN', '设计'),
  (19, 'TAG_OPERATION', '运维'),
  (20, 'TAG_PRODUCT', '产品'),
  (21, 'TAG_CAREER', '职业发展'),
  (22, 'TAG_TRANSLATION', '译作'),
  (23, 'TAG_HOT', '热门'),
  (24, 'TAG_NEW', '新书');

-- 馆区和书架。
INSERT INTO library_area (id, area_code, area_name, floor_no, description) VALUES
  (1, 'AREA_A', '一楼综合借阅区', 1, '综合类图书和新书展示'),
  (2, 'AREA_B', '二楼计算机区', 2, '计算机、互联网、数据库相关图书'),
  (3, 'AREA_C', '三楼文学历史区', 3, '文学、历史、社科类图书'),
  (4, 'AREA_D', '四楼经济管理区', 4, '经济、管理、金融类图书');

INSERT INTO bookshelf (id, area_id, shelf_code, shelf_name, row_no, column_no) VALUES
  (1, 1, 'A-01', '综合一架', 1, 1),
  (2, 1, 'A-02', '综合二架', 1, 2),
  (3, 1, 'A-03', '新书一架', 1, 3),
  (4, 1, 'A-04', '新书二架', 1, 4),
  (5, 1, 'A-05', '热门一架', 2, 1),
  (6, 1, 'A-06', '热门二架', 2, 2),
  (7, 2, 'B-01', 'Java 一架', 1, 1),
  (8, 2, 'B-02', 'Java 二架', 1, 2),
  (9, 2, 'B-03', '数据库一架', 1, 3),
  (10, 2, 'B-04', 'Web 一架', 1, 4),
  (11, 2, 'B-05', '架构一架', 2, 1),
  (12, 2, 'B-06', '算法一架', 2, 2),
  (13, 3, 'C-01', '小说一架', 1, 1),
  (14, 3, 'C-02', '小说二架', 1, 2),
  (15, 3, 'C-03', '中国史一架', 1, 3),
  (16, 3, 'C-04', '世界史一架', 1, 4),
  (17, 3, 'C-05', '诗歌一架', 2, 1),
  (18, 3, 'C-06', '社科一架', 2, 2),
  (19, 4, 'D-01', '管理一架', 1, 1),
  (20, 4, 'D-02', '管理二架', 1, 2),
  (21, 4, 'D-03', '金融一架', 1, 3),
  (22, 4, 'D-04', '经济一架', 1, 4),
  (23, 4, 'D-05', '商业一架', 2, 1),
  (24, 4, 'D-06', '职业一架', 2, 2);

-- 读者等级。
INSERT INTO reader_level (id, level_code, level_name, max_borrow_count, max_borrow_days, max_renew_count, overdue_fine_per_day) VALUES
  (1, 'NORMAL', '普通读者', 5, 30, 1, 0.50),
  (2, 'SILVER', '银卡读者', 8, 45, 2, 0.40),
  (3, 'GOLD', '金卡读者', 12, 60, 3, 0.30),
  (4, 'STUDENT', '学生读者', 10, 45, 2, 0.20);

-- 管理员、角色、权限。
INSERT INTO admin_user (id, username, real_name, password_hash, phone, email, status, last_login_at) VALUES
  (1, 'admin', '系统管理员', 'demo-password-hash', '13600000001', 'admin@library.local', 'enabled', '2026-07-20 09:00:00'),
  (2, 'booker', '图书管理员', 'demo-password-hash', '13600000002', 'booker@library.local', 'enabled', '2026-07-21 10:00:00'),
  (3, 'borrower', '借阅管理员', 'demo-password-hash', '13600000003', 'borrower@library.local', 'enabled', '2026-07-22 11:00:00'),
  (4, 'reader_mgr', '读者管理员', 'demo-password-hash', '13600000004', 'reader@library.local', 'enabled', '2026-07-23 12:00:00'),
  (5, 'finance_mgr', '财务管理员', 'demo-password-hash', '13600000005', 'finance@library.local', 'enabled', '2026-07-24 13:00:00'),
  (6, 'auditor', '审计管理员', 'demo-password-hash', '13600000006', 'audit@library.local', 'enabled', '2026-07-25 14:00:00');

INSERT INTO role (id, role_code, role_name, description) VALUES
  (1, 'super_admin', '超级管理员', '拥有全部权限'),
  (2, 'book_admin', '图书管理员', '维护图书、作者、出版社、馆藏副本'),
  (3, 'borrow_admin', '借阅管理员', '办理借阅、归还、续借、预约'),
  (4, 'reader_admin', '读者管理员', '维护读者信息和读者等级'),
  (5, 'finance_admin', '财务管理员', '处理罚款和支付'),
  (6, 'audit_admin', '审计管理员', '查看系统日志和统计报表');

INSERT INTO admin_user_role (admin_user_id, role_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3),
  (4, 4),
  (5, 5),
  (6, 6),
  (2, 3),
  (6, 5);

INSERT INTO permission (id, parent_id, permission_code, permission_name, permission_type, path, method, sort_order) VALUES
  (1, NULL, 'book', '图书管理', 'menu', '/books', NULL, 10),
  (2, NULL, 'copy', '馆藏管理', 'menu', '/book-copies', NULL, 20),
  (3, NULL, 'reader', '读者管理', 'menu', '/readers', NULL, 30),
  (4, NULL, 'borrow', '借阅管理', 'menu', '/borrows', NULL, 40),
  (5, NULL, 'reservation', '预约管理', 'menu', '/reservations', NULL, 50),
  (6, NULL, 'fine', '罚款支付', 'menu', '/fines', NULL, 60),
  (7, NULL, 'system', '系统管理', 'menu', '/system', NULL, 70),
  (8, NULL, 'report', '统计报表', 'menu', '/reports', NULL, 80),
  (9, NULL, 'log', '操作日志', 'menu', '/logs', NULL, 90);

INSERT INTO permission (id, parent_id, permission_code, permission_name, permission_type, path, method, sort_order) VALUES
  (10, 1, 'book:view', '查看图书', 'api', '/api/books', 'GET', 11),
  (11, 1, 'book:create', '新增图书', 'api', '/api/books', 'POST', 12),
  (12, 1, 'book:update', '修改图书', 'api', '/api/books/{id}', 'PUT', 13),
  (13, 1, 'book:delete', '删除图书', 'api', '/api/books/{id}', 'DELETE', 14),
  (14, 2, 'book_copy:view', '查看馆藏', 'api', '/api/book-copies', 'GET', 21),
  (15, 2, 'book_copy:create', '新增馆藏', 'api', '/api/book-copies', 'POST', 22),
  (16, 2, 'book_copy:update', '修改馆藏', 'api', '/api/book-copies/{id}', 'PUT', 23),
  (17, 2, 'book_copy:offline', '下架馆藏', 'button', '/book-copies/offline', NULL, 24),
  (18, 3, 'reader:view', '查看读者', 'api', '/api/readers', 'GET', 31),
  (19, 3, 'reader:create', '新增读者', 'api', '/api/readers', 'POST', 32),
  (20, 3, 'reader:update', '修改读者', 'api', '/api/readers/{id}', 'PUT', 33),
  (21, 3, 'reader:disable', '禁用读者', 'button', '/readers/disable', NULL, 34),
  (22, 4, 'borrow:view', '查看借阅', 'api', '/api/borrows', 'GET', 41),
  (23, 4, 'borrow:create', '办理借出', 'api', '/api/borrows', 'POST', 42),
  (24, 4, 'borrow:return', '办理归还', 'button', '/borrows/return', NULL, 43),
  (25, 4, 'borrow:renew', '办理续借', 'button', '/borrows/renew', NULL, 44),
  (26, 5, 'reservation:view', '查看预约', 'api', '/api/reservations', 'GET', 51),
  (27, 5, 'reservation:cancel', '取消预约', 'button', '/reservations/cancel', NULL, 52),
  (28, 6, 'fine:view', '查看罚款', 'api', '/api/fines', 'GET', 61),
  (29, 6, 'fine:create', '创建罚款', 'api', '/api/fines', 'POST', 62),
  (30, 6, 'fine:pay', '罚款收款', 'button', '/fines/pay', NULL, 63),
  (31, 7, 'system:user:view', '查看管理员', 'api', '/api/admin-users', 'GET', 71),
  (32, 7, 'system:user:create', '新增管理员', 'api', '/api/admin-users', 'POST', 72),
  (33, 7, 'system:user:update', '修改管理员', 'api', '/api/admin-users/{id}', 'PUT', 73),
  (34, 7, 'system:user:disable', '禁用管理员', 'button', '/admin-users/disable', NULL, 74),
  (35, 7, 'system:role:view', '查看角色', 'api', '/api/roles', 'GET', 75),
  (36, 7, 'system:role:create', '新增角色', 'api', '/api/roles', 'POST', 76),
  (37, 7, 'system:role:update', '修改角色', 'api', '/api/roles/{id}', 'PUT', 77),
  (38, 7, 'system:role:permission', '分配权限', 'button', '/roles/permissions', NULL, 78),
  (39, 8, 'report:view', '查看报表', 'api', '/api/reports', 'GET', 81),
  (40, 9, 'system:log:view', '查看日志', 'api', '/api/logs', 'GET', 91);

-- 超级管理员拥有全部权限。
INSERT INTO role_permission (role_id, permission_id)
SELECT 1, id FROM permission;

-- 其他角色分配常用权限。
INSERT INTO role_permission (role_id, permission_id)
SELECT 2, id FROM permission WHERE permission_code IN
  ('book', 'copy', 'book:view', 'book:create', 'book:update', 'book:delete',
   'book_copy:view', 'book_copy:create', 'book_copy:update', 'book_copy:offline');

INSERT INTO role_permission (role_id, permission_id)
SELECT 3, id FROM permission WHERE permission_code IN
  ('borrow', 'reservation', 'borrow:view', 'borrow:create', 'borrow:return', 'borrow:renew',
   'reservation:view', 'reservation:cancel', 'book:view', 'book_copy:view', 'reader:view');

INSERT INTO role_permission (role_id, permission_id)
SELECT 4, id FROM permission WHERE permission_code IN
  ('reader', 'reader:view', 'reader:create', 'reader:update', 'reader:disable');

INSERT INTO role_permission (role_id, permission_id)
SELECT 5, id FROM permission WHERE permission_code IN
  ('fine', 'fine:view', 'fine:create', 'fine:pay', 'reader:view', 'borrow:view');

INSERT INTO role_permission (role_id, permission_id)
SELECT 6, id FROM permission WHERE permission_code IN
  ('report', 'log', 'report:view', 'system:log:view', 'book:view', 'reader:view', 'borrow:view', 'fine:view');

-- 下面使用普通 INSERT ... SELECT 批量造数据。
-- 不使用存储过程和 DELIMITER，方便 DBeaver、DataGrip 等图形客户端直接执行。

DROP TEMPORARY TABLE IF EXISTS tmp_seq_300;

CREATE TEMPORARY TABLE tmp_seq_300 (
  n INT NOT NULL PRIMARY KEY
) ENGINE=MEMORY;

INSERT INTO tmp_seq_300 (n)
SELECT ones.d + tens.d * 10 + hundreds.d * 100 + 1 AS n
FROM
  (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
   UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) ones
JOIN
  (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
   UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) tens
JOIN
  (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2) hundreds
WHERE ones.d + tens.d * 10 + hundreds.d * 100 + 1 <= 300
ORDER BY n;

INSERT INTO book (
  isbn, title, subtitle, category_id, publisher_id, publish_date,
  language, edition, price, pages, description, cover_url, status
)
SELECT
  CONCAT('978-7-', LPAD(n, 6, '0'), '-', LPAD(MOD(n * 37, 1000), 3, '0')),
  CONCAT(
    ELT(MOD(n, 10) + 1, 'Java 实战', 'SQL 入门', '数据库系统', 'Web 开发', '软件架构',
       '中国历史', '世界文学', '管理思维', '金融基础', '科学简史'),
    ' 第', n, '册'
  ),
  CONCAT('图书管理系统学习样例 ', n),
  CASE
    WHEN MOD(n, 10) IN (0, 1, 2, 3, 4) THEN 6 + MOD(n, 3)
    WHEN MOD(n, 10) IN (5, 6) THEN 9 + MOD(n, 2)
    WHEN MOD(n, 10) = 7 THEN 11 + MOD(n, 2)
    WHEN MOD(n, 10) = 8 THEN 13 + MOD(n, 2)
    ELSE 15
  END,
  MOD(n - 1, 12) + 1,
  DATE_ADD('2015-01-01', INTERVAL MOD(n * 47, 3600) DAY),
  IF(MOD(n, 8) = 0, '英文', '中文'),
  CONCAT(MOD(n, 4) + 1, '版'),
  30.00 + MOD(n * 7, 120),
  120 + MOD(n * 19, 700),
  CONCAT('这是第 ', n, ' 本初始化图书，用于练习查询、分组、排序、JOIN 和分页。'),
  CONCAT('https://example.com/covers/book-', n, '.jpg'),
  IF(MOD(n, 29) = 0, 'offline', 'published')
FROM tmp_seq_300
WHERE n <= 120
ORDER BY n;

INSERT INTO book_author (book_id, author_id, author_order)
SELECT n, MOD(n - 1, 40) + 1, 1
FROM tmp_seq_300
WHERE n <= 120;

INSERT INTO book_author (book_id, author_id, author_order)
SELECT n, MOD(n + 11, 40) + 1, 2
FROM tmp_seq_300
WHERE n <= 120
  AND MOD(n, 4) = 0;

INSERT INTO book_tag_relation (book_id, tag_id)
SELECT n, MOD(n - 1, 24) + 1
FROM tmp_seq_300
WHERE n <= 120;

INSERT INTO book_tag_relation (book_id, tag_id)
SELECT n, MOD(n + 5, 24) + 1
FROM tmp_seq_300
WHERE n <= 120
  AND MOD(n + 5, 24) + 1 <> MOD(n - 1, 24) + 1;

INSERT INTO book_copy (
  book_id, copy_code, bookshelf_id, status, purchase_date, purchase_price, remark
)
SELECT
  MOD(n - 1, 120) + 1,
  CONCAT('BC', LPAD(n, 6, '0')),
  MOD(n - 1, 24) + 1,
  CASE
    WHEN MOD(n, 41) = 0 THEN 'lost'
    WHEN MOD(n, 37) = 0 THEN 'damaged'
    WHEN MOD(n, 31) = 0 THEN 'offline'
    WHEN MOD(n, 7) = 0 THEN 'borrowed'
    WHEN MOD(n, 13) = 0 THEN 'reserved'
    ELSE 'available'
  END,
  DATE_ADD('2020-01-01', INTERVAL MOD(n * 11, 1800) DAY),
  20.00 + MOD(n * 5, 100),
  CASE
    WHEN MOD(n, 41) = 0 THEN '初始化状态：lost'
    WHEN MOD(n, 37) = 0 THEN '初始化状态：damaged'
    WHEN MOD(n, 31) = 0 THEN '初始化状态：offline'
    WHEN MOD(n, 7) = 0 THEN '初始化状态：borrowed'
    WHEN MOD(n, 13) = 0 THEN '初始化状态：reserved'
    ELSE NULL
  END
FROM tmp_seq_300
WHERE n <= 300
ORDER BY n;

INSERT INTO reader (
  reader_no, name, gender, phone, email, id_card_no,
  level_id, status, registered_at, expired_at
)
SELECT
  CONCAT('R2026', LPAD(n, 5, '0')),
  CONCAT(
    ELT(MOD(n, 20) + 1, '张', '王', '李', '赵', '刘', '陈', '杨', '黄', '周', '吴',
       '徐', '孙', '胡', '朱', '高', '林', '何', '郭', '马', '罗'),
    ELT(MOD(n * 3, 20) + 1, '一', '二', '三', '四', '五', '六', '七', '八', '九', '十',
       '安', '明', '华', '晨', '雨', '欣', '宁', '远', '然', '峰')
  ),
  IF(MOD(n, 2) = 0, 'female', 'male'),
  CONCAT('137', LPAD(n, 8, '0')),
  CONCAT('reader', n, '@library.local'),
  CONCAT('ID', LPAD(n, 16, '0')),
  MOD(n - 1, 4) + 1,
  CASE
    WHEN MOD(n, 23) = 0 THEN 'disabled'
    WHEN MOD(n, 19) = 0 THEN 'expired'
    ELSE 'active'
  END,
  DATE_ADD('2024-01-01', INTERVAL MOD(n * 9, 800) DAY),
  DATE_ADD('2027-01-01', INTERVAL MOD(n * 13, 400) DAY)
FROM tmp_seq_300
WHERE n <= 100
ORDER BY n;

INSERT INTO borrow_record (
  borrow_no, reader_id, book_copy_id, borrowed_at, due_at, returned_at,
  renew_count, status, created_by, returned_by
)
SELECT
  CONCAT('BR2026', LPAD(n, 6, '0')),
  MOD(n - 1, 100) + 1,
  MOD(n - 1, 300) + 1,
  DATE_ADD('2026-01-01 09:00:00', INTERVAL n DAY),
  DATE_ADD(DATE_ADD('2026-01-01 09:00:00', INTERVAL n DAY), INTERVAL 30 DAY),
  IF(
    CASE
      WHEN MOD(n, 29) = 0 THEN 'lost'
      WHEN MOD(n, 10) = 0 THEN 'overdue'
      WHEN MOD(n, 7) = 0 THEN 'borrowing'
      ELSE 'returned'
    END = 'returned',
    DATE_ADD(DATE_ADD('2026-01-01 09:00:00', INTERVAL n DAY), INTERVAL (10 + MOD(n, 25)) DAY),
    NULL
  ),
  MOD(n, 3),
  CASE
    WHEN MOD(n, 29) = 0 THEN 'lost'
    WHEN MOD(n, 10) = 0 THEN 'overdue'
    WHEN MOD(n, 7) = 0 THEN 'borrowing'
    ELSE 'returned'
  END,
  MOD(n - 1, 6) + 1,
  IF(
    CASE
      WHEN MOD(n, 29) = 0 THEN 'lost'
      WHEN MOD(n, 10) = 0 THEN 'overdue'
      WHEN MOD(n, 7) = 0 THEN 'borrowing'
      ELSE 'returned'
    END = 'returned',
    MOD(n, 6) + 1,
    NULL
  )
FROM tmp_seq_300
WHERE n <= 260
ORDER BY n;

INSERT INTO reservation (
  reservation_no, reader_id, book_id, status, reserved_at, expired_at, cancelled_at
)
SELECT
  CONCAT('RS2026', LPAD(n, 6, '0')),
  MOD(n * 3, 100) + 1,
  MOD(n * 5, 120) + 1,
  CASE
    WHEN MOD(n, 11) = 0 THEN 'expired'
    WHEN MOD(n, 7) = 0 THEN 'cancelled'
    WHEN MOD(n, 5) = 0 THEN 'fulfilled'
    ELSE 'waiting'
  END,
  DATE_ADD('2026-03-01 10:00:00', INTERVAL n DAY),
  DATE_ADD(DATE_ADD('2026-03-01 10:00:00', INTERVAL n DAY), INTERVAL 7 DAY),
  IF(MOD(n, 7) = 0 AND MOD(n, 11) <> 0, DATE_ADD(DATE_ADD('2026-03-01 10:00:00', INTERVAL n DAY), INTERVAL 2 DAY), NULL)
FROM tmp_seq_300
WHERE n <= 60
ORDER BY n;

INSERT INTO fine_record (
  fine_no, borrow_record_id, reader_id, fine_type, amount, paid_amount, status, reason
)
SELECT
  CONCAT('FN2026', LPAD(s.n, 6, '0')),
  br.id,
  br.reader_id,
  IF(MOD(s.n, 9) = 0, 'damaged', IF(MOD(s.n, 7) = 0, 'lost', 'overdue')),
  5.00 + MOD(s.n * 3, 80),
  CASE
    WHEN MOD(s.n, 4) = 0 THEN 5.00 + MOD(s.n * 3, 80)
    WHEN MOD(s.n, 5) = 0 THEN (5.00 + MOD(s.n * 3, 80)) / 2
    ELSE 0.00
  END,
  CASE
    WHEN MOD(s.n, 4) = 0 THEN 'paid'
    WHEN MOD(s.n, 5) = 0 THEN 'partial'
    ELSE 'unpaid'
  END,
  CONCAT('初始化罚款记录 ', s.n)
FROM tmp_seq_300 s
JOIN borrow_record br
  ON br.id = s.n * 5
WHERE s.n <= 45
ORDER BY s.n;

INSERT INTO payment_record (
  payment_no, fine_record_id, reader_id, amount, payment_method, paid_at, status, created_by
)
SELECT
  CONCAT('PAY2026', LPAD(fr.id, 6, '0')),
  fr.id,
  fr.reader_id,
  fr.paid_amount,
  ELT(MOD(fr.id, 4) + 1, 'cash', 'alipay', 'wechat', 'card'),
  DATE_ADD('2026-06-01 14:00:00', INTERVAL fr.id DAY),
  'success',
  MOD(fr.id - 1, 6) + 1
FROM fine_record fr
WHERE fr.status IN ('paid', 'partial')
ORDER BY fr.id;

INSERT INTO operation_log (
  admin_user_id, module_name, operation_type, operation_desc, request_path, request_method, ip_address, created_at
)
SELECT
  MOD(n - 1, 6) + 1,
  ELT(MOD(n, 7) + 1, '图书管理', '馆藏管理', '读者管理', '借阅管理', '预约管理', '罚款支付', '系统管理'),
  ELT(MOD(n, 5) + 1, 'CREATE', 'UPDATE', 'DELETE', 'QUERY', 'EXPORT'),
  CONCAT('初始化操作日志 ', n),
  CONCAT('/api/demo/', n),
  ELT(MOD(n, 4) + 1, 'GET', 'POST', 'PUT', 'DELETE'),
  CONCAT('192.168.1.', MOD(n, 200) + 1),
  DATE_ADD('2026-07-01 08:00:00', INTERVAL n HOUR)
FROM tmp_seq_300
WHERE n <= 120
ORDER BY n;

DROP TEMPORARY TABLE IF EXISTS tmp_seq_300;

-- 查看初始化结果。
SELECT 'book_category' AS table_name, COUNT(*) AS row_count FROM book_category
UNION ALL SELECT 'publisher', COUNT(*) FROM publisher
UNION ALL SELECT 'author', COUNT(*) FROM author
UNION ALL SELECT 'book', COUNT(*) FROM book
UNION ALL SELECT 'book_copy', COUNT(*) FROM book_copy
UNION ALL SELECT 'reader', COUNT(*) FROM reader
UNION ALL SELECT 'admin_user', COUNT(*) FROM admin_user
UNION ALL SELECT 'role', COUNT(*) FROM role
UNION ALL SELECT 'permission', COUNT(*) FROM permission
UNION ALL SELECT 'borrow_record', COUNT(*) FROM borrow_record
UNION ALL SELECT 'reservation', COUNT(*) FROM reservation
UNION ALL SELECT 'fine_record', COUNT(*) FROM fine_record
UNION ALL SELECT 'payment_record', COUNT(*) FROM payment_record
UNION ALL SELECT 'operation_log', COUNT(*) FROM operation_log;
