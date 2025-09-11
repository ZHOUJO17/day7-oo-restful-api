package com.example.demo.exception;

public class EmployeeExistException extends IllegalArgumentException {
    public EmployeeExistException(String s) {
        super(s);
    }
}
