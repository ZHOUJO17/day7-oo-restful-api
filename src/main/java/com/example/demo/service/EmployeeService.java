package com.example.demo.service;

import com.example.demo.pojo.Employee;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {
    private List<Employee> employees = new ArrayList<>();

    public List<Employee> getEmployees() {
        return employees;
    }

    public void clearContext(){
        employees.clear();
    }


    public Map<String,Long> createEmployee(Employee employee){
        employee.setId(employees.size()+1);
        employees.add(employee);
        return Map.of(
                "id",
                employee.getId()
        );
    }

    public Employee getEmployee(long id){
        return employees.stream().filter(employee -> employee.getId() == id).findFirst().orElse(null);
    }

    public List<Employee> getAllEmployees(String gender, Integer page, Integer size){
        List<Employee> result = employees;

        if (gender != null) {
            result = result.stream().filter(employee -> employee.getGender().equalsIgnoreCase(gender)).toList();
        }
        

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

    public Employee updateEmployee(long id, Employee updatedEmployee){
        Employee employee = employees.stream().filter(emp -> emp.getId() == id).findFirst().orElse(null);
        if (employee != null) {
            employee.setAge(updatedEmployee.getAge());
            employee.setSalary(updatedEmployee.getSalary());
        }
        return employee;
    }

    public void deleteEmployee(long id){
        employees.removeIf(employee -> employee.getId() == id);
    }

}
