package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
public class EmployeeController {
    private List<Employee> employees = new ArrayList<>();

    public List<Employee> getEmployees() {
        return employees;
    }


    @PostMapping("/employees")
    public ResponseEntity<Map<String,Long>> createEmployee(@RequestBody Employee employee){
        employee.setId(employees.size()+1);
        employees.add(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id",
                employee.id
        ));
    }

    @GetMapping("/employees/{id}")
    public Employee getEmployee(@PathVariable long id){
        return employees.stream().filter(employee -> employee.id == id).findFirst().orElse(null);
    }

    @GetMapping("/employees")
    public List<Employee> getAllEmployees(@RequestParam(required = false) String gender,
                                         @RequestParam(required = false) Integer page,
                                         @RequestParam(required = false) Integer size){
        List<Employee> result = employees;
        
        // Filter by gender if provided
        if (gender != null) {
            result = result.stream().filter(employee -> employee.gender.equalsIgnoreCase(gender)).toList();
        }
        
        // Apply pagination if provided
        if (page != null && size != null) {
            int startIndex = (page - 1) * size;
            int endIndex = Math.min(startIndex + size, result.size());
            if (startIndex < result.size()) {
                result = result.subList(startIndex, endIndex);
            } else {
                result = new ArrayList<>();
            }
        }
        
        return result;
    }

    @PutMapping("/employees/{id}")
    public Employee updateEmployee(@PathVariable long id, @RequestBody Employee updatedEmployee){
        Employee employee = employees.stream().filter(emp -> emp.id == id).findFirst().orElse(null);
        if (employee != null) {
            employee.setAge(updatedEmployee.getAge());
            employee.setSalary(updatedEmployee.getSalary());
        }
        return employee;
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable long id){
        employees.removeIf(employee -> employee.id == id);
        return ResponseEntity.noContent().build();
    }

    public static class Employee{
        private long id;
        private String name;
        private int age;
        private double salary;
        private String gender;

        public Employee(long id, String name, int age, double salary, String gender) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.salary = salary;
            this.gender = gender;
        }

        public long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public double getSalary() {
            return salary;
        }

        public String getGender() {
            return gender;
        }

        public void setId(long id) {
            this.id = id;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public void setSalary(double salary) {
            this.salary = salary;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }
    }

}
