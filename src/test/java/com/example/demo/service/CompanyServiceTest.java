package com.example.demo.service;

import com.example.demo.pojo.Company;
import com.example.demo.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class CompanyServiceTest {

    @Mock
    CompanyRepository companyRepository;
    @InjectMocks
    CompanyService companyService;

    @Test
    void should_create_company_successfully() {
        // Given
        Company company = new Company();
        company.setName("Test Company");
        
        Map<String, Long> expectedResult = new HashMap<>();
        expectedResult.put("id", 1L);
        
        when(companyRepository.createCompany(any(Company.class))).thenReturn(expectedResult);
        
        // When
        Map<String, Long> result = companyService.createCompany(company);
        
        // Then
        assertEquals(1L, result.get("id"));
        verify(companyRepository, times(1)).createCompany(company);
    }

    @Test
    void should_get_company_by_id_successfully() {
        // Given
        long companyId = 1L;
        Company expectedCompany = new Company();
        expectedCompany.setId(companyId);
        expectedCompany.setName("Test Company");
        
        when(companyRepository.getCompany(companyId)).thenReturn(expectedCompany);
        
        // When
        Company result = companyService.getCompany(companyId);
        
        // Then
        assertEquals(companyId, result.getId());
        assertEquals("Test Company", result.getName());
        verify(companyRepository, times(1)).getCompany(companyId);
    }

    @Test
    void should_get_all_companies_without_pagination() {
        // Given
        List<Company> expectedCompanies = Arrays.asList(
            createCompany(1L, "Company 1"),
            createCompany(2L, "Company 2")
        );
        
        when(companyRepository.getAllCompanies(null,null)).thenReturn(expectedCompanies);
        
        // When
        List<Company> result = companyService.getAllCompanies(null, null);
        
        // Then
        assertEquals(2, result.size());
        assertEquals("Company 1", result.get(0).getName());
        assertEquals("Company 2", result.get(1).getName());
        verify(companyRepository, times(1)).getAllCompanies(null,null);
    }

    @Test
    void should_get_companies_with_pagination() {
        // Given
        List<Company> expectedCompanies = Arrays.asList(
            createCompany(1L, "Company 1"),
            createCompany(2L, "Company 2")
        );
        
        when(companyRepository.getAllCompanies(1, 2)).thenReturn(expectedCompanies);
        
        // When
        List<Company> result = companyService.getAllCompanies(1, 2);
        
        // Then
        assertEquals(2, result.size());
        verify(companyRepository, times(1)).getAllCompanies(1, 2);
    }

    @Test
    void should_update_company_successfully() {
        // Given
        long companyId = 1L;
        Company existingCompany = createCompany(companyId, "Original Company");
        Company updatedCompany = new Company();
        updatedCompany.setName("Updated Company");
        
        Company expectedResult = createCompany(companyId, "Updated Company");
        
        when(companyRepository.getCompany(companyId)).thenReturn(existingCompany);
        when(companyRepository.updateCompany(eq(companyId), any(Company.class))).thenReturn(expectedResult);
        
        // When
        Company result = companyService.updateCompany(companyId, updatedCompany);
        
        // Then
        assertEquals("Updated Company", result.getName());
        verify(companyRepository, times(1)).updateCompany(companyId, updatedCompany);
    }

    @Test
    void should_delete_company_successfully() {
        // Given
        long companyId = 1L;
        Company existingCompany = createCompany(companyId, "Test Company");
        
        when(companyRepository.getCompany(companyId)).thenReturn(existingCompany);
        
        // When
        companyService.deleteCompany(companyId);
        
        // Then
        verify(companyRepository, times(1)).deleteCompany(companyId);
    }

    @Test
    void should_throw_exception_when_get_company_with_invalid_id() {
        // Given
        long invalidId = 999L;
        when(companyRepository.getCompany(invalidId)).thenReturn(null);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            companyService.getCompany(invalidId);
        });
    }

    private Company createCompany(long id, String name) {
        Company company = new Company();
        company.setId(id);
        company.setName(name);
        return company;
    }

}
