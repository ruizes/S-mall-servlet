package service;

import bean.Coupon;
import bean.UserCoupon;
import bean.User;
import bean.Order;
import dao.CouponDAO;
import dao.UserCouponDAO;
import util.DateUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CouponService {
    private CouponDAO couponDAO = new CouponDAO();
    private UserCouponDAO userCouponDAO = new UserCouponDAO();
    
    public List<Coupon> list() {
        return couponDAO.list(0, Short.MAX_VALUE);
    }
    
    public List<UserCoupon> listByUser(int uid) {
        List<UserCoupon> userCoupons = userCouponDAO.listByUser(uid);
        // 过滤过期优惠券
        List<UserCoupon> validCoupons = new ArrayList<>();
        Date now = new Date();
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = uc.getCoupon();
            if (coupon.getEndTime().after(now) && coupon.getStartTime().before(now)) {
                validCoupons.add(uc);
            } else {
                uc.setStatus(Coupon.STATUS_EXPIRED);
                userCouponDAO.update(uc);
            }
        }
        return validCoupons;
    }
    
    public void addCoupon(Coupon coupon) {
        couponDAO.add(coupon);
    }
    
    public void updateCoupon(Coupon coupon) {
        couponDAO.update(coupon);
    }
    
    public void deleteCoupon(int id) {
        couponDAO.delete(id);
    }
    
    public Coupon getCoupon(int id) {
        return couponDAO.get(id);
    }
    
    public void receiveCoupon(User user, Coupon coupon) {
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUser(user);
        userCoupon.setCoupon(coupon);
        userCoupon.setReceiveDate(new Date());
        userCoupon.setStatus(Coupon.STATUS_NORMAL);
        userCoupon.setOrderId(0);
        userCouponDAO.add(userCoupon);
    }
    
    /**
     * 校验优惠券是否可以使用
     */
    public boolean validateCoupon(UserCoupon userCoupon, BigDecimal orderAmount) {
        Coupon coupon = userCoupon.getCoupon();
        Date now = new Date();
        
        // 检查优惠券状态
        if (!Coupon.STATUS_NORMAL.equals(userCoupon.getStatus())) {
            return false;
        }
        
        // 检查时间有效期
        if (coupon.getStartTime().after(now) || coupon.getEndTime().before(now)) {
            return false;
        }
        
        // 检查最低使用金额
        if (coupon.getMinUseAmount() != null && orderAmount.compareTo(coupon.getMinUseAmount()) < 0) {
            return false;
        }
        
        // 检查满减门槛
        if (Coupon.TYPE_FULL_REDUCTION.equals(coupon.getType()) && 
            coupon.getThreshold() != null && orderAmount.compareTo(coupon.getThreshold()) < 0) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 计算优惠券折扣金额
     */
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderAmount) {
        if (Coupon.TYPE_FULL_REDUCTION.equals(coupon.getType())) {
            return coupon.getValue();
        } else if (Coupon.TYPE_DISCOUNT.equals(coupon.getType())) {
            return orderAmount.multiply(BigDecimal.ONE.subtract(coupon.getValue()));
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * 组合使用优惠券，计算总折扣
     */
    public BigDecimal calculateTotalDiscount(List<UserCoupon> usedCoupons, BigDecimal orderAmount) {
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal remainingAmount = orderAmount;
        
        // 先使用满减券，再使用折扣券
        List<UserCoupon> fullReductionCoupons = new ArrayList<>();
        List<UserCoupon> discountCoupons = new ArrayList<>();
        
        for (UserCoupon uc : usedCoupons) {
            Coupon coupon = uc.getCoupon();
            if (Coupon.TYPE_FULL_REDUCTION.equals(coupon.getType())) {
                fullReductionCoupons.add(uc);
            } else {
                discountCoupons.add(uc);
            }
        }
        
        // 应用满减券
        for (UserCoupon uc : fullReductionCoupons) {
            Coupon coupon = uc.getCoupon();
            if (validateCoupon(uc, remainingAmount)) {
                BigDecimal discount = calculateDiscount(coupon, remainingAmount);
                totalDiscount = totalDiscount.add(discount);
                remainingAmount = remainingAmount.subtract(discount);
            }
        }
        
        // 应用折扣券
        for (UserCoupon uc : discountCoupons) {
            Coupon coupon = uc.getCoupon();
            if (validateCoupon(uc, remainingAmount)) {
                BigDecimal discount = calculateDiscount(coupon, remainingAmount);
                totalDiscount = totalDiscount.add(discount);
                remainingAmount = remainingAmount.subtract(discount);
            }
        }
        
        return totalDiscount;
    }
    
    /**
     * 标记优惠券为已使用
     */
    public void markCouponsAsUsed(List<UserCoupon> usedCoupons, Order order) {
        Date now = new Date();
        for (UserCoupon uc : usedCoupons) {
            uc.setStatus(Coupon.STATUS_USED);
            uc.setUseDate(now);
            uc.setOrderId(order.getId());
            userCouponDAO.update(uc);
        }
    }
}