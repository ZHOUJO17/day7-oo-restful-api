package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class EmployeeRepositoryDBImpl implements EmployeeRepository {

    @Autowired
    private EmployeeJpaRepository employeeJpaRepository;

    private List<Employee> employees = new ArrayList<>();

    public void clearContext(){
        employees.clear();
    }


    public Map<String, Object> createEmployee(Employee employee) {
        employee.setActiveStatus(true);
        employeeJpaRepository.save(employee);

        Map<String, Object> result = new HashMap<>();
        result.put("id", employee.getId());
        result.put("activeStatus", employee.isActiveStatus());
        return result;
    }


    public Employee getEmployee(Long id){
         return employeeJpaRepository.findById(id).orElse(null);
    }

    public List<Employee> getAllEmployees(String gender, Integer page, Integer size){

        Pageable pageable = PageRequest.of(page != null ? page : 0, size != null ? size : 10);

        Page<Employee> resultPage;

        if (gender != null) {
            resultPage = employeeJpaRepository.findByGenderIgnoreCase(gender, pageable);
        } else {
            resultPage = employeeJpaRepository.findAll(pageable);
        }

        return resultPage.getContent();

    }

    public void updateEmployee(long id, Employee updatedEmployee) {
        Employee employee = employeeJpaRepository.findById(id).orElse(null);
        if (employee != null) {
            employee.setName(updatedEmployee.getName());
            employee.setAge(updatedEmployee.getAge());
            employee.setGender(updatedEmployee.getGender());
            employee.setSalary(updatedEmployee.getSalary());
            employeeJpaRepository.save(employee);
        }
    }

    public Employee findByGenderAndName(String gender, String age) {
        return employeeJpaRepository.findByGenderAndName(gender,age);
    }

    @Override
    public void clear() {
        employeeJpaRepository.deleteAll();
    }
}
