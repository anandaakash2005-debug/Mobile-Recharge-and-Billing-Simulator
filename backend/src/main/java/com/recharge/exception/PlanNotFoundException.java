package com.recharge.exception;

public class PlanNotFoundException extends RuntimeException {
    public PlanNotFoundException(int planId) {
        super("Plan not found with id " + planId);
    }
}
