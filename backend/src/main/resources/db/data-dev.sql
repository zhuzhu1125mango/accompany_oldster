-- ============================
-- 开发环境测试数据 (data-dev.sql)
-- 仅在 dev profile 或 spring.sql.init.mode=embedded 时加载
-- 生产环境通过 application-prod.properties 的 spring.sql.init.mode=never 禁止加载
-- ============================
SET NAMES utf8mb4;

-- 测试用户数据（密码统一为：password123，使用 BCrypt 加密）
INSERT INTO users (username, password, name, phone, email, address, age, gender, status) VALUES
('admin', '$2a$12$jkJ.y6NaDnZWkb6RqvY/6.TrW.MT87MaV29hMwfx21j.4v9SeCby2', '系统管理员', '13800138000', 'sysadmin@example.com', '系统管理中心', 40, '男', 1),
('elderly1', '$2a$12$jkJ.y6NaDnZWkb6RqvY/6.TrW.MT87MaV29hMwfx21j.4v9SeCby2', '张大爷', '13900139001', 'elderly001@example.com', '幸福小区3号楼201室', 72, '男', 1),
('companion1', '$2a$12$jkJ.y6NaDnZWkb6RqvY/6.TrW.MT87MaV29hMwfx21j.4v9SeCby2', '李护士', '13900139002', 'companion001@example.com', '护理中心', 35, '女', 1),
('community1', '$2a$12$jkJ.y6NaDnZWkb6RqvY/6.TrW.MT87MaV29hMwfx21j.4v9SeCby2', '王主任', '13900139003', 'community001@example.com', '社区服务中心', 45, '男', 1);

-- 测试用户角色关联
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='admin' AND r.name='system_admin';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='elderly1' AND r.name='elderly_user';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='companion1' AND r.name='companion';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username='community1' AND r.name='community_admin';

-- 医院测试数据
INSERT INTO hospitals (name, address, level, phone) VALUES
('第一人民医院', '市中心区健康路100号', '三级甲等', '010-12345678'),
('中医院', '城东新区文化路88号', '三级甲等', '010-23456789'),
('妇幼保健院', '城南区幸福大道66号', '三级乙等', '010-34567890'),
('康复医院', '城西区建设街33号', '二级甲等', '010-45678901'),
('协和医院', '城北区科技路99号', '三级甲等', '010-56789012');

-- 服务测试数据（使用 companion1 的 id，假设为第3条用户记录）
INSERT INTO services (service_type_id, companion_id, name, description, price, duration, status) VALUES
(1, 3, '全程陪诊服务', '提供医院就诊全程陪同服务，包括挂号、候诊、就诊、检查、取药等环节，专业陪诊员全程陪同，解决老人就医难题。', 299.00, 240, 1),
(1, 3, '半日陪诊服务', '半天时间的陪诊服务，适合简单门诊就医，包括挂号、就诊、取药等基础环节。', 169.00, 240, 1),
(2, 3, '专科陪诊-心内科', '针对心血管疾病的专业陪诊服务，配备有相关科室经验的陪诊人员。', 399.00, 180, 1),
(2, 3, '专科陪诊-神经内科', '针对神经系统疾病的专业陪诊服务。', 399.00, 180, 1),
(3, 3, '急诊陪诊服务', '24小时急诊陪诊服务，紧急情况下的快速响应陪诊。', 599.00, 120, 1),
(4, 3, '一周护理计划', '连续7天的陪诊护理服务，适合术后恢复或长期治疗。', 1999.00, 10080, 1),
(1, 3, '快速陪诊服务', '适用于简单门诊的快速陪诊，流程简洁高效。', 129.00, 120, 1),
(3, 3, '夜间急诊陪诊', '夜间急诊专属陪诊服务，专业团队24小时待命。', 699.00, 180, 1);

-- 订单测试数据（使用 elderly1 的 id=2，companion1 的 id=3）
INSERT INTO orders (order_no, service_id, user_id, companion_id, hospital_id, order_status_id,
                   appointment_time, amount, patient_name, patient_phone, patient_id_card) VALUES
('ORD20240110001', 1, 2, 3, 1, 4, '2024-01-10 09:00:00', 299.00, '张大爷', '13900139001', '110101195001010001'),
('ORD20240111002', 2, 2, 3, 2, 4, '2024-01-11 14:00:00', 169.00, '李奶奶', '13900139002', '110101195202020002'),
('ORD20240120003', 3, 2, 3, 1, 2, '2024-01-20 10:00:00', 399.00, '王大爷', '13900139003', '110101194803030003'),
('ORD20240125004', 4, 2, 3, 3, 1, '2024-01-25 09:00:00', 399.00, '赵阿姨', '13900139004', '110101195104040004'),
('ORD20240115005', 5, 2, 3, 1, 3, '2024-01-15 20:00:00', 599.00, '孙大爷', '13900139005', '110101194905050005');

-- 评价测试数据
INSERT INTO evaluations (order_id, user_id, provider_id, rating, comment) VALUES
(1, 2, 3, 5, '服务非常专业，陪诊员很耐心，下次还会选择！'),
(2, 2, 3, 4, '整体服务不错，希望能提前告知更多注意事项。'),
(3, 2, 3, 5, '心内科陪诊很专业，对医院流程非常熟悉，省去了很多麻烦。'),
(4, 2, 3, 4, '服务态度很好，就是等待时间有点长。'),
(5, 2, 3, 5, '急诊陪诊响应很快，陪诊员很专业，关键时刻帮了大忙！');

-- 轮播图测试数据
INSERT INTO carousel (image_url, title, description, link_url, sort_order, enabled) VALUES
('/carousels/carousel1.jpg', '专业陪诊服务', '为老年人提供专业、贴心的陪诊服务，让就医更加安心、便捷', '/services', 1, true),
('/carousels/carousel2.jpg', '关爱老人健康', '关注老年人健康，让生活更美好', '/services', 2, true),
('/carousels/carousel3.jpg', '优质医疗资源', '连接优质医疗资源，守护老人健康', '/hospitals', 3, true),
('/carousels/carousel4.jpg', '全程贴心陪伴', '从挂号到取药，全程专业陪伴', '/services', 4, true);

-- 测试通知数据（使用 elderly1 的 id=2）
INSERT INTO notifications (user_id, type, title, message, is_read, related_id, related_type) VALUES
(2, 'order', '订单已确认', '您的订单 ORD20240110001 已被陪诊员确认，等待服务开始', false, 1, 'order'),
(2, 'order', '服务已开始', '陪诊员已开始为您的订单 ORD20240110001 提供服务', false, 1, 'order'),
(2, 'order', '服务已完成', '您的订单 ORD20240110001 已完成，感谢您的使用', false, 1, 'order'),
(2, 'system', '系统更新通知', '系统已完成升级，新增了健康档案功能', false, null, 'system');

-- 陪诊员通知（使用 companion1 的 id=3）
INSERT INTO notifications (user_id, type, title, message, is_read, related_id, related_type) VALUES
(3, 'order', '新订单待接单', '您有新的陪诊订单 ORD20240110002 需要处理，请尽快确认', false, 2, 'order'),
(3, 'order', '订单已确认', '您已确认订单 ORD20240110002，请按时开始服务', false, 2, 'order');
