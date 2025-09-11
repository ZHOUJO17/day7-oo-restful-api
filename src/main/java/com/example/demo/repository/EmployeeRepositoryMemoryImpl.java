package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class EmployeeRepositoryMemoryImpl implements EmployeeRepository {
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

    public void updateEmployee(long id, Employee updatedEmployee){
        Employee employee = employees.stream().filter(emp -> emp.getId() == id && emp.isActiveStatus()).findFirst().orElse(null);
        if (employee != null) {
            employee.setAge(updatedEmployee.getAge());
            employee.setSalary(updatedEmployee.getSalary());
        }
    }

    @Override
    public Employee findByGenderAndName(String gender, String name) {
        return employees.stream().filter(employee -> employee.getGender().equals(gender) && employee.getName().equals(name)).findFirst().orElse(null);
    }

    @Override
    public void clear() {
        employees.clear();
    }

}
