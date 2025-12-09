package service;

import bean.User;
import bean.Order;
import dao.UserDAO;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class MemberService {
    private UserDAO userDAO = new UserDAO();
    
    // 积分获取比例：每消费1元获得1积分
    public static final BigDecimal POINTS_RATE = new BigDecimal("1");
    
    // 积分抵现比例：100积分抵1元
    public static final BigDecimal POINTS_CASH_RATE = new BigDecimal("0.01");
    
    // 等级积分门槛
    private static final Map<String, Integer> LEVEL_THRESHOLD = new HashMap<String, Integer>() {
        {
            put(User.LEVEL_SILVER, 1000);
            put(User.LEVEL_GOLD, 5000);
            put(User.LEVEL_DIAMOND, 20000);
        }
    };
    
    // 等级折扣率
    private static final Map<String, BigDecimal> LEVEL_DISCOUNT = new HashMap<String, BigDecimal>() {
        {
            put(User.LEVEL_NORMAL, new BigDecimal("1.00"));
            put(User.LEVEL_SILVER, new BigDecimal("0.95"));
            put(User.LEVEL_GOLD, new BigDecimal("0.90"));
            put(User.LEVEL_DIAMOND, new BigDecimal("0.85"));
        }
    };
    
    /**
     * 计算订单获得的积分
     */
    public int calculateObtainedPoints(Order order) {
        // 根据实付金额计算积分
        BigDecimal actualPaid = order.getSum().subtract(order.getCouponDiscount()).subtract(order.getPointsDiscount());
        return actualPaid.multiply(POINTS_RATE).intValue();
    }
    
    /**
     * 增加用户积分
     */
    public void addPoints(User user, int points) {
        user.setPoints(user.getPoints() + points);
        updateMemberLevel(user);
        userDAO.update(user);
    }
    
    /**
     * 使用积分抵现
     */
    public BigDecimal usePoints(User user, int usePoints) {
        if (usePoints <= 0 || usePoints > user.getPoints()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal discount = new BigDecimal(usePoints).multiply(POINTS_CASH_RATE);
        user.setPoints(user.getPoints() - usePoints);
        userDAO.update(user);
        return discount;
    }
    
    /**
     * 更新会员等级
     */
    public void updateMemberLevel(User user) {
        int points = user.getPoints();
        String newLevel = User.LEVEL_NORMAL;
        
        if (points >= LEVEL_THRESHOLD.get(User.LEVEL_DIAMOND)) {
            newLevel = User.LEVEL_DIAMOND;
        } else if (points >= LEVEL_THRESHOLD.get(User.LEVEL_GOLD)) {
            newLevel = User.LEVEL_GOLD;
        } else if (points >= LEVEL_THRESHOLD.get(User.LEVEL_SILVER)) {
            newLevel = User.LEVEL_SILVER;
        }
        
        user.setMemberLevel(newLevel);
        user.setDiscountRate(LEVEL_DISCOUNT.get(newLevel));
    }
    
    /**
     * 获取会员折扣率
     */
    public BigDecimal getMemberDiscount(User user) {
        return LEVEL_DISCOUNT.getOrDefault(user.getMemberLevel(), new BigDecimal("1.00"));
    }
    
    /**
     * 计算会员折扣
     */
    public BigDecimal calculateMemberDiscount(User user, BigDecimal orderAmount) {
        BigDecimal discountRate = getMemberDiscount(user);
        return orderAmount.multiply(BigDecimal.ONE.subtract(discountRate));
    }
}