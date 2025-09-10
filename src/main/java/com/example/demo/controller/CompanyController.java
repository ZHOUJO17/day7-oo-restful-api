package com.example.demo.controller;

import com.example.demo.pojo.Company;
import com.example.demo.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class CompanyController {
    @Autowired
    CompanyService companyService;

    @GetMapping("/companies")
    public List<Company> getAllCompanies(@RequestParam(required = false) Integer page,
                                         @RequestParam(required = false) Integer size) {
        return companyService.getAllCompanies(page,size);
    }

    @GetMapping("/companies/{id}")
    public Company getCompany(@PathVariable long id) {
        return companyService.getCompany(id);
    }

    @PostMapping("/companies")
    public ResponseEntity<Map<String, Long>> createCompany(@RequestBody Company company) {
        Map<String, Long> result = companyService.createCompany(company);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/companies/{id}")
    public Company updateCompany(@PathVariable long id, @RequestBody Company updatedCompany) {
        return companyService.updateCompany(id,updatedCompany);
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }
}