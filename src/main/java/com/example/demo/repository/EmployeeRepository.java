package com.example.demo.repository;

import com.example.demo.entity.Employee;

import java.util.List;
import java.util.Map;

public interface EmployeeRepository {
    Map<String, Object> createEmployee(Employee employee);


    Employee getEmployee(Long id);

    List<Employee> getAllEmployees(String gender, Integer page, Integer size);

    void updateEmployee(long id, Employee updatedEmployee);

    Employee findByGenderAndName(String gender, String name);

    void clear();

}
