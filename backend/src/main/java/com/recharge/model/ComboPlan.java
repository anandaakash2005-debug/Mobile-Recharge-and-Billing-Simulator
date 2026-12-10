package com.recharge.model;

public class ComboPlan extends Plan {

    private final double dataGb;

    public ComboPlan(int id, String operator, double price, int validityDays, double dataGb) {
        super(id, operator, price, validityDays);
        this.dataGb = dataGb;
    }

    public double getDataGb() { return dataGb; }

    @Override
    public String getPlanType() { return "COMBO"; }

    @Override
    public String getBenefits() { return "Unlimited calls + " + dataGb + " GB data"; }

    @Override   // overriding a normal (non-abstract) method too
    public String getSummary() { return super.getSummary() + " [BEST VALUE]"; }
}
