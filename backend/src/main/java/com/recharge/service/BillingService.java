package com.recharge.service;

import org.springframework.stereotype.Service;

import com.recharge.exception.InvalidInputException;

/** All bill calculations live here. */
@Service
public class BillingService {

    public static final double GST_RATE = 0.18;      // 18% GST
    private static final double COUPON_RATE = 0.10;  // SAVE10 gives 10% off

    public double calculateGst(double amount) {
        return round2(amount * GST_RATE);
    }

    // METHOD OVERLOADING (version 1): no coupon
    public double calculateTotal(double amount) {
        return round2(amount + calculateGst(amount));
    }

    // METHOD OVERLOADING (version 2): with coupon - same name, different parameters
    public double calculateTotal(double amount, String coupon) {
        return round2(amount + calculateGst(amount) - getDiscount(amount, coupon));
    }

    public double getDiscount(double amount, String coupon) {
        if (coupon == null || coupon.isBlank()) {
            return 0;
        }
        if (coupon.trim().equalsIgnoreCase("SAVE10")) {
            return round2(amount * COUPON_RATE);
        }
        throw new InvalidInputException("Invalid coupon code. Try SAVE10 or leave it empty");
    }

    // PROTECTED access modifier: usable only inside this package / by subclasses
    protected double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
