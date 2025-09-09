package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class CompanyController {
    private List<Company> companies = new ArrayList<>();

    public List<Company> getCompanies() {
        return companies;
    }

    @GetMapping("/companies")
    public List<Company> getAllCompanies(@RequestParam(required = false) Integer page,
                                        @RequestParam(required = false) Integer size) {
        List<Company> result = companies;
        
        // Apply pagination if provided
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

    @GetMapping("/companies/{id}")
    public Company getCompany(@PathVariable long id) {
        return companies.stream().filter(company -> company.id == id).findFirst().orElse(null);
    }

    @PostMapping("/companies")
    public ResponseEntity<Map<String, Long>> createCompany(@RequestBody Company company) {
        company.setId(companies.size() + 1);
        companies.add(company);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id",
                company.id
        ));
    }

    @PutMapping("/companies/{id}")
    public Company updateCompany(@PathVariable long id, @RequestBody Company updatedCompany) {
        Company company = companies.stream().filter(comp -> comp.id == id).findFirst().orElse(null);
        if (company != null) {
            company.setName(updatedCompany.getName());
        }
        return company;
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable long id) {
        companies.removeIf(company -> company.id == id);
        return ResponseEntity.noContent().build();
    }

    public static class Company {
        private long id;
        private String name;

        public Company() {}

        public Company(long id, String name) {
            this.id = id;
            this.name = name;
        }

        public long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public void setId(long id) {
            this.id = id;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}