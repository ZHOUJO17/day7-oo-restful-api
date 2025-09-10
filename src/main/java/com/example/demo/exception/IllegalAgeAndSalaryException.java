package com.example.demo.exception;

import org.apache.coyote.BadRequestException;

public class IllegalAgeAndSalaryException extends IllegalArgumentException {
    public IllegalAgeAndSalaryException(String message) {
        super(message);
    }
}
