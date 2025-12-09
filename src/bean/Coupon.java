package bean;

import java.util.Date;

public class Coupon {
    private int id;
    private String name;                // 优惠券名称
    private String type;                // 优惠券类型：full减（满减）、discount（折扣）
    private int threshold;              // 使用门槛（满减需要达到的金额）
    private int value;                  // 优惠值（满减金额或折扣百分比，如90代表9折）
    private int limit;                  // 每人限领次数
    private Date startTime;             // 开始时间
    private Date endTime;               // 结束时间
    private int stock;                  // 库存数量
    private String applicableScope;     // 适用范围：all（全场）、category（分类）、product（指定商品）
    private int scopeId;                // 适用范围ID
    private boolean canCombine;         // 是否可以叠加使用
    private String description;         // 优惠券描述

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

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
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

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getApplicableScope() {
        return applicableScope;
    }

    public void setApplicableScope(String applicableScope) {
        this.applicableScope = applicableScope;
    }

    public int getScopeId() {
        return scopeId;
    }

    public void setScopeId(int scopeId) {
        this.scopeId = scopeId;
    }

    public boolean isCanCombine() {
        return canCombine;
    }

    public void setCanCombine(boolean canCombine) {
        this.canCombine = canCombine;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}