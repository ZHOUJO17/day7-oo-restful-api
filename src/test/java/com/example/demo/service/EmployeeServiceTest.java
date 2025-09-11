package com.example.demo.service;

import com.example.demo.constant.EmployeeErrorMessage;
import com.example.demo.dto.UpdatedEmployeeDTO;
import com.example.demo.exception.IdNotExistException;
import com.example.demo.exception.IllegalAgeAndSalaryException;
import com.example.demo.exception.IllegalAgeException;
import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@ExtendWith(SpringExtension.class)
public class EmployeeServiceTest {


    @Mock
    EmployeeRepository employeeRepository;
    @InjectMocks
    EmployeeService employeeService;

    @Test
    void should_not_create_when_post_given_invalid_employee(){
        Employee employee = new Employee(1,"Jonny",17,9000.0,"Male");
        IllegalAgeException exception = assertThrows(IllegalAgeException.class,()->{
            employeeService.createEmployee(employee);
        });
        assertEquals(EmployeeErrorMessage.INVALID_AGE, exception.getMessage());
    }

    @Test
    void should_get_exception_when_get_given_invalid_id(){
        when(employeeRepository.getEmployee((long)1)).thenReturn(null);
        IdNotExistException exception = assertThrows(IdNotExistException.class,()->{
            employeeService.getEmployee((long)1);
        });
        assertEquals(String.format(EmployeeErrorMessage.EMPLOYEE_NOT_FOUND, 1), exception.getMessage());
    }

    @Test
    void should_get_exception_when_post_given_invalid_age_and_salary(){
        IllegalAgeAndSalaryException exception = assertThrows(IllegalAgeAndSalaryException.class,()->{
            Employee employee = new Employee();
            employee.setAge(35);
            employee.setSalary(19000);
            employeeService.createEmployee(employee);
        });
        assertEquals(EmployeeErrorMessage.INVALID_AGE_SALARY_COMBINATION, exception.getMessage());
    }

    @Test
    void should_get_true_active_status_when_post_given_new_employee(){
        Employee employee = new Employee();
        employee.setActiveStatus(true);
        when(employeeRepository.createEmployee(any())).thenReturn(new ObjectMapper().convertValue(employee,Map.class));
        Employee employee1 = new Employee();
        employee1.setSalary(20010);
        employee1.setAge(35);
        assertTrue((Boolean) employeeService.createEmployee(employee1).get("activeStatus"));
        verify(employeeRepository,times(1)).createEmployee(any());
    }

    @Test
    void should_get_false_active_status_when_delete_given_valid_id() {
        Employee employee = new Employee();
        employee.setAge(30);
        when(employeeRepository.getEmployee((long)1)).thenReturn(employee);
        employeeService.deleteEmployee(1);
        ArgumentCaptor<Employee> employeeArgumentCaptorCaptor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository,times(1)).updateEmployee(eq(1L),employeeArgumentCaptorCaptor.capture());
        assertFalse(employeeArgumentCaptorCaptor.getValue().isActiveStatus());
    }

    @Test
    void should_throw_exception_when_update_inactive_employee() {
        Employee inactiveEmployee = new Employee();
        inactiveEmployee.setId(1);
        inactiveEmployee.setActiveStatus(false);

        when(employeeRepository.getEmployee(1L)).thenReturn(inactiveEmployee);

        UpdatedEmployeeDTO updateEmployee = new UpdatedEmployeeDTO();
        updateEmployee.setAge(30);
        updateEmployee.setSalary(25000);

        assertThrows(Exception.class, () -> {
            employeeService.updateEmployee(1, updateEmployee);
        });
    }

    @Test
    void should_throw_exception_when_create_employee_over_30_with_low_salary() {
        Employee employee = new Employee();
        employee.setAge(35);
        employee.setSalary(15000); // Below 20000
        employee.setName("Test Employee");
        employee.setGender("Male");
        
        IllegalAgeAndSalaryException exception = assertThrows(IllegalAgeAndSalaryException.class, () -> {
            employeeService.createEmployee(employee);
        });
        assertEquals(EmployeeErrorMessage.INVALID_AGE_SALARY_COMBINATION, exception.getMessage());
    }




}
