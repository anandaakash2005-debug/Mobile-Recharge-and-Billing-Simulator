package com.recharge.model;

/** ABSTRACTION: a generic plan. Child classes decide their own type and benefits. */
public abstract class Plan {

    // ENCAPSULATION: fields are private, accessed only through getters
    private final int id;
    private final String operator;
    private final double price;
    private final int validityDays;

    public Plan(int id, String operator, double price, int validityDays) {   // CONSTRUCTOR
        this.id = id;
        this.operator = operator;
        this.price = price;
        this.validityDays = validityDays;
    }

    public int getId() { return id; }
    public String getOperator() { return operator; }
    public double getPrice() { return price; }
    public int getValidityDays() { return validityDays; }

    // Abstract methods: every child MUST implement these
    public abstract String getPlanType();
    public abstract String getBenefits();

    // Normal method: children may OVERRIDE it
    public String getSummary() {
        return operator + " " + getPlanType() + " - Rs." + price + " (" + validityDays + " days)";
    }
}
