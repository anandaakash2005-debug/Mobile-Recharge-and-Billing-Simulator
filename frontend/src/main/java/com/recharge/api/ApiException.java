package com.recharge.api;

/** Any problem while talking to the backend (server down, bad input, ...). */
public class ApiException extends Exception {
    public ApiException(String message) {
        super(message);
    }
}
