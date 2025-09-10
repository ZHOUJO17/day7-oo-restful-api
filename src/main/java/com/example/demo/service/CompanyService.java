package com.example.demo.service;

import com.example.demo.pojo.Company;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CompanyService {
    private List<Company> companies = new ArrayList<>();

    public List<Company> getCompanies() {
        return companies;
    }

    public void clearContext(){
        companies.clear();
    }

    public List<Company> getAllCompanies(Integer page, Integer size) {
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

    public Company getCompany(long id) {
        return companies.stream().filter(company -> company.getId() == id).findFirst().orElse(null);
    }

    public Map<String, Long> createCompany(Company company) {
        company.setId(companies.size() + 1);
        companies.add(company);
        return Map.of(
                "id",
                company.getId()
        );
    }

    public Company updateCompany(long id, Company updatedCompany) {
        Company company = companies.stream().filter(comp -> comp.getId() == id).findFirst().orElse(null);
        if (company != null) {
            company.setName(updatedCompany.getName());
        }
        return company;
    }

    public void deleteCompany(long id) {
        companies.removeIf(company -> company.getId() == id);
    }
}