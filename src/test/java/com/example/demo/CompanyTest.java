package com.example.demo;

import com.example.demo.service.CompanyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.example.demo.controller.CompanyController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CompanyTest {

    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private CompanyService companyService;

    @BeforeEach
    void setUp() {
        companyService.clearContext();
    }

    @Test
    void should_create_company_when_post_given_a_valid_body() throws Exception {
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void should_get_company_when_get_given_a_company_id() throws Exception {
        // First create a company
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        // Then get the company
        mockMvc.perform(get("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Spring Company"));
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
    void should_update_company_when_put_given_valid_company_data() throws Exception {
        // First create a company
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        // Then update the company
        String updateBody = """
                {
                    "name":"Updated Spring Company"
                }
                """;
        mockMvc.perform(put("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Spring Company"));
    }

    @Test
    void should_delete_company_when_delete_given_company_id() throws Exception {
        // First create a company
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        // Then delete the company
        mockMvc.perform(delete("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }
}