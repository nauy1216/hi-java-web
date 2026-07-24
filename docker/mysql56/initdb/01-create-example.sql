-- 创建学习用数据库。
CREATE DATABASE IF NOT EXISTS example
  DEFAULT CHARACTER SET utf8
  COLLATE utf8_general_ci;

USE example;

-- 学生表：保存学生基础信息。
CREATE TABLE IF NOT EXISTS student (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  student_no VARCHAR(32) NOT NULL COMMENT '学号',
  name VARCHAR(64) NOT NULL COMMENT '姓名',
  gender VARCHAR(10) NOT NULL DEFAULT 'unknown' COMMENT '性别',
  age INT UNSIGNED DEFAULT NULL COMMENT '年龄',
  class_name VARCHAR(64) DEFAULT NULL COMMENT '班级',
  phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_student_no (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='学生表';

-- 老师表：保存老师基础信息。
CREATE TABLE IF NOT EXISTS teacher (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '老师ID',
  teacher_no VARCHAR(32) NOT NULL COMMENT '工号',
  name VARCHAR(64) NOT NULL COMMENT '姓名',
  gender VARCHAR(10) NOT NULL DEFAULT 'unknown' COMMENT '性别',
  age INT UNSIGNED DEFAULT NULL COMMENT '年龄',
  subject VARCHAR(64) DEFAULT NULL COMMENT '任教学科',
  phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_teacher_no (teacher_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='老师表';

-- 初始化几条示例数据，方便启动后直接查询。
INSERT INTO student (student_no, name, gender, age, class_name, phone, email)
VALUES
  ('S20260001', '张三', 'male', 18, '一班', '13800000001', 'zhangsan@example.com'),
  ('S20260002', '李四', 'female', 19, '一班', '13800000002', 'lisi@example.com')
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  gender = VALUES(gender),
  age = VALUES(age),
  class_name = VALUES(class_name),
  phone = VALUES(phone),
  email = VALUES(email);

INSERT INTO teacher (teacher_no, name, gender, age, subject, phone, email)
VALUES
  ('T20260001', '王老师', 'male', 35, 'Java', '13900000001', 'wang@example.com'),
  ('T20260002', '赵老师', 'female', 32, '数据库', '13900000002', 'zhao@example.com')
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  gender = VALUES(gender),
  age = VALUES(age),
  subject = VALUES(subject),
  phone = VALUES(phone),
  email = VALUES(email);
