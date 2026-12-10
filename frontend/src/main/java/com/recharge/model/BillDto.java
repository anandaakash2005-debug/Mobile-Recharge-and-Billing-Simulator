package com.recharge.model;

/** A bill / past recharge received from the backend. */
public record BillDto(String txnId, String customerName, String mobile, String operator,
                      String planType, double amount, double gst, double discount,
                      double total, String createdAt) { }
