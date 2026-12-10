package com.recharge.model;

/** A plan received from the backend. */
public record PlanDto(int id, String operator, double price, int validityDays,
                      String planType, String benefits) { }
