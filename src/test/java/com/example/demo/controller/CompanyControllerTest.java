package com.example.demo.controller;

import com.example.demo.service.CompanyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CompanyControllerTest {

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
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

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
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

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
        String requestBody = """
                {
                    "name":"Spring Company"
                }
                """;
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
    void should_create_multiple_companies_and_verify_ids() throws Exception {
        String requestBody1 = """
                {
                    "name":"First Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        String requestBody2 = """
                {
                    "name":"Second Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(get("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("First Company"));

        mockMvc.perform(get("/companies/{id}", 2).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Second Company"));
    }

    @Test
    void should_return_correct_companies_when_get_with_pagination() throws Exception {
        for (int i = 1; i <= 10; i++) {
            String requestBody = """
                    {
                        "name":"Company%d"
                    }
                    """.formatted(i);
            mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/companies").param("page", "1").param("size", "5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].name").value("Company1"))
                .andExpect(jsonPath("$[4].name").value("Company5"));

        mockMvc.perform(get("/companies").param("page", "2").param("size", "5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].name").value("Company6"))
                .andExpect(jsonPath("$[4].name").value("Company10"));
    }

    @Test
    void should_update_only_provided_fields() throws Exception {
        String requestBody = """
                {
                    "name":"Original Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        String updateBody = """
                {
                    "name":"Partially Updated Company"
                }
                """;
        mockMvc.perform(put("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Partially Updated Company"));
    }



    @Test
    void should_perform_complete_company_crud_operations() throws Exception {
        String createBody = """
                {
                    "name":"CRUD Test Company"
                }
                """;
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(get("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("CRUD Test Company"));

        String updateBody = """
                {
                    "name":"Updated CRUD Test Company"
                }
                """;
        mockMvc.perform(put("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated CRUD Test Company"));

        mockMvc.perform(get("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated CRUD Test Company"));

        mockMvc.perform(delete("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/companies/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

}