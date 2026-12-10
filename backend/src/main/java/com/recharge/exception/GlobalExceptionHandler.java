package com.recharge.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Catches exceptions from any controller and sends a clean JSON {"error": "..."} to the frontend. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalid(InvalidInputException e) {
        return error(e.getMessage());
    }

    @ExceptionHandler(PlanNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(PlanNotFoundException e) {
        return error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleOther(Exception e) {
        return error("Server error: " + e.getMessage());
    }

    private Map<String, String> error(String message) {
        Map<String, String> map = new HashMap<>();   // COLLECTIONS: HashMap
        map.put("error", message);
        return map;
    }
}
