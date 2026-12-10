package com.recharge.util;

import com.recharge.model.PlanDto;

/** Checks input on the Swing side BEFORE calling the backend. Each method returns an error text, or null if OK. */
public class Validator {

    private Validator() { }   // utility class: no objects needed

    public static boolean isValidMobile(String mobile) {
        return mobile != null && mobile.matches("[6-9][0-9]{9}");
    }

    public static boolean isValidName(String name) {
        return name != null && name.matches("[A-Za-z ]{2,40}");
    }

    // METHOD OVERLOADING (version 1): name + mobile
    public static String validate(String name, String mobile) {
        if (!isValidName(name)) {
            return "Name must be 2-40 letters (no digits or symbols).";
        }
        if (!isValidMobile(mobile)) {
            return "Mobile number must be 10 digits and start with 6, 7, 8 or 9.";
        }
        return null;
    }

    // METHOD OVERLOADING (version 2): name + mobile + selected plan
    public static String validate(String name, String mobile, PlanDto plan) {
        String error = validate(name, mobile);
        if (error != null) {
            return error;
        }
        if (plan == null) {
            return "Please select a plan from the table.";
        }
        return null;
    }
}
