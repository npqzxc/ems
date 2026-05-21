CREATE DATABASE IF NOT EXISTS `ems_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ems_db`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 部门表
CREATE TABLE `sys_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `name` varchar(50) NOT NULL COMMENT '部门名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- 用户表
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role` varchar(20) NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色: ROLE_ADMIN, ROLE_USER',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 人员表
CREATE TABLE `sys_employee` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '人员ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `gender` tinyint NOT NULL COMMENT '性别: 1男, 2女',
  `age` int DEFAULT NULL COMMENT '年龄',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  `position` varchar(50) DEFAULT NULL COMMENT '岗位',
  `join_date` date NOT NULL COMMENT '入职时间',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系方式',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_dept_id` (`dept_id`),
  CONSTRAINT `fk_emp_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='人员表';

-- 插入默认数据
INSERT INTO `sys_dept` (`name`) VALUES ('研发部'), ('人力资源部'), ('财务部');

-- 密码是 123456 (BCrypt加密)
INSERT INTO `sys_user` (`username`, `password`, `role`) VALUES 
('admin', '$2b$10$XnlQxwLYCyI4/g1KfMllyuZPxyI2HAtbIJzTBrF5TSPz.CCqKZmcK', 'ROLE_ADMIN'),
('user', '$2b$10$XnlQxwLYCyI4/g1KfMllyuZPxyI2HAtbIJzTBrF5TSPz.CCqKZmcK', 'ROLE_USER');

INSERT INTO `sys_employee` (`name`, `gender`, `age`, `dept_id`, `position`, `join_date`, `phone`) VALUES 
('张三', 1, 28, 1, 'Java开发工程师', '2023-01-01', '13812345678'),
('李四', 2, 26, 2, 'HR', '2023-02-15', '13912345678');

SET FOREIGN_KEY_CHECKS = 1;
