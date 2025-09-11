package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public interface  EmployeeJpaRepository extends JpaRepository<Employee, Long> {

    Employee findByGenderAndName(String gender, String name);

    Page<Employee> findByGenderIgnoreCase(String gender, Pageable pageable);
}
