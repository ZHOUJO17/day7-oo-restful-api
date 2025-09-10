package com.example.demo.service;

import com.example.demo.constant.EmployeeErrorMessage;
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
            throw new IllegalAgeException(EmployeeErrorMessage.INVALID_AGE);
        }
        if (employee.getAge() >= 30 && employee.getSalary() < 20000) {
            throw new IllegalAgeAndSalaryException(EmployeeErrorMessage.INVALID_AGE_SALARY_COMBINATION);
        }

        return employeeRepository.createEmployee(employee);
    }

    public Employee getEmployee(long id) {
        Employee employee = employeeRepository.getEmployee(id);
        if (employee == null) {
            throw new IdNotExistException(String.format(EmployeeErrorMessage.EMPLOYEE_NOT_FOUND, id));
        }
        return employee;
    }

    public List<Employee> getAllEmployees(String gender, Integer page, Integer size){
        return employeeRepository.getAllEmployees(gender,page,size);
    }

    public Employee updateEmployee(long id, Employee updatedEmployee){
        Employee existingEmployee = getEmployee(id);
        

        if (!existingEmployee.isActiveStatus()) {
            throw new InactiveEmployeeException(EmployeeErrorMessage.INACTIVE_EMPLOYEE_UPDATE);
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
