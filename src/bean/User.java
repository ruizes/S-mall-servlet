package bean;

import java.math.BigDecimal;
import java.util.List;

public class User {
    public static final String LEVEL_NORMAL = "normal";
    public static final String LEVEL_SILVER = "silver";
    public static final String LEVEL_GOLD = "gold";
    public static final String LEVEL_DIAMOND = "diamond";
    
    private int id;
    private String name;
    private String password;
    private String group;
    private int points; // 用户积分
    private String memberLevel; // 会员等级
    private BigDecimal discountRate; // 会员折扣率

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getMemberLevel() {
        return memberLevel;
    }

    public void setMemberLevel(String memberLevel) {
        this.memberLevel = memberLevel;
    }

    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(BigDecimal discountRate) {
        this.discountRate = discountRate;
    }
}
