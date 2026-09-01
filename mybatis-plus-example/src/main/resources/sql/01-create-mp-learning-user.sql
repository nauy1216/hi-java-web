-- MyBatis-Plus 高级特性专用学习表。
-- 在 library_system 数据库中执行；不会修改已有 book 等业务表。
CREATE TABLE IF NOT EXISTS mp_learning_user (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  username VARCHAR(64) NOT NULL COMMENT '登录名',
  display_name VARCHAR(64) NOT NULL COMMENT '显示名称',
  age INT DEFAULT NULL COMMENT '年龄',
  email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常，1删除',
  created_at DATETIME NOT NULL COMMENT '创建时间',
  updated_at DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_mp_learning_user_username (username),
  KEY idx_mp_learning_user_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='MyBatis-Plus API 学习表';
