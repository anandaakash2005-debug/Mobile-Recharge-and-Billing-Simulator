package com.recharge.model;

/** Data sent by the Swing app when the user presses "Recharge Now". */
public class RechargeRequest {
    private String name;
    private String mobile;
    private int planId;
    private String coupon;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    public String getCoupon() { return coupon; }
    public void setCoupon(String coupon) { this.coupon = coupon; }
}
