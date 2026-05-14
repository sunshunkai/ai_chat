-- =============================================
-- 初始测试数据
-- 创建日期: 2026-05-14
-- 说明: 插入初始测试用户、商品和订单数据
-- =============================================

-- password is SHA-256 of "123456"
INSERT INTO users (id, phone, display_name, password_hash) VALUES
(1, '13800000001', 'Alice', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
(2, '13800000002', 'Bob', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
(3, '13800000003', 'Carol', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92')
ON DUPLICATE KEY UPDATE phone = phone;

INSERT INTO products (id, name, category, price, stock, status) VALUES
(1, '超薄手机壳', '手机配件', 39.90, 120, 'ON_SALE'),
(2, '蓝牙耳机 Pro', '数码音频', 299.00, 60, 'ON_SALE'),
(3, '65W 快充充电器', '充电设备', 129.00, 80, 'ON_SALE'),
(4, '机械键盘 K87', '电脑外设', 399.00, 35, 'ON_SALE'),
(5, '旅行收纳包', '生活用品', 59.00, 150, 'ON_SALE')
ON DUPLICATE KEY UPDATE name = name;

INSERT INTO orders (id, order_no, user_id, total_amount, status, created_at) VALUES
(1, 'A10001', 1, 338.90, 'PAID', '2026-05-01 10:20:00'),
(2, 'A10002', 1, 129.00, 'SHIPPED', '2026-05-03 16:10:00'),
(3, 'B20001', 2, 458.00, 'DELIVERED', '2026-05-02 13:00:00'),
(4, 'C30001', 3, 39.90, 'PENDING_PAYMENT', '2026-05-04 09:45:00')
ON DUPLICATE KEY UPDATE order_no = order_no;

INSERT INTO order_items (id, order_id, product_id, quantity, deal_price) VALUES
(1, 1, 1, 1, 39.90),
(2, 1, 2, 1, 299.00),
(3, 2, 3, 1, 129.00),
(4, 3, 4, 1, 399.00),
(5, 3, 5, 1, 59.00),
(6, 4, 1, 1, 39.90)
ON DUPLICATE KEY UPDATE order_id = order_id;

INSERT INTO chat_sessions (id, user_id, title, created_at, updated_at) VALUES
(1, 1, 'Alice 默认会话', '2026-05-10 10:00:00', '2026-05-10 10:00:00')
ON DUPLICATE KEY UPDATE title = title;

INSERT INTO chat_messages (session_id, role, content, intent_code, created_at) VALUES
(1, 'system', '欢迎使用智能客服，请输入你的问题。', NULL, '2026-05-10 10:00:00')
ON DUPLICATE KEY UPDATE content = content;
