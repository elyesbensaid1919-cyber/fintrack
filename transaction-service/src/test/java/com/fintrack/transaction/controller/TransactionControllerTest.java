package com.fintrack.transaction.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fintrack.transaction.dto.CreateTransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.entity.TransactionType;
import com.fintrack.transaction.exception.TransactionNotFoundException;
import com.fintrack.transaction.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@TestPropertySource(properties = {
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9999/fake-jwks"
})
class TransactionControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean  private TransactionService transactionService;

    private ObjectMapper objectMapper;
    private TransactionResponse fakeTransaction;
    private UUID fakeId;

    @BeforeEach
    void setUp() {
        // Register JavaTimeModule so ObjectMapper handles LocalDate and Instant
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        fakeId = UUID.randomUUID();
        fakeTransaction = new TransactionResponse(
                fakeId, "user-abc", new BigDecimal("50.00"),
                TransactionType.EXPENSE, "Food", "Lunch",
                LocalDate.now(), Instant.now(), Instant.now()
        );
    }

    @Test
    void getAll_withJwt_returns200AndList() throws Exception {
        when(transactionService.getAllTransactions(any(Jwt.class))).thenReturn(List.of(fakeTransaction));

        mockMvc.perform(get("/api/v1/transactions")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Food"))
                .andExpect(jsonPath("$[0].amount").value(50.00));
    }

    @Test
    void create_withValidBody_returns201() throws Exception {
        when(transactionService.createTransaction(any(CreateTransactionRequest.class), any(Jwt.class)))
                .thenReturn(fakeTransaction);

        CreateTransactionRequest request = new CreateTransactionRequest(
                new BigDecimal("50.00"), TransactionType.EXPENSE,
                "Food", "Lunch", LocalDate.now()
        );

        mockMvc.perform(post("/api/v1/transactions")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())    // 201
                .andExpect(jsonPath("$.id").value(fakeId.toString()));
    }

    @Test
    void create_withMissingAmount_returns400() throws Exception {
        // amount is null — violates @NotNull
        String badJson = """
                {
                  "type": "EXPENSE",
                  "category": "Food",
                  "date": "2024-06-01"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(badJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOne_notFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(transactionService.getTransaction(eq(id), any(Jwt.class)))
                .thenThrow(new TransactionNotFoundException(id));

        mockMvc.perform(get("/api/v1/transactions/" + id)
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_success_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/transactions/" + fakeId)
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isNoContent());  // 204
    }

    @Test
    void anyEndpoint_withoutJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isUnauthorized());
    }
}
