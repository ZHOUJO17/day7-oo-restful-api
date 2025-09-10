package com.example.demo.repository;

import com.example.demo.pojo.Employee;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class EmployeeRepository {
    private List<Employee> employees = new ArrayList<>();

    public void clearContext(){
        employees.clear();
    }


    public Map<String, Object> createEmployee(Employee employee) {
        employee.setId(employees.size()+1);
        employee.setActiveStatus(true);
        employees.add(employee);

        Map<String, Object> result = new HashMap<>();
        result.put("id", employee.getId());
        result.put("activeStatus", employee.isActiveStatus());
        return result;
    }

    public Employee getEmployee(Long id){
        return employees.stream().filter(employee -> employee.getId() == id).findFirst().orElse(null);
    }


}
