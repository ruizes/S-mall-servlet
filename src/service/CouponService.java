package service;

import bean.Coupon;
import bean.UserCoupon;
import dao.CouponDAO;
import dao.UserCouponDAO;
import util.DateUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CouponService {
    private CouponDAO couponDAO = new CouponDAO();
    private UserCouponDAO userCouponDAO = new UserCouponDAO();

    /**
     * 领取优惠券
     */
    public String receiveCoupon(int userId, int couponId){
        Coupon coupon = couponDAO.get(couponId);
        if(coupon == null){
            return "优惠券不存在";
        }
        // 检查优惠券是否过期
        if(coupon.getEndTime().before(new Date())){
            return "优惠券已过期";
        }
        // 检查优惠券库存
        if(coupon.getStock() <= 0){
            return "优惠券已领完";
        }
        // 检查用户是否已领取过该优惠券
        int receivedCount = userCouponDAO.countReceived(userId, couponId);
        if(coupon.getLimit() > 0 && receivedCount >= coupon.getLimit()){
            return "该优惠券每人限领" + coupon.getLimit() + "张";
        }
        // 创建用户优惠券记录
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus("unused");
        userCoupon.setReceiveTime(new Date());
        userCouponDAO.add(userCoupon);
        // 更新优惠券领取数量
        // 优惠券领取数量更新在DAO层处理
        return "领取成功";
    }

    /**
     * 获取用户可用优惠券
     */
    public List<Coupon> listAvailableCoupons(int userId){
        List<UserCoupon> userCoupons = userCouponDAO.listUnusedByUserId(userId);
        List<Coupon> coupons = new ArrayList<>();
        for(UserCoupon uc : userCoupons){
            Coupon coupon = couponDAO.get(uc.getCouponId());
            if(coupon != null && coupon.getEndTime().after(new Date())){
                coupons.add(coupon);
            }
        }
        return coupons;
    }

    /**
     * 计算优惠券优惠金额
     */
    public int calculateDiscount(Coupon coupon, int orderTotal){
        if(coupon == null || orderTotal <= 0){
            return 0;
        }
        // 检查是否满足使用门槛
        if(orderTotal < coupon.getThreshold()){
            return 0;
        }
        int discount = 0;
        if("full_reduction".equals(coupon.getType())){
            // 满减券
            discount = coupon.getValue();
        }else if("discount".equals(coupon.getType())){
            // 折扣券
            discount = (int) (orderTotal * coupon.getValue() / 100);
        }
        // 优惠金额不能超过订单金额
        if(discount > orderTotal){
            discount = orderTotal;
        }
        return discount;
    }

    /**
     * 校验优惠券组合使用规则
     */
    public String validateCouponCombination(List<Coupon> selectedCoupons, int orderTotal){
        if(selectedCoupons == null || selectedCoupons.isEmpty()){
            return "ok";
        }
        int fullReductionCount = 0;
        int discountCount = 0;
        // 统计各类优惠券数量
        for(Coupon coupon : selectedCoupons){
            if("full_reduction".equals(coupon.getType())){
                fullReductionCount++;
            }else if("discount".equals(coupon.getType())){
                discountCount++;
            }
        }
        // 满减券最多使用1张
        if(fullReductionCount > 1){
            return "满减券最多使用1张";
        }
        // 折扣券最多使用1张
        if(discountCount > 1){
            return "折扣券最多使用1张";
        }
        // 检查是否满足优惠券使用门槛
        for(Coupon coupon : selectedCoupons){
            if(orderTotal < coupon.getThreshold()){
                return "优惠券\"" + coupon.getName() + "\"使用门槛为满" + coupon.getThreshold() + "元";
            }
        }
        return "ok";
    }

    /**
     * 使用优惠券
     */
    public void useCoupons(List<Integer> userCouponIds, int orderId){
        if(userCouponIds == null || userCouponIds.isEmpty()){
            return;
        }
        for(int userCouponId : userCouponIds){
            UserCoupon userCoupon = userCouponDAO.get(userCouponId);
            if(userCoupon != null && "unused".equals(userCoupon.getStatus())){
                userCoupon.setStatus("used");
                userCoupon.setUseTime(new Date());
                userCoupon.setOrderId(orderId);
                userCouponDAO.update(userCoupon);
            }
        }
    }
}