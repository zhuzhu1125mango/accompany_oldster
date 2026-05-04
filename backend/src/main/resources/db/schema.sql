-- 数据库建表SQL语句
-- 社区老人陪诊系统

-- 角色表
CREATE TABLE IF NOT EXISTS roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 权限表
CREATE TABLE IF NOT EXISTS permissions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户表
CREATE TABLE IF NOT EXISTS users (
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
CREATE TABLE IF NOT EXISTS user_roles (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 服务类型表
CREATE TABLE IF NOT EXISTS service_types (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 服务表
CREATE TABLE IF NOT EXISTS services (
    id INT PRIMARY KEY AUTO_INCREMENT,
    service_type_id INT NOT NULL,
    provider_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    duration INT NOT NULL,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (service_type_id) REFERENCES service_types(id) ON DELETE CASCADE,
    FOREIGN KEY (provider_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 订单状态表
CREATE TABLE IF NOT EXISTS order_statuses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    service_id INT NOT NULL,
    user_id INT NOT NULL,
    companion_id INT,
    order_status_id INT NOT NULL,
    appointment_time DATETIME NOT NULL,
    actual_service_time DATETIME,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(50),
    payment_time DATETIME,
    completion_time DATETIME,
    cancel_time DATETIME,
    cancel_reason TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (companion_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (order_status_id) REFERENCES order_statuses(id) ON DELETE CASCADE
);

-- 健康档案表
CREATE TABLE IF NOT EXISTS health_records (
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
CREATE TABLE IF NOT EXISTS health_check_records (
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
CREATE TABLE IF NOT EXISTS evaluations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    provider_id INT NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (provider_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 反馈表
CREATE TABLE IF NOT EXISTS feedbacks (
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
CREATE TABLE IF NOT EXISTS login_logs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    ip_address VARCHAR(50),
    user_agent VARCHAR(255),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    success BOOLEAN NOT NULL,
    error_message VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 通知表
CREATE TABLE IF NOT EXISTS notifications (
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
CREATE TABLE IF NOT EXISTS statistics (
    id INT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(50) NOT NULL,
    value DECIMAL(10, 2) NOT NULL,
    date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 报表表
CREATE TABLE IF NOT EXISTS reports (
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

-- 插入初始数据
-- 角色
INSERT INTO roles (name, description) VALUES
('老人用户', '老年用户角色'),
('陪诊员', '提供陪诊服务的人员'),
('社区管理员', '社区管理角色'),
('系统管理员', '系统最高权限管理员，不可注册');

-- 权限
INSERT INTO permissions (name, description) VALUES
('user:read', '读取用户信息'),
('user:write', '修改用户信息'),
('service:read', '读取服务信息'),
('service:write', '发布/修改服务'),
('order:read', '读取订单信息'),
('order:write', '创建/修改订单'),
('health:read', '读取健康档案'),
('health:write', '修改健康档案'),
('evaluation:read', '读取评价信息'),
('evaluation:write', '提交评价'),
('feedback:read', '读取反馈信息'),
('feedback:write', '提交反馈'),
('admin:read', '读取管理信息'),
('admin:write', '修改管理信息');

-- 角色权限关联
-- 老人用户权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 1), -- user:read
(1, 2), -- user:write
(1, 3), -- service:read
(1, 5), -- order:read
(1, 6), -- order:write
(1, 7), -- health:read
(1, 8), -- health:write
(1, 9), -- evaluation:read
(1, 10), -- evaluation:write
(1, 11), -- feedback:read
(1, 12); -- feedback:write

-- 陪诊员权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(2, 1), -- user:read
(2, 2), -- user:write
(2, 3), -- service:read
(2, 4), -- service:write
(2, 5), -- order:read
(2, 6), -- order:write
(2, 9), -- evaluation:read
(2, 11), -- feedback:read
(2, 12); -- feedback:write

-- 社区管理员权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(3, 1), -- user:read
(3, 2), -- user:write
(3, 3), -- service:read
(3, 4), -- service:write
(3, 5), -- order:read
(3, 6), -- order:write
(3, 7), -- health:read
(3, 8), -- health:write
(3, 9), -- evaluation:read
(3, 10), -- evaluation:write
(3, 11), -- feedback:read
(3, 12), -- feedback:write
(3, 13), -- admin:read
(3, 14); -- admin:write

-- 系统管理员权限（拥有所有权限）
INSERT INTO role_permissions (role_id, permission_id) VALUES
(4, 1), -- user:read
(4, 2), -- user:write
(4, 3), -- service:read
(4, 4), -- service:write
(4, 5), -- order:read
(4, 6), -- order:write
(4, 7), -- health:read
(4, 8), -- health:write
(4, 9), -- evaluation:read
(4, 10), -- evaluation:write
(4, 11), -- feedback:read
(4, 12), -- feedback:write
(4, 13), -- admin:read
(4, 14); -- admin:write

-- 服务类型
INSERT INTO service_types (name, description) VALUES
('常规陪诊', '普通医院陪诊服务'),
('专科陪诊', '特定专科陪诊服务'),
('急诊陪诊', '紧急情况下的陪诊服务'),
('长期护理', '长期健康护理服务');

-- 订单状态
INSERT INTO order_statuses (name, description) VALUES
('待确认', '订单已创建，等待确认'),
('待服务', '订单已确认，等待服务'),
('服务中', '陪诊服务进行中'),
('已完成', '陪诊服务已完成'),
('已取消', '订单已取消');

-- 测试用户数据（密码统一为：password123）
INSERT INTO users (username, password, name, phone, email, address, age, gender, status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '系统管理员', '13800138000', 'sysadmin@example.com', '系统管理中心', 40, '男', 1),
('elderly1', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '张大爷', '13900139001', 'elderly001@example.com', '幸福小区3号楼201室', 72, '男', 1),
('companion1', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '李护士', '13900139002', 'companion001@example.com', '护理中心', 35, '女', 1),
('community1', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '王主任', '13900139003', 'community001@example.com', '社区服务中心', 45, '男', 1);

-- 测试用户角色关联（通过用户名和角色名动态获取ID）
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='admin' AND r.name='系统管理员';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='elderly1' AND r.name='老人用户';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='companion1' AND r.name='陪诊员';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='community1' AND r.name='社区管理员';
