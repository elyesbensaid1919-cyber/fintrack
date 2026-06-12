package com.fintrack.budget.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.CreateBudgetRequest;
import com.fintrack.budget.entity.BudgetPeriod;
import com.fintrack.budget.service.BudgetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BudgetController.class)
@TestPropertySource(properties = {
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9999/fake-jwks"
})
class BudgetControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean  private BudgetService budgetService;

    private final BudgetResponse fakeBudget = new BudgetResponse(
            UUID.randomUUID(), "user-abc", "Food",
            new BigDecimal("300.00"), BudgetPeriod.MONTHLY,
            Instant.now(), Instant.now()
    );

    @Test
    void getAll_withJwt_returns200() throws Exception {
        when(budgetService.getAllBudgets(any(Jwt.class))).thenReturn(List.of(fakeBudget));

        mockMvc.perform(get("/api/v1/budgets")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Food"))
                .andExpect(jsonPath("$[0].period").value("MONTHLY"));
    }

    @Test
    void create_validRequest_returns201() throws Exception {
        when(budgetService.createBudget(any(CreateBudgetRequest.class), any(Jwt.class)))
                .thenReturn(fakeBudget);

        mockMvc.perform(post("/api/v1/budgets")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new CreateBudgetRequest("Food", new BigDecimal("300"), BudgetPeriod.MONTHLY)
                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.limitAmount").value(300.00));
    }

    @Test
    void create_missingCategory_returns400() throws Exception {
        String badJson = """
                { "limitAmount": 300, "period": "MONTHLY" }
                """;
        mockMvc.perform(post("/api/v1/budgets")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(badJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anyEndpoint_noJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/budgets"))
                .andExpect(status().isUnauthorized());
    }
}
