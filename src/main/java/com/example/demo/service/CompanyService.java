package com.example.demo.service;

import com.example.demo.constant.CompanyErrorMessage;
import com.example.demo.entity.Employee;
import com.example.demo.exception.IdNotExistException;
import com.example.demo.entity.Company;
import com.example.demo.repository.CompanyJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CompanyService {
    @Autowired
    private CompanyJpaRepository companyJpaRepository;

    public List<Company> getAllCompanies(Integer page, Integer size) {
        return companyJpaRepository.findAll(PageRequest.of(page != null ? page : 0, size != null ? size : 10)).getContent();
    }

    public Company getCompany(long id) {
        return companyJpaRepository.findById((int) id).orElseThrow(() -> new IdNotExistException(CompanyErrorMessage.COMPANY_NOT_FOUND));
    }

    public Map<String, Long> createCompany(Company company) {
        companyJpaRepository.save(company);
        return Map.of("id", company.getId());
    }

    public Company updateCompany(long id, Company updatedCompany) {
        updatedCompany.setId(id);
        return companyJpaRepository.save(updatedCompany);
    }

    public void deleteCompany(long id) {
        companyJpaRepository.deleteById((int) id);
    }
}