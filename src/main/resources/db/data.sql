INSERT INTO t_user (username, password, real_name, student_id, phone, role, status) VALUES
('admin', '123456', '管理员', '00000000', '13800138000', 'ADMIN', 1),
('zhangsan', '123456', '张三', '2021001001', '13800138001', 'USER', 1),
('lisi', '123456', '李四', '2021001002', '13800138002', 'USER', 1),
('wangwu', '123456', '王五', '2021001003', '13800138003', 'USER', 1);

INSERT INTO category (name, parent_id, sort) VALUES
('数码产品', 0, 1),
('图书教材', 0, 2),
('生活用品', 0, 3),
('运动户外', 0, 4),
('交通工具', 0, 5),
('手机', 1, 1),
('电脑', 1, 2),
('耳机', 1, 3),
('专业教材', 2, 1),
('考研资料', 2, 2),
('课外读物', 2, 3);

INSERT INTO goods (title, description, price, original_price, category_id, seller_id, status, audit_status, view_count) VALUES
('二手iPhone 13 128G', '自用iPhone 13，成色95新，无磕碰，电池健康度92%', 3500.00, 5999.00, 6, 2, 1, 1, 156),
('高等数学同济第七版', '高数教材，有少量笔记，不影响使用', 15.00, 45.00, 9, 3, 1, 1, 89),
('小米无线耳机AirDots', '小米蓝牙耳机，使用半年，功能正常', 80.00, 199.00, 8, 2, 1, 1, 67),
('考研英语历年真题', '2020-2024年英语一真题，带答案解析', 30.00, 80.00, 10, 4, 1, 1, 234),
('九成新山地自行车', '捷安特ATX660，21速，适合代步和通勤', 800.00, 1500.00, 5, 3, 1, 1, 178),
('MacBook Pro 2020款', 'MacBook Pro 13寸，M1芯片，8G+256G，带原装充电器', 5500.00, 8999.00, 7, 4, 1, 1, 312);

INSERT INTO t_order (order_no, goods_id, buyer_id, seller_id, price, status, pay_time, complete_time) VALUES
('O202405010001', 1, 3, 2, 3500.00, 2, '2024-05-01 10:30:00', '2024-05-02 15:00:00'),
('O202405030002', 2, 4, 3, 15.00, 1, '2024-05-03 14:20:00', NULL);

INSERT INTO message (sender_id, receiver_id, goods_id, content, is_read) VALUES
(2, 3, 1, '你好，手机能再便宜点吗？', 1),
(3, 2, 1, '已经是最低价了，配件都送你', 1),
(2, 3, 1, '好吧，我要了', 0);

INSERT INTO browse_history (user_id, goods_id) VALUES
(3, 1), (3, 3), (3, 6),
(4, 2), (4, 4), (4, 1);
