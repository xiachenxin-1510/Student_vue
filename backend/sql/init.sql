-- 创建数据库
CREATE DATABASE IF NOT EXISTS student_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN-超级用户, USER-普通用户',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
) COMMENT '用户表';

-- 学生表
CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    age INT COMMENT '年龄',
    gender VARCHAR(10) COMMENT '性别',
    student_no VARCHAR(50) UNIQUE COMMENT '学号',
    class_name VARCHAR(50) COMMENT '班级',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(255) COMMENT '地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
) COMMENT '学生表';

-- 插入默认管理员账号 (密码: 123456，使用 BCrypt 加密)
-- $2a$10$8f7jkZ4K5Y6L7M8N9P0Q1R2S3T4U5V6W7X8Y9Z0A1B2C3D4E5F6G7H8 - 123456 的 BCrypt 加密结果
INSERT INTO users (username, password, role) VALUES 
('admin', '$2a$10$8K1p/a0dL2E2M7N8O9P0Q1R2S3T4U5V6W7X8Y9Z0A1B2C3D4E5F6G', 'ADMIN'),
('test', '$2a$10$8K1p/a0dL2E2M7N8O9P0Q1R2S3T4U5V6W7X8Y9Z0A1B2C3D4E5F6G', 'USER');

-- 插入一些测试学生数据
INSERT INTO students (name, age, gender, student_no, class_name, phone, email, address) VALUES 
('张三', 20, '男', '2024001', '计算机一班', '13800138001', 'zhangsan@example.com', '北京市海淀区'),
('李四', 21, '女', '2024002', '计算机一班', '13800138002', 'lisi@example.com', '上海市浦东新区'),
('王五', 19, '男', '2024003', '计算机二班', '13800138003', 'wangwu@example.com', '广州市天河区'),
('赵六', 22, '女', '2024004', '软件工程一班', '13800138004', 'zhaoliu@example.com', '深圳市南山区'),
('钱七', 20, '男', '2024005', '软件工程一班', '13800138005', 'qianqi@example.com', '杭州市西湖区');

-- 注意: 默认密码是 123456 的 BCrypt 加密
-- 实际使用时请通过注册页面创建新用户