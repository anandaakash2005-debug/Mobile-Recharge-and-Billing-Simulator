package com.recharge.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One completed recharge (also used as the bill). Implements the Billable interface. */
public class RechargeRecord implements Billable {

    private final String txnId;
    private final String customerName;
    private final String mobile;
    private final String operator;
    private final String planType;
    private final double amount;
    private final double gst;
    private final double discount;
    private final double total;
    private final String createdAt;

    // CONSTRUCTOR 1: new recharge, time is "now"
    public RechargeRecord(String txnId, String customerName, String mobile, String operator,
                          String planType, double amount, double gst, double discount, double total) {
        this(txnId, customerName, mobile, operator, planType, amount, gst, discount, total,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    // CONSTRUCTOR 2 (overloaded): loaded from database, time is given
    public RechargeRecord(String txnId, String customerName, String mobile, String operator,
                          String planType, double amount, double gst, double discount, double total,
                          String createdAt) {
        this.txnId = txnId;
        this.customerName = customerName;
        this.mobile = mobile;
        this.operator = operator;
        this.planType = planType;
        this.amount = amount;
        this.gst = gst;
        this.discount = discount;
        this.total = total;
        this.createdAt = createdAt;
    }

    public String getTxnId() { return txnId; }
    public String getCustomerName() { return customerName; }
    public String getMobile() { return mobile; }
    public String getOperator() { return operator; }
    public String getPlanType() { return planType; }
    public String getCreatedAt() { return createdAt; }

    @Override public double getAmount() { return amount; }
    @Override public double getGst() { return gst; }
    @Override public double getDiscount() { return discount; }
    @Override public double getTotal() { return total; }
}
