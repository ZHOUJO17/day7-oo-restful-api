package com.example.demo.controller;

import com.example.demo.exception.IdNotExistException;
import com.example.demo.pojo.Employee;
import com.example.demo.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;

    @PostMapping("/employees")
    public ResponseEntity<Map<String,Object>> createEmployee(@RequestBody Employee employee){
        Map<String, Object> result = employeeService.createEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable long id)  {
        return ResponseEntity.ok(employeeService.getEmployee(id));
    }

    @GetMapping("/employees")
    public List<Employee> getAllEmployees(@RequestParam(required = false) String gender,
                                         @RequestParam(required = false) Integer page,
                                         @RequestParam(required = false) Integer size){
        return employeeService.getAllEmployees(gender,page,size);
    }

    @PutMapping("/employees/{id}")
    public Employee updateEmployee(@PathVariable long id, @RequestBody Employee updatedEmployee){
        return employeeService.updateEmployee(id,updatedEmployee);
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Employee> deleteEmployee(@PathVariable long id) {
        Employee deletedEmployee = employeeService.deleteEmployee(id);
        return ResponseEntity.ok(deletedEmployee);
    }

}
