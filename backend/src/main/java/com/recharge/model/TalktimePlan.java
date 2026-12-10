package com.recharge.model;

/** INHERITANCE: TalktimePlan IS-A Plan */
public class TalktimePlan extends Plan {

    private final double talktime;

    public TalktimePlan(int id, String operator, double price, int validityDays, double talktime) {
        super(id, operator, price, validityDays);
        this.talktime = talktime;
    }

    public double getTalktime() { return talktime; }

    @Override   // METHOD OVERRIDING
    public String getPlanType() { return "TALKTIME"; }

    @Override
    public String getBenefits() { return "Talktime Rs." + talktime; }
}
