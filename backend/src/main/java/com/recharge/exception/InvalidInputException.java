package com.recharge.exception;

/** Thrown when the user's input is wrong (bad mobile number, bad coupon, ...). */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
