package com.recharge.model;

public class DataPlan extends Plan {

    private final double dataGb;

    public DataPlan(int id, String operator, double price, int validityDays, double dataGb) {
        super(id, operator, price, validityDays);
        this.dataGb = dataGb;
    }

    public double getDataGb() { return dataGb; }

    @Override
    public String getPlanType() { return "DATA"; }

    @Override
    public String getBenefits() { return dataGb + " GB data"; }
}
