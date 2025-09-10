package com.example.demo.handler;

import com.example.demo.exception.IdNotExistException;
import com.example.demo.exception.IllegalAgeAndSalaryException;
import com.example.demo.exception.InactiveEmployeeException;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class EmployeeExceptionHandler {

    @ExceptionHandler(IdNotExistException.class)
    public ResponseEntity<String> handleIdNotExistException(IdNotExistException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handleBadRequestException(IllegalArgumentException illegalArgumentException){
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(InactiveEmployeeException.class)
    public ResponseEntity<String> handleInactiveEmployeeException(InactiveEmployeeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
