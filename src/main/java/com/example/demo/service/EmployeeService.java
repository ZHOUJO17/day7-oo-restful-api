package com.example.demo.service;

import com.example.demo.exception.IdNotExistException;
import com.example.demo.exception.IllegalAgeAndSalaryException;
import com.example.demo.exception.IllegalAgeException;
import com.example.demo.exception.InactiveEmployeeException;
import com.example.demo.pojo.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {
    @Autowired
    private EmployeeRepository employeeRepository;

    public void clearContext(){
        employeeRepository.clearContext();
    }


    public Map<String, Object> createEmployee(Employee employee) {
        if (employee.getAge() < 18) {
            throw new IllegalAgeException("Age must be 18 or older");
        }

        if (employee.getAge() >= 30 && employee.getSalary() < 20000) {
            throw new IllegalAgeAndSalaryException("Employees over 30 years of age with a salary below 20000 cannot be created");
        }

        return employeeRepository.createEmployee(employee);
    }

    public Employee getEmployee(long id) {
        Employee employee = employeeRepository.getEmployee(id);
        if (employee == null) {
            throw new IdNotExistException("Employee with id " + id + " does not exist");
        }
        return employee;
    }

    public List<Employee> getAllEmployees(String gender, Integer page, Integer size){
        return employeeRepository.getAllEmployees(gender,page,size);
    }

    public Employee updateEmployee(long id, Employee updatedEmployee){
        Employee existingEmployee = getEmployee(id);


        if (!existingEmployee.isActiveStatus()) {
            throw new InactiveEmployeeException("Cannot update inactive employee");
        }


        updatedEmployee.setActiveStatus(existingEmployee.isActiveStatus());
        return employeeRepository.updateEmployee(id, updatedEmployee);
    }

    public Employee deleteEmployee(long id) {
        Employee employee = getEmployee(id);

        employee.setActiveStatus(false);
        return employeeRepository.updateEmployee(id, employee);
    }

}
