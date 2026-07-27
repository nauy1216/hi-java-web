-- 图书管理系统建库建表脚本。
-- 适用环境：MySQL 5.6+
-- 使用方式：
--   mysql -uroot -p < learn-docs/sql/01-create-library-system.sql

DROP DATABASE IF EXISTS library_system;

CREATE DATABASE library_system
  DEFAULT CHARACTER SET utf8
  COLLATE utf8_general_ci;

USE library_system;

-- 图书分类表：支持父子分类，适合练习自关联查询。
CREATE TABLE book_category (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  parent_id BIGINT UNSIGNED DEFAULT NULL COMMENT '父分类ID',
  category_code VARCHAR(32) NOT NULL COMMENT '分类编码',
  category_name VARCHAR(64) NOT NULL COMMENT '分类名称',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_book_category_code (category_code),
  KEY idx_book_category_parent_id (parent_id),
  CONSTRAINT fk_book_category_parent FOREIGN KEY (parent_id) REFERENCES book_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书分类表';

-- 出版社表。
CREATE TABLE publisher (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '出版社ID',
  publisher_code VARCHAR(32) NOT NULL COMMENT '出版社编码',
  publisher_name VARCHAR(128) NOT NULL COMMENT '出版社名称',
  country VARCHAR(64) DEFAULT NULL COMMENT '国家',
  city VARCHAR(64) DEFAULT NULL COMMENT '城市',
  website VARCHAR(255) DEFAULT NULL COMMENT '官网',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_publisher_code (publisher_code),
  KEY idx_publisher_name (publisher_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='出版社表';

-- 作者表。
CREATE TABLE author (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '作者ID',
  author_code VARCHAR(32) NOT NULL COMMENT '作者编码',
  author_name VARCHAR(128) NOT NULL COMMENT '作者姓名',
  country VARCHAR(64) DEFAULT NULL COMMENT '国家',
  biography TEXT COMMENT '作者简介',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_author_code (author_code),
  KEY idx_author_name (author_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='作者表';

-- 图书主表：一本书的书目信息，不代表实体馆藏。
CREATE TABLE book (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '图书ID',
  isbn VARCHAR(32) NOT NULL COMMENT 'ISBN',
  title VARCHAR(255) NOT NULL COMMENT '书名',
  subtitle VARCHAR(255) DEFAULT NULL COMMENT '副标题',
  category_id BIGINT UNSIGNED NOT NULL COMMENT '分类ID',
  publisher_id BIGINT UNSIGNED NOT NULL COMMENT '出版社ID',
  publish_date DATE DEFAULT NULL COMMENT '出版日期',
  language VARCHAR(32) NOT NULL DEFAULT '中文' COMMENT '语言',
  edition VARCHAR(32) DEFAULT NULL COMMENT '版次',
  price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '定价',
  pages INT UNSIGNED DEFAULT NULL COMMENT '页数',
  description TEXT COMMENT '简介',
  cover_url VARCHAR(500) DEFAULT NULL COMMENT '封面地址',
  status VARCHAR(20) NOT NULL DEFAULT 'published' COMMENT '状态：published/offline',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_book_isbn (isbn),
  KEY idx_book_title (title),
  KEY idx_book_category_id (category_id),
  KEY idx_book_publisher_id (publisher_id),
  CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES book_category (id),
  CONSTRAINT fk_book_publisher FOREIGN KEY (publisher_id) REFERENCES publisher (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书主表';

-- 图书作者关系表：一本书可以有多个作者，一个作者也可以写多本书。
CREATE TABLE book_author (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关系ID',
  book_id BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
  author_id BIGINT UNSIGNED NOT NULL COMMENT '作者ID',
  author_order INT NOT NULL DEFAULT 1 COMMENT '作者顺序',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_book_author (book_id, author_id),
  KEY idx_book_author_author_id (author_id),
  CONSTRAINT fk_book_author_book FOREIGN KEY (book_id) REFERENCES book (id),
  CONSTRAINT fk_book_author_author FOREIGN KEY (author_id) REFERENCES author (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书作者关系表';

-- 图书标签表。
CREATE TABLE book_tag (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  tag_code VARCHAR(32) NOT NULL COMMENT '标签编码',
  tag_name VARCHAR(64) NOT NULL COMMENT '标签名称',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_book_tag_code (tag_code),
  UNIQUE KEY uk_book_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书标签表';

-- 图书标签关系表。
CREATE TABLE book_tag_relation (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关系ID',
  book_id BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
  tag_id BIGINT UNSIGNED NOT NULL COMMENT '标签ID',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_book_tag_relation (book_id, tag_id),
  KEY idx_book_tag_relation_tag_id (tag_id),
  CONSTRAINT fk_book_tag_relation_book FOREIGN KEY (book_id) REFERENCES book (id),
  CONSTRAINT fk_book_tag_relation_tag FOREIGN KEY (tag_id) REFERENCES book_tag (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书标签关系表';

-- 馆区表。
CREATE TABLE library_area (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '馆区ID',
  area_code VARCHAR(32) NOT NULL COMMENT '馆区编码',
  area_name VARCHAR(64) NOT NULL COMMENT '馆区名称',
  floor_no INT NOT NULL DEFAULT 1 COMMENT '楼层',
  description VARCHAR(255) DEFAULT NULL COMMENT '说明',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_library_area_code (area_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='馆区表';

-- 书架表。
CREATE TABLE bookshelf (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '书架ID',
  area_id BIGINT UNSIGNED NOT NULL COMMENT '馆区ID',
  shelf_code VARCHAR(32) NOT NULL COMMENT '书架编码',
  shelf_name VARCHAR(64) NOT NULL COMMENT '书架名称',
  row_no INT DEFAULT NULL COMMENT '排号',
  column_no INT DEFAULT NULL COMMENT '列号',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_bookshelf_code (shelf_code),
  KEY idx_bookshelf_area_id (area_id),
  CONSTRAINT fk_bookshelf_area FOREIGN KEY (area_id) REFERENCES library_area (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='书架表';

-- 图书副本表：每一本实体书一条记录。
CREATE TABLE book_copy (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '副本ID',
  book_id BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
  copy_code VARCHAR(64) NOT NULL COMMENT '馆藏条码',
  bookshelf_id BIGINT UNSIGNED NOT NULL COMMENT '书架ID',
  status VARCHAR(20) NOT NULL DEFAULT 'available' COMMENT '状态：available/borrowed/reserved/lost/damaged/offline',
  purchase_date DATE DEFAULT NULL COMMENT '采购日期',
  purchase_price DECIMAL(10,2) DEFAULT NULL COMMENT '采购价格',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_book_copy_code (copy_code),
  KEY idx_book_copy_book_id (book_id),
  KEY idx_book_copy_bookshelf_id (bookshelf_id),
  KEY idx_book_copy_status (status),
  CONSTRAINT fk_book_copy_book FOREIGN KEY (book_id) REFERENCES book (id),
  CONSTRAINT fk_book_copy_bookshelf FOREIGN KEY (bookshelf_id) REFERENCES bookshelf (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书副本表';

-- 读者等级表。
CREATE TABLE reader_level (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '等级ID',
  level_code VARCHAR(32) NOT NULL COMMENT '等级编码',
  level_name VARCHAR(64) NOT NULL COMMENT '等级名称',
  max_borrow_count INT NOT NULL DEFAULT 5 COMMENT '最多可借数量',
  max_borrow_days INT NOT NULL DEFAULT 30 COMMENT '最长借阅天数',
  max_renew_count INT NOT NULL DEFAULT 1 COMMENT '最多续借次数',
  overdue_fine_per_day DECIMAL(10,2) NOT NULL DEFAULT 0.50 COMMENT '每天逾期罚金',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_reader_level_code (level_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='读者等级表';

-- 读者表。
CREATE TABLE reader (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '读者ID',
  reader_no VARCHAR(32) NOT NULL COMMENT '读者编号',
  name VARCHAR(64) NOT NULL COMMENT '姓名',
  gender VARCHAR(10) NOT NULL DEFAULT 'unknown' COMMENT '性别',
  phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  id_card_no VARCHAR(32) DEFAULT NULL COMMENT '证件号',
  level_id BIGINT UNSIGNED NOT NULL COMMENT '读者等级ID',
  status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态：active/disabled/expired',
  registered_at DATETIME NOT NULL COMMENT '注册时间',
  expired_at DATETIME DEFAULT NULL COMMENT '过期时间',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_reader_no (reader_no),
  UNIQUE KEY uk_reader_phone (phone),
  KEY idx_reader_level_id (level_id),
  KEY idx_reader_name (name),
  KEY idx_reader_status (status),
  CONSTRAINT fk_reader_level FOREIGN KEY (level_id) REFERENCES reader_level (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='读者表';

-- 管理员表。
CREATE TABLE admin_user (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  username VARCHAR(64) NOT NULL COMMENT '用户名',
  real_name VARCHAR(64) NOT NULL COMMENT '真实姓名',
  password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希，学习环境使用示例值',
  phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  last_login_at DATETIME DEFAULT NULL COMMENT '最后登录时间',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_admin_user_username (username),
  KEY idx_admin_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='管理员表';

-- 角色表。
CREATE TABLE role (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  role_code VARCHAR(64) NOT NULL COMMENT '角色编码',
  role_name VARCHAR(64) NOT NULL COMMENT '角色名称',
  description VARCHAR(255) DEFAULT NULL COMMENT '角色说明',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色表';

-- 权限表：支持菜单、按钮、接口权限，也支持父子层级。
CREATE TABLE permission (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  parent_id BIGINT UNSIGNED DEFAULT NULL COMMENT '父权限ID',
  permission_code VARCHAR(128) NOT NULL COMMENT '权限编码',
  permission_name VARCHAR(128) NOT NULL COMMENT '权限名称',
  permission_type VARCHAR(20) NOT NULL COMMENT '权限类型：menu/button/api',
  path VARCHAR(255) DEFAULT NULL COMMENT '前端路径或接口路径',
  method VARCHAR(16) DEFAULT NULL COMMENT 'HTTP方法',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  status VARCHAR(20) NOT NULL DEFAULT 'enabled' COMMENT '状态：enabled/disabled',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_permission_code (permission_code),
  KEY idx_permission_parent_id (parent_id),
  KEY idx_permission_type (permission_type),
  CONSTRAINT fk_permission_parent FOREIGN KEY (parent_id) REFERENCES permission (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='权限表';

-- 管理员角色关系表。
CREATE TABLE admin_user_role (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关系ID',
  admin_user_id BIGINT UNSIGNED NOT NULL COMMENT '管理员ID',
  role_id BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_admin_user_role (admin_user_id, role_id),
  KEY idx_admin_user_role_role_id (role_id),
  CONSTRAINT fk_admin_user_role_user FOREIGN KEY (admin_user_id) REFERENCES admin_user (id),
  CONSTRAINT fk_admin_user_role_role FOREIGN KEY (role_id) REFERENCES role (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='管理员角色关系表';

-- 角色权限关系表。
CREATE TABLE role_permission (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关系ID',
  role_id BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
  permission_id BIGINT UNSIGNED NOT NULL COMMENT '权限ID',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_permission (role_id, permission_id),
  KEY idx_role_permission_permission_id (permission_id),
  CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES role (id),
  CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES permission (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色权限关系表';

-- 借阅记录表。
CREATE TABLE borrow_record (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '借阅记录ID',
  borrow_no VARCHAR(64) NOT NULL COMMENT '借阅单号',
  reader_id BIGINT UNSIGNED NOT NULL COMMENT '读者ID',
  book_copy_id BIGINT UNSIGNED NOT NULL COMMENT '图书副本ID',
  borrowed_at DATETIME NOT NULL COMMENT '借出时间',
  due_at DATETIME NOT NULL COMMENT '应还时间',
  returned_at DATETIME DEFAULT NULL COMMENT '实际归还时间',
  renew_count INT NOT NULL DEFAULT 0 COMMENT '续借次数',
  status VARCHAR(20) NOT NULL DEFAULT 'borrowing' COMMENT '状态：borrowing/returned/overdue/lost',
  created_by BIGINT UNSIGNED DEFAULT NULL COMMENT '借出操作管理员ID',
  returned_by BIGINT UNSIGNED DEFAULT NULL COMMENT '归还操作管理员ID',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_borrow_no (borrow_no),
  KEY idx_borrow_reader_id (reader_id),
  KEY idx_borrow_book_copy_id (book_copy_id),
  KEY idx_borrow_status (status),
  KEY idx_borrow_due_at (due_at),
  CONSTRAINT fk_borrow_reader FOREIGN KEY (reader_id) REFERENCES reader (id),
  CONSTRAINT fk_borrow_book_copy FOREIGN KEY (book_copy_id) REFERENCES book_copy (id),
  CONSTRAINT fk_borrow_created_by FOREIGN KEY (created_by) REFERENCES admin_user (id),
  CONSTRAINT fk_borrow_returned_by FOREIGN KEY (returned_by) REFERENCES admin_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='借阅记录表';

-- 预约记录表。
CREATE TABLE reservation (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '预约记录ID',
  reservation_no VARCHAR(64) NOT NULL COMMENT '预约单号',
  reader_id BIGINT UNSIGNED NOT NULL COMMENT '读者ID',
  book_id BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
  status VARCHAR(20) NOT NULL DEFAULT 'waiting' COMMENT '状态：waiting/fulfilled/cancelled/expired',
  reserved_at DATETIME NOT NULL COMMENT '预约时间',
  expired_at DATETIME NOT NULL COMMENT '预约过期时间',
  cancelled_at DATETIME DEFAULT NULL COMMENT '取消时间',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_reservation_no (reservation_no),
  KEY idx_reservation_reader_id (reader_id),
  KEY idx_reservation_book_id (book_id),
  KEY idx_reservation_status (status),
  CONSTRAINT fk_reservation_reader FOREIGN KEY (reader_id) REFERENCES reader (id),
  CONSTRAINT fk_reservation_book FOREIGN KEY (book_id) REFERENCES book (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='预约记录表';

-- 罚款记录表。
CREATE TABLE fine_record (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '罚款记录ID',
  fine_no VARCHAR(64) NOT NULL COMMENT '罚款单号',
  borrow_record_id BIGINT UNSIGNED NOT NULL COMMENT '借阅记录ID',
  reader_id BIGINT UNSIGNED NOT NULL COMMENT '读者ID',
  fine_type VARCHAR(20) NOT NULL COMMENT '罚款类型：overdue/lost/damaged',
  amount DECIMAL(10,2) NOT NULL COMMENT '应付金额',
  paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '已付金额',
  status VARCHAR(20) NOT NULL DEFAULT 'unpaid' COMMENT '状态：unpaid/partial/paid/cancelled',
  reason VARCHAR(255) DEFAULT NULL COMMENT '罚款原因',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_fine_no (fine_no),
  KEY idx_fine_borrow_record_id (borrow_record_id),
  KEY idx_fine_reader_id (reader_id),
  KEY idx_fine_status (status),
  CONSTRAINT fk_fine_borrow FOREIGN KEY (borrow_record_id) REFERENCES borrow_record (id),
  CONSTRAINT fk_fine_reader FOREIGN KEY (reader_id) REFERENCES reader (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='罚款记录表';

-- 支付记录表。
CREATE TABLE payment_record (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '支付记录ID',
  payment_no VARCHAR(64) NOT NULL COMMENT '支付单号',
  fine_record_id BIGINT UNSIGNED NOT NULL COMMENT '罚款记录ID',
  reader_id BIGINT UNSIGNED NOT NULL COMMENT '读者ID',
  amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  payment_method VARCHAR(20) NOT NULL COMMENT '支付方式：cash/alipay/wechat/card',
  paid_at DATETIME NOT NULL COMMENT '支付时间',
  status VARCHAR(20) NOT NULL DEFAULT 'success' COMMENT '状态：success/refunded/failed',
  created_by BIGINT UNSIGNED DEFAULT NULL COMMENT '操作管理员ID',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_payment_no (payment_no),
  KEY idx_payment_fine_record_id (fine_record_id),
  KEY idx_payment_reader_id (reader_id),
  CONSTRAINT fk_payment_fine FOREIGN KEY (fine_record_id) REFERENCES fine_record (id),
  CONSTRAINT fk_payment_reader FOREIGN KEY (reader_id) REFERENCES reader (id),
  CONSTRAINT fk_payment_created_by FOREIGN KEY (created_by) REFERENCES admin_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='支付记录表';

-- 操作日志表。
CREATE TABLE operation_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  admin_user_id BIGINT UNSIGNED DEFAULT NULL COMMENT '管理员ID',
  module_name VARCHAR(64) NOT NULL COMMENT '模块名称',
  operation_type VARCHAR(64) NOT NULL COMMENT '操作类型',
  operation_desc VARCHAR(255) DEFAULT NULL COMMENT '操作说明',
  request_path VARCHAR(255) DEFAULT NULL COMMENT '请求路径',
  request_method VARCHAR(16) DEFAULT NULL COMMENT '请求方法',
  ip_address VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_operation_log_admin_user_id (admin_user_id),
  KEY idx_operation_log_module_name (module_name),
  KEY idx_operation_log_created_at (created_at),
  CONSTRAINT fk_operation_log_admin_user FOREIGN KEY (admin_user_id) REFERENCES admin_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='操作日志表';
