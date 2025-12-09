package bean;

import java.math.BigDecimal;
import java.util.Date;

public class Coupon {
    public static final String TYPE_FULL_REDUCTION = "full_reduction";
    public static final String TYPE_DISCOUNT = "discount";
    
    public static final String STATUS_NORMAL = "normal";
    public static final String STATUS_USED = "used";
    public static final String STATUS_EXPIRED = "expired";
    
    private int id;
    private String name;
    private String type;
    private BigDecimal threshold; // 满减门槛
    private BigDecimal value; // 满减金额或折扣率（0-1）
    private Date startTime;
    private Date endTime;
    private BigDecimal minUseAmount; // 最低使用金额
    private boolean can叠加; // 是否可以叠加使用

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public void setThreshold(BigDecimal threshold) {
        this.threshold = threshold;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getMinUseAmount() {
        return minUseAmount;
    }

    public void setMinUseAmount(BigDecimal minUseAmount) {
        this.minUseAmount = minUseAmount;
    }

    public boolean isCan叠加() {
        return can叠加;
    }

    public void setCan叠加(boolean can叠加) {
        this.can叠加 = can叠加;
    }
}