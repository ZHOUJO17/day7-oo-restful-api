package com.example.demo.controller;

import com.example.demo.service.EmployeeService;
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
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService.clearContext();
    }

    @Test
    void should_create_employee_when_post_given_a_valid_body() throws Exception {
        String requestBody = """
                {
                    "name":"Jonny",
                    "age":18,
                    "gender":"Male",
                    "salary":9000.0
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.activeStatus").value(true));
    }

    @Test
    void should_get_employee_when_get_given_a_employee_id() throws Exception {
        String requestBody = """
                {
                    "name":"Jonny",
                    "age":18,
                    "gender":"Male",
                    "salary":9000.0
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/employees/{id}",1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Jonny"))
                .andExpect(jsonPath("$.age").value(18))
                .andExpect(jsonPath("$.gender").value("Male"))
                .andExpect(jsonPath("$.salary").value(9000.0))
                .andExpect(jsonPath("$.activeStatus").value(true));
    }

    @Test
    void should_get_all_employees_when_get_given_no_parameters() throws Exception {
        mockMvc.perform(get("/employees").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void should_get_male_employees_when_get_given_gender_male() throws Exception {
        mockMvc.perform(get("/employees").param("gender", "male").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void should_update_employee_when_put_given_valid_employee_data() throws Exception {
        String requestBody = """
                {
                    "name":"Jonny",
                    "age":18,
                    "gender":"Male",
                    "salary":9000.0
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        String updateBody = """
                {
                    "age":25,
                    "salary":12000.0
                }
                """;
        mockMvc.perform(put("/employees/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(25))
                .andExpect(jsonPath("$.salary").value(12000.0));
    }

    @Test
    void should_delete_employee_when_delete_given_employee_id() throws Exception {
        String requestBody = """
                {
                    "name":"Jonny",
                    "age":18,
                    "gender":"Male",
                    "salary":9000.0
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/employees/{id}", 1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeStatus").value(false));
    }

    @Test
    void should_return_correct_employees_when_get_with_pagination() throws Exception {
        for (int i = 1; i <= 10; i++) {
            String requestBody = """
                    {
                        "name":"Employee%d",
                        "age":%d,
                        "gender":"Male",
                        "salary":%d.0
                    }
                    """.formatted(i, 31, 20010);
            mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/employees").param("page", "1").param("size", "5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].name").value("Employee1"))
                .andExpect(jsonPath("$[4].name").value("Employee5"));

        mockMvc.perform(get("/employees").param("page", "2").param("size", "5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].name").value("Employee6"))
                .andExpect(jsonPath("$[4].name").value("Employee10"));
    }

    @Test
    void should_get_404_when_get_given_invalid_id() throws Exception {
        mockMvc.perform(get("/employees/{id}",1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_get_400_when_post_given_invalid_age_and_salary_of_employee() throws Exception {
        String requestBody = """
                    {
                        "name":"Test Employee",
                        "age":31,
                        "gender":"Male",
                        "salary":19000
                    }
                    """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_get_true_active_status_when_post_given_new_employee() throws Exception {
        String requestBody = """
                {
                    "name":"Test Employee",
                    "age":25,
                    "gender":"Male",
                    "salary":22000
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activeStatus").value(true));
    }

    @Test
    void should_get_false_active_status_when_delete_given_valid_id() throws Exception {
        String requestBody = """
                {
                    "name":"Test Employee",
                    "age":25,
                    "gender":"Male",
                    "salary":22000
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activeStatus").value(true));

        mockMvc.perform(delete("/employees/{id}",1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeStatus").value(false));

        mockMvc.perform(get("/employees/{id}",1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeStatus").value(false));
    }

    @Test
    void should_get_400_when_put_given_inactive_employee() throws Exception {
        String requestBody = """
                {
                    "name":"Test Employee",
                    "age":25,
                    "gender":"Male",
                    "salary":22000
                }
                """;
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/employees/{id}",1).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        String updateBody = """
                {
                    "age":30,
                    "salary":25000
                }
                """;
        mockMvc.perform(put("/employees/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(updateBody))
                .andExpect(status().isBadRequest());
    }

}