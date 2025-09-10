package com.example.demo.exception;

import org.apache.coyote.BadRequestException;

public class IdNotExistException extends IllegalArgumentException {
    public IdNotExistException(String s) {
        super(s);
    }
}
