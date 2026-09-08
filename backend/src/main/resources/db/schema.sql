-- 数据库建表SQL语句
-- 社区老人陪诊系统
SET NAMES utf8mb4;

-- 角色表
CREATE TABLE roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 权限表
CREATE TABLE permissions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 角色权限关联表
CREATE TABLE role_permissions (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户表
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    address VARCHAR(255),
    age INT,
    gender VARCHAR(10),
    id_card VARCHAR(20),
    avatar VARCHAR(255),
    status INT DEFAULT 1,
    points INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE user_roles (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 服务类型表
CREATE TABLE service_types (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 服务表（与 ServiceEntity 对齐）
CREATE TABLE services (
    id INT PRIMARY KEY AUTO_INCREMENT,
    service_type_id INT NOT NULL,
    companion_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    duration INT NOT NULL DEFAULT 60,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (service_type_id) REFERENCES service_types(id) ON DELETE CASCADE,
    FOREIGN KEY (companion_id) REFERENCES users(id) ON DELETE CASCADE
);

ALTER TABLE services MODIFY COLUMN duration INT NOT NULL DEFAULT 60;

-- 医院表
CREATE TABLE hospitals (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    level VARCHAR(20),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 订单状态表
CREATE TABLE order_statuses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 订单表
CREATE TABLE orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    service_id INT NOT NULL,
    user_id INT NOT NULL,
    companion_id INT,
    hospital_id INT,
    order_status_id INT NOT NULL,
    appointment_time DATETIME NOT NULL,
    actual_service_time DATETIME,
    amount DECIMAL(10, 2) NOT NULL,
    patient_name VARCHAR(50) NOT NULL,
    patient_phone VARCHAR(20) NOT NULL,
    patient_id_card VARCHAR(20),
    payment_method VARCHAR(50),
    payment_time DATETIME,
    completion_time DATETIME,
    cancel_time DATETIME,
    cancel_reason TEXT,
    notes TEXT,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (companion_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (hospital_id) REFERENCES hospitals(id) ON DELETE SET NULL,
    FOREIGN KEY (order_status_id) REFERENCES order_statuses(id) ON DELETE CASCADE
);

-- 健康档案表
CREATE TABLE health_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    blood_type VARCHAR(10),
    allergies TEXT,
    chronic_diseases TEXT,
    medications TEXT,
    emergency_contact VARCHAR(50),
    emergency_phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 健康检查记录表
CREATE TABLE health_check_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    health_record_id INT NOT NULL,
    check_date DATE NOT NULL,
    check_items TEXT NOT NULL,
    results TEXT NOT NULL,
    doctor_advice TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (health_record_id) REFERENCES health_records(id) ON DELETE CASCADE
);

-- 评价表
CREATE TABLE evaluations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    provider_id INT NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    tags VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (provider_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 反馈表
CREATE TABLE feedbacks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    status INT DEFAULT 0,
    reply TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 登录日志表
CREATE TABLE login_logs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    user_id INT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(255),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    success BOOLEAN NOT NULL,
    error_message VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 通知表
CREATE TABLE notifications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    related_id INT,
    related_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 统计数据表
CREATE TABLE statistics (
    id INT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(50) NOT NULL,
    value DECIMAL(10, 2) NOT NULL,
    date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 报表表
CREATE TABLE reports (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    content TEXT,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

-- 轮播图表
CREATE TABLE carousel (
    id INT PRIMARY KEY AUTO_INCREMENT,
    image_url VARCHAR(255) NOT NULL,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    link_url VARCHAR(255),
    sort_order INT DEFAULT 0,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 轮播图表索引
CREATE INDEX idx_carousel_enabled ON carousel(enabled);
CREATE INDEX idx_carousel_sort_order ON carousel(sort_order);

-- 角色基础数据（幂等插入）
INSERT INTO roles (name, description)
SELECT 'elderly_user', '老年用户角色' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'elderly_user');
INSERT INTO roles (name, description)
SELECT 'companion', '提供陪诊服务的人员' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'companion');
INSERT INTO roles (name, description)
SELECT 'community_admin', '社区管理角色' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'community_admin');
INSERT INTO roles (name, description)
SELECT 'system_admin', '系统最高权限管理员，不可注册' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'system_admin');

-- 权限基础数据（幂等插入）
INSERT INTO permissions (name, description)
SELECT 'user:read', '读取用户信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'user:read');
INSERT INTO permissions (name, description)
SELECT 'user:write', '修改用户信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'user:write');
INSERT INTO permissions (name, description)
SELECT 'service:read', '读取服务信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'service:read');
INSERT INTO permissions (name, description)
SELECT 'service:write', '发布/修改服务' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'service:write');
INSERT INTO permissions (name, description)
SELECT 'order:read', '读取订单信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'order:read');
INSERT INTO permissions (name, description)
SELECT 'order:write', '创建/修改订单' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'order:write');
INSERT INTO permissions (name, description)
SELECT 'health:read', '读取健康档案' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'health:read');
INSERT INTO permissions (name, description)
SELECT 'health:write', '修改健康档案' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'health:write');
INSERT INTO permissions (name, description)
SELECT 'evaluation:read', '读取评价信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'evaluation:read');
INSERT INTO permissions (name, description)
SELECT 'evaluation:write', '提交评价' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'evaluation:write');
INSERT INTO permissions (name, description)
SELECT 'feedback:read', '读取反馈信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'feedback:read');
INSERT INTO permissions (name, description)
SELECT 'feedback:write', '提交反馈' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'feedback:write');
INSERT INTO permissions (name, description)
SELECT 'admin:read', '读取管理信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'admin:read');
INSERT INTO permissions (name, description)
SELECT 'admin:write', '修改管理信息' WHERE NOT EXISTS (SELECT 1 FROM permissions WHERE name = 'admin:write');

-- 角色权限关联 - 老人用户
INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12);

-- 角色权限关联 - 陪诊员
INSERT INTO role_permissions (role_id, permission_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 9), (2, 11), (2, 12);

-- 角色权限关联 - 社区管理员
INSERT INTO role_permissions (role_id, permission_id) VALUES
(3, 1), (3, 2), (3, 3), (3, 4), (3, 5), (3, 6), (3, 7), (3, 8), (3, 9), (3, 10), (3, 11), (3, 12), (3, 13), (3, 14);

-- 角色权限关联 - 系统管理员
INSERT INTO role_permissions (role_id, permission_id) VALUES
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5), (4, 6), (4, 7), (4, 8), (4, 9), (4, 10), (4, 11), (4, 12), (4, 13), (4, 14);

-- 服务类型（幂等插入）
INSERT INTO service_types (name, description)
SELECT '常规陪诊', '普通医院陪诊服务' WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE name = '常规陪诊');
INSERT INTO service_types (name, description)
SELECT '专科陪诊', '特定专科陪诊服务' WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE name = '专科陪诊');
INSERT INTO service_types (name, description)
SELECT '急诊陪诊', '紧急情况下的陪诊服务' WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE name = '急诊陪诊');
INSERT INTO service_types (name, description)
SELECT '长期护理', '长期健康护理服务' WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE name = '长期护理');

-- 订单状态（幂等插入）
INSERT INTO order_statuses (name, description)
SELECT '待确认', '订单已创建，等待确认' WHERE NOT EXISTS (SELECT 1 FROM order_statuses WHERE name = '待确认');
INSERT INTO order_statuses (name, description)
SELECT '待服务', '订单已确认，等待服务' WHERE NOT EXISTS (SELECT 1 FROM order_statuses WHERE name = '待服务');
INSERT INTO order_statuses (name, description)
SELECT '服务中', '陪诊服务进行中' WHERE NOT EXISTS (SELECT 1 FROM order_statuses WHERE name = '服务中');
INSERT INTO order_statuses (name, description)
SELECT '已完成', '陪诊服务已完成' WHERE NOT EXISTS (SELECT 1 FROM order_statuses WHERE name = '已完成');
INSERT INTO order_statuses (name, description)
SELECT '已取消', '订单已取消' WHERE NOT EXISTS (SELECT 1 FROM order_statuses WHERE name = '已取消');

-- 创建索引以优化查询性能
-- 用户表索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_status ON users(status);

-- 订单表索引
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_companion_id ON orders(companion_id);
CREATE INDEX idx_orders_order_status_id ON orders(order_status_id);
CREATE INDEX idx_orders_appointment_time ON orders(appointment_time);

-- 健康档案表索引
CREATE INDEX idx_health_records_user_id ON health_records(user_id);

-- 服务表索引
CREATE INDEX idx_services_service_type_id ON services(service_type_id);
CREATE INDEX idx_services_companion_id ON services(companion_id);
CREATE INDEX idx_services_status ON services(status);

-- 评价表索引
CREATE INDEX idx_evaluations_order_id ON evaluations(order_id);
CREATE INDEX idx_evaluations_user_id ON evaluations(user_id);

-- 通知表索引
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);

-- 反馈表索引
CREATE INDEX idx_feedbacks_user_id ON feedbacks(user_id);
CREATE INDEX idx_feedbacks_status ON feedbacks(status);

-- 积分记录表
CREATE TABLE points_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    points_change INT NOT NULL,
    balance_after INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    related_type VARCHAR(50),
    related_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 积分记录表索引
CREATE INDEX idx_points_records_user_id ON points_records(user_id);
CREATE INDEX idx_points_records_created_at ON points_records(created_at);

-- 登录日志表索引
CREATE INDEX idx_login_logs_username ON login_logs(username);
CREATE INDEX idx_login_logs_login_time ON login_logs(login_time);
