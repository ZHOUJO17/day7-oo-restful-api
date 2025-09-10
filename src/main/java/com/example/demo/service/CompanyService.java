package com.example.demo.service;

import com.example.demo.constant.CompanyErrorMessage;
import com.example.demo.exception.IdNotExistException;
import com.example.demo.pojo.Company;
import com.example.demo.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CompanyService {
    @Autowired
    private CompanyRepository companyRepository;

    public void clearContext(){
        companyRepository.clearContext();
    }

    public List<Company> getAllCompanies(Integer page, Integer size) {
        return companyRepository.getAllCompanies(page,size);
    }

    public Company getCompany(long id) {
        Company company = companyRepository.getCompany(id);
        if(company == null) {
            throw new IdNotExistException(CompanyErrorMessage.COMPANY_NOT_FOUND);
        }

       return company;
    }

    public Map<String, Long> createCompany(Company company) {
        return companyRepository.createCompany(company);
    }

    public Company updateCompany(long id, Company updatedCompany) {
        return companyRepository.updateCompany(id,updatedCompany);
    }

    public void deleteCompany(long id) {
        companyRepository.deleteCompany(id);
    }
}