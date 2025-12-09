-- 优惠券表
CREATE TABLE coupon (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    type VARCHAR(20) NOT NULL COMMENT '优惠券类型：full_reduction/discount',
    min_use_amount DECIMAL(10,2) COMMENT '最低使用金额',
    threshold DECIMAL(10,2) COMMENT '满减门槛',
    value DECIMAL(10,2) NOT NULL COMMENT '满减金额或折扣率',
    start_time DATETIME NOT NULL COMMENT '生效时间',
    end_time DATETIME NOT NULL COMMENT '失效时间',
    total INT NOT NULL DEFAULT 0 COMMENT '总发行量',
    create_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleteAt DATETIME
) COMMENT '优惠券表';

-- 用户优惠券关联表
CREATE TABLE user_coupon (
    id INT PRIMARY KEY AUTO_INCREMENT,
    uid INT NOT NULL COMMENT '用户ID',
    coupon_id INT NOT NULL COMMENT '优惠券ID',
    receive_date DATETIME NOT NULL COMMENT '领取时间',
    use_date DATETIME COMMENT '使用时间',
    status VARCHAR(20) NOT NULL DEFAULT 'normal' COMMENT '状态：normal/used/expired',
    order_id INT COMMENT '关联订单ID',
    create_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleteAt DATETIME,
    FOREIGN KEY (uid) REFERENCES user_(id),
    FOREIGN KEY (coupon_id) REFERENCES coupon(id),
    FOREIGN KEY (order_id) REFERENCES order_(id)
) COMMENT '用户优惠券关联表';

-- 修改用户表，新增会员字段
ALTER TABLE user_ 
ADD COLUMN points INT NOT NULL DEFAULT 0 COMMENT '用户积分',
ADD COLUMN member_level VARCHAR(20) NOT NULL DEFAULT 'normal' COMMENT '会员等级：normal/silver/gold/diamond',
ADD COLUMN discount_rate DECIMAL(5,2) NOT NULL DEFAULT 1.00 COMMENT '会员折扣率';

-- 修改订单表，新增优惠券和积分字段
ALTER TABLE order_ 
ADD COLUMN coupon_discount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠券抵扣金额',
ADD COLUMN points_discount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '积分抵扣金额',
ADD COLUMN used_points INT NOT NULL DEFAULT 0 COMMENT '使用积分数量',
ADD COLUMN obtained_points INT NOT NULL DEFAULT 0 COMMENT '获得积分';

-- 插入测试优惠券数据
INSERT INTO coupon(name, type, min_use_amount, threshold, value, start_time, end_time, total) 
VALUES 
('满100减20', 'full_reduction', 100, 100, 20, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), 1000),
('95折折扣券', 'discount', 50, NULL, 0.95, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), 2000),
('满200减50', 'full_reduction', 200, 200, 50, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), 500);