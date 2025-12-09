# 小小商城优惠券与会员积分系统

## 功能介绍

### 一、优惠券组合使用系统

1. **优惠券类型**
   - 满减券：设置满减门槛和抵扣金额，例如满100减20
   - 折扣券：设置折扣率，例如95折

2. **使用规则**
   - 支持多张优惠券叠加使用，系统自动按最优顺序计算折扣
   - 先使用满减券，再使用折扣券，最大化优惠力度
   - 每张优惠券有使用门槛和有效期限制
   - 用户领取后存放在个人账户中，过期自动失效

3. **核心特性**
   - 优惠券状态管理：正常使用/已使用/已过期
   - 自动校验优惠券使用条件
   - 组合使用时自动计算最优折扣方案
   - 支持批量发放和领取

### 二、会员积分系统

1. **会员等级**
   - 普通会员(normal)：0积分
   - 银卡会员(silver)：1000积分
   - 金卡会员(gold)：5000积分
   - 钻石会员(diamond)：20000积分

2. **等级特权**
   - 普通会员：无折扣
   - 银卡会员：95折
   - 金卡会员：90折
   - 钻石会员：85折

3. **积分获取**
   - 每消费1元获得1积分
   - 积分自动累加，到达等级门槛自动升级
   - 订单完成后自动发放积分

4. **积分使用**
   - 100积分可抵扣1元
   - 订单结算时可自由选择使用积分数量
   - 积分抵扣不影响正常优惠券使用

## 数据库初始化

1. 执行 `coupon_schema.sql` 文件创建相关表结构
2. 系统会自动添加测试优惠券数据
3. 已存在的用户会默认设置为普通会员，积分为0

## 主要API说明

### 优惠券服务

```java
// 获取用户可用优惠券
List<UserCoupon> userCoupons = couponService.listByUser(uid);

// 校验优惠券可用性
boolean valid = couponService.validateCoupon(userCoupon, orderAmount);

// 计算总折扣
BigDecimal totalDiscount = couponService.calculateTotalDiscount(usedCoupons, orderAmount);

// 标记优惠券为已使用
couponService.markCouponsAsUsed(usedCoupons, order);
```

### 会员服务

```java
// 计算订单获得积分
int obtainedPoints = memberService.calculateObtainedPoints(order);

// 添加用户积分
memberService.addPoints(user, points);

// 使用积分抵现
BigDecimal pointsDiscount = memberService.usePoints(user, usePoints);

// 获取会员折扣
BigDecimal discountRate = memberService.getMemberDiscount(user);
```

## 使用流程

### 优惠券领取
1. 用户访问优惠券列表页面
2. 点击领取按钮，调用 `/coupon_receive` 接口
3. 优惠券存入用户账户

### 订单结算
1. 购物车结算时选择可用优惠券
2. 选择需要使用的积分数量
3. 系统自动计算最终应付金额
4. 订单完成后自动发放积分并更新会员等级

## 代码结构

```
src/
├── bean/
│   ├── Coupon.java              # 优惠券实体类
│   └── UserCoupon.java          # 用户优惠券关联实体类
├── dao/
│   ├── CouponDAO.java           # 优惠券数据访问
│   └── UserCouponDAO.java       # 用户优惠券数据访问
├── service/
│   ├── CouponService.java       # 优惠券业务逻辑
│   └── MemberService.java       # 会员积分业务逻辑
└── servlet/
    ├── CouponReceiveServlet.java# 优惠券领取接口
    └── OrderCheckoutServlet.java# 订单结算接口
```

## 扩展功能建议

1. 添加优惠券发放管理后台
2. 增加积分兑换商品功能
3. 添加会员生日特权
4. 实现优惠券分享功能
5. 添加积分过期机制
