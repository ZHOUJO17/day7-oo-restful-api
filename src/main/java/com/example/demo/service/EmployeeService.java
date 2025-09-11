package com.example.demo.service;

import com.example.demo.constant.EmployeeErrorMessage;
import com.example.demo.dto.UpdatedEmployeeDTO;
import com.example.demo.exception.*;
import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.BeanProperty;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.example.demo.constant.EmployeeErrorMessage.EMPLOYEE_EXIST;

@Service
public class EmployeeService {
    @Qualifier("employeeRepositoryDBImpl")
    @Autowired
    private EmployeeRepository employeeRepository;


    public Map<String, Object> createEmployee(Employee employee) {
        if (employee.getAge() < 18) {
            throw new IllegalAgeException(EmployeeErrorMessage.INVALID_AGE);
        }
        if (employee.getAge() >= 30 && employee.getSalary() < 20000) {
            throw new IllegalAgeAndSalaryException(EmployeeErrorMessage.INVALID_AGE_SALARY_COMBINATION);
        }

        if (employeeRepository.findByGenderAndName(employee.getGender(),employee.getName()) != null) {
            throw new EmployeeExistException(EMPLOYEE_EXIST);
        }

        return employeeRepository.createEmployee(employee);
    }

    public Employee getEmployee(Long id) {
        Employee employee = employeeRepository.getEmployee(id);
        if (employee == null) {
            throw new IdNotExistException(String.format(EmployeeErrorMessage.EMPLOYEE_NOT_FOUND, id));
        }
        return employee;
    }

    public List<Employee> getAllEmployees(String gender, Integer page, Integer size) {
        return employeeRepository.getAllEmployees(gender, page, size);
    }

    public void updateEmployee(long id, UpdatedEmployeeDTO updatedEmployee) {
        Employee existingEmployee = getEmployee(id);


        if (!existingEmployee.isActiveStatus()) {
            throw new InactiveEmployeeException(EmployeeErrorMessage.INACTIVE_EMPLOYEE_UPDATE);
        }

        BeanUtils.copyProperties(updatedEmployee,existingEmployee);


        employeeRepository.updateEmployee(id,existingEmployee);
    }

    public void deleteEmployee(long id) {
        Employee employee = getEmployee(id);

        employee.setActiveStatus(false);

        employeeRepository.updateEmployee(id,employee);
    }

}
