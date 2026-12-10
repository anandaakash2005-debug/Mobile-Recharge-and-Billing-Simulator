package com.recharge.model;

/** INTERFACE: anything that can produce a bill must provide these amounts. */
public interface Billable {
    double getAmount();
    double getGst();
    double getDiscount();
    double getTotal();
}
