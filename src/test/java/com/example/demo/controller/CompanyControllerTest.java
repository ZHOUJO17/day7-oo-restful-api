package com.example.demo.controller;

import com.example.demo.entity.Company;
import com.example.demo.entity.Employee;
import com.example.demo.repository.CompanyJpaRepository;
import com.example.demo.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CompanyControllerTest {

    @Autowired
    private CompanyJpaRepository companyJpaRepository;


    @Qualifier("employeeRepositoryDBImpl")
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        companyJpaRepository.deleteAll();
        employeeRepository.clear();
    }

    public long createCompany() throws Exception {
        String requestBody = "{\"name\":\"oocl\"}";
        return new ObjectMapper().readTree( mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void should_create_company_when_create_given_valid_company() throws Exception {
        String requestBody = "{\"name\":\"Spring Company\"}";
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());
    }

    @Test
    void should_return_company_when_get_by_id_given_valid_id() throws Exception {
        long existCompanyId = createCompany();

        mockMvc.perform(get("/companies/{id}", existCompanyId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(existCompanyId))
                .andExpect(jsonPath("$.name").value("oocl"));
    }

    @Test
    void should_get_all_companies_when_get_given_no_parameters() throws Exception {
        mockMvc.perform(get("/companies").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void should_get_companies_with_pagination_when_get_given_page_and_size() throws Exception {
        mockMvc.perform(get("/companies").param("page", "1").param("size", "5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void should_update_company_when_update_given_valid_id_and_company() throws Exception {
        long existCompanyId = createCompany();

        String updateBody = "{\"name\":\"Updated Spring Company\"}";
        mockMvc.perform(put("/companies/{id}", existCompanyId).contentType(MediaType.APPLICATION_JSON).content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Spring Company"));
    }

    @Test
    void should_delete_company_when_delete_given_valid_id() throws Exception {
        String requestBody = "{\"name\":\"Spring Company\"}";
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_get_404_when_get_company_with_invalid_id() throws Exception {
        mockMvc.perform(get("/companies/{id}", 999).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }


    @Test
    void should_handle_pagination_when_get_all_with_pagination() throws Exception {
        for (int i = 1; i <= 15; i++) {
            String requestBody = String.format("{\"name\":\"Company%d\"}", i);
            mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/companies").param("page", "1").param("size", "5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }


    @Test
    void should_return_company_with_employees() throws Exception {
        Company company = new Company();
        company.setName("OOCL");
        Company savedCompany = companyJpaRepository.save(company);
        long companyId = savedCompany.getId();

        Employee employee = new Employee();
        employee.setAge(30);
        employee.setSalary(80000);

        employeeRepository.createEmployee(employee);

        mockMvc.perform(get("/companies/" + companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(companyId))
                .andExpect(jsonPath("$.name").value("OOCL"));
    }
}