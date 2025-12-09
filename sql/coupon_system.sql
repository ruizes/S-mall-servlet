-- 创建优惠券表
CREATE TABLE coupon (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '优惠券ID',
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    type VARCHAR(20) NOT NULL COMMENT '优惠券类型：full_reduction(满减), discount(折扣)',
    discount_value INT NOT NULL COMMENT '优惠值：满减为金额，折扣为百分比(如90表示9折)',
    min_amount INT NOT NULL COMMENT '使用门槛（满多少元可用）',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    total INT DEFAULT 0 COMMENT '总发行量(0表示不限量)',
    received INT DEFAULT 0 COMMENT '已领取数量',
    limit_per_user INT DEFAULT 1 COMMENT '每人限领数量',
    scope VARCHAR(100) DEFAULT 'all' COMMENT '适用范围：all(全场), category(分类), product(商品)',
    scope_value VARCHAR(200) COMMENT '适用范围值',
    deleteAt DATETIME NULL COMMENT '删除时间',
    createdAt DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updatedAt DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 创建用户优惠券表
CREATE TABLE user_coupon (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    userId INT NOT NULL COMMENT '用户ID',
    couponId INT NOT NULL COMMENT '优惠券ID',
    status VARCHAR(20) DEFAULT 'unused' COMMENT '状态：unused(未使用), used(已使用), expired(已过期)',
    receiveTime DATETIME NOT NULL COMMENT '领取时间',
    useTime DATETIME NULL COMMENT '使用时间',
    orderId INT DEFAULT 0 COMMENT '关联订单ID',
    deleteAt DATETIME NULL COMMENT '删除时间',
    createdAt DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updatedAt DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (userId) REFERENCES user(id),
    FOREIGN KEY (couponId) REFERENCES coupon(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 更新用户表，添加会员积分字段
ALTER TABLE user 
ADD COLUMN points INT DEFAULT 0 COMMENT '会员积分',
ADD COLUMN level INT DEFAULT 0 COMMENT '会员等级',
ADD COLUMN registerTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
ADD COLUMN totalConsume INT DEFAULT 0 COMMENT '累计消费金额';

-- 插入测试优惠券数据
INSERT INTO coupon (name, type, discount_value, min_amount, start_time, end_time, total, limit_per_user) VALUES
('满100减20', 'full_reduction', 20, 100, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 100, 1),
('全场9折', 'discount', 90, 50, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 200, 1),
('满200减50', 'full_reduction', 50, 200, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 50, 1);