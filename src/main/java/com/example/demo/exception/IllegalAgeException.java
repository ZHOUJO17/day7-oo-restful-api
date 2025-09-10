package com.example.demo.exception;

import org.apache.coyote.BadRequestException;

public class IllegalAgeException extends IllegalArgumentException {
    public IllegalAgeException(String message) {
        super(message);
    }
}
