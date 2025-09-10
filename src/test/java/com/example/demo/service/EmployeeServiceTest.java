package com.example.demo.service;

import com.example.demo.constant.EmployeeErrorMessage;
import com.example.demo.exception.IdNotExistException;
import com.example.demo.exception.IllegalAgeAndSalaryException;
import com.example.demo.exception.IllegalAgeException;
import com.example.demo.pojo.Employee;
import com.example.demo.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.stubbing.OngoingStubbing;
import org.springframework.http.MediaType;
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

    @BeforeEach
    void setUp(){
        employeeService.clearContext();
    }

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
            employeeService.getEmployee(1);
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
    void should_get_false_active_status_when_delete_given_valid_id() throws Exception {
        Employee employee = new Employee();
        employee.setAge(25);
        employee.setSalary(22000);
        employee.setName("Test Employee");
        employee.setGender("Male");

        when(employeeRepository.createEmployee(any())).thenReturn(new ObjectMapper().convertValue(employee,Map.class));
        when(employeeRepository.getEmployee(1L)).thenReturn(employee);

        Employee deletedEmployee = new Employee();
        deletedEmployee.setActiveStatus(false);
        when(employeeRepository.updateEmployee(eq(1L), any())).thenReturn(deletedEmployee);

        employeeService.createEmployee(employee);
        Employee result = employeeService.deleteEmployee(1);
        assertFalse(result.isActiveStatus());
    }

    @Test
    void should_throw_exception_when_update_inactive_employee() {
        Employee inactiveEmployee = new Employee();
        inactiveEmployee.setId(1);
        inactiveEmployee.setActiveStatus(false);

        when(employeeRepository.getEmployee(1L)).thenReturn(inactiveEmployee);

        Employee updateEmployee = new Employee();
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
