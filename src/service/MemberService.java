package service;

import bean.User;
import dao.UserDAO;

import java.util.Date;

public class MemberService {
    private UserDAO userDAO = new UserDAO();
    // 积分比例：1元=1积分
    private static final int POINT_RATE = 1;
    // 等级升级所需积分
    private static final int[] LEUP_POINTS = {0, 1000, 5000, 10000, 20000};
    // 各等级积分抵扣比例
    private static final double[] LEVEL_RATES = {0.01, 0.02, 0.03, 0.05, 0.1};

    /**
     * 根据订单金额计算获得积分
     */
    public int calculatePoints(int orderAmount){
        return orderAmount * POINT_RATE;
    }

    /**
     * 下单后增加用户积分
     */
    public void addPoints(int userId, int orderAmount){
        User user = userDAO.get(userId);
        if(user == null){
            return;
        }
        int addPoints = calculatePoints(orderAmount);
        user.setPoints(user.getPoints() + addPoints);
        user.setTotalConsume(user.getTotalConsume() + orderAmount);
        // 检查是否需要升级
        upgradeLevel(user);
        userDAO.update(user);
    }

    /**
     * 升级会员等级
     */
    private void upgradeLevel(User user){
        int currentLevel = user.getLevel();
        int points = user.getPoints();
        // 升级到最高等级后不再升级
        if(currentLevel >= LEUP_POINTS.length - 1){
            return;
        }
        // 检查是否满足升级条件
        for(int i = currentLevel + 1; i < LEUP_POINTS.length; i++){
            if(points >= LEUP_POINTS[i]){
                user.setLevel(i);
            }else{
                break;
            }
        }
    }

    /**
     * 获取会员等级名称
     */
    public String getLevelName(int level){
        String[] levelNames = {"普通会员", "青铜会员", "白银会员", "黄金会员", "钻石会员"};
        if(level < 0 || level >= levelNames.length){
            return levelNames[0];
        }
        return levelNames[level];
    }

    /**
     * 计算积分抵扣金额
     */
    public int calculatePointDeduction(User user, int usePoints, int orderTotal){
        if(user == null || usePoints <= 0){
            return 0;
        }
        // 可使用积分不能超过用户拥有的积分
        int availablePoints = Math.min(usePoints, user.getPoints());
        // 抵扣金额 = 使用积分 * 等级抵扣比例
        int maxDeduction = (int)(orderTotal * LEVEL_RATES[user.getLevel()]);
        int deduction = (int)(availablePoints * 0.01); // 100积分抵1元
        // 抵扣金额不能超过订单金额的上限比例
        deduction = Math.min(deduction, maxDeduction);
        return deduction;
    }

    /**
     * 使用积分抵扣
     */
    public void usePoints(int userId, int usedPoints){
        User user = userDAO.get(userId);
        if(user == null || usedPoints <= 0 || user.getPoints() < usedPoints){
            return;
        }
        user.setPoints(user.getPoints() - usedPoints);
        userDAO.update(user);
    }

    /**
     * 获取会员特权信息
     */
    public String getLevelPrivilege(int level){
        String[] privileges = {
                "基础购物服务",
                "购物享9.9折优惠",
                "购物享9.7折优惠",
                "购物享9.5折优惠",
                "购物享9折优惠"
        };
        if(level < 0 || level >= privileges.length){
            return privileges[0];
        }
        return privileges[level];
    }

    /**
     * 获取会员等级进度
     */
    public double getLevelProgress(User user){
        if(user.getLevel() >= LEUP_POINTS.length -1){
            return 100;
        }
        int currentLevelPoints = LEUP_POINTS[user.getLevel()];
        int nextLevelPoints = LEUP_POINTS[user.getLevel() +1];
        return (double)(user.getPoints() - currentLevelPoints) / (nextLevelPoints - currentLevelPoints) *100;
    }
}