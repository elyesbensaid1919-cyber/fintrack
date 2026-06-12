package com.fintrack.budget.service;

import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.CreateBudgetRequest;
import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.entity.BudgetPeriod;
import com.fintrack.budget.exception.BudgetNotFoundException;
import com.fintrack.budget.repository.BudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock private BudgetRepository budgetRepository;
    @InjectMocks private BudgetService budgetService;

    private Jwt mockJwt;

    @BeforeEach
    void setUp() {
        mockJwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("user-abc")
                .claims(c -> c.putAll(Map.of("email", "test@fintrack.dev")))
                .build();
    }

    @Test
    void getAllBudgets_returnsBudgetsForCurrentUser() {
        Budget b1 = new Budget("user-abc", "Food",  new BigDecimal("300"), BudgetPeriod.MONTHLY);
        Budget b2 = new Budget("user-abc", "Rent",  new BigDecimal("800"), BudgetPeriod.MONTHLY);
        when(budgetRepository.findAllByUserId("user-abc")).thenReturn(List.of(b1, b2));

        List<BudgetResponse> result = budgetService.getAllBudgets(mockJwt);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(BudgetResponse::category)
                .containsExactlyInAnyOrder("Food", "Rent");
    }

    @Test
    void createBudget_savesAndReturnsBudget() {
        CreateBudgetRequest request = new CreateBudgetRequest("Coffee", new BigDecimal("20"), BudgetPeriod.WEEKLY);
        Budget saved = new Budget("user-abc", "Coffee", new BigDecimal("20"), BudgetPeriod.WEEKLY);
        when(budgetRepository.save(any(Budget.class))).thenReturn(saved);

        BudgetResponse result = budgetService.createBudget(request, mockJwt);

        assertThat(result.category()).isEqualTo("Coffee");
        assertThat(result.period()).isEqualTo(BudgetPeriod.WEEKLY);
        assertThat(result.limitAmount()).isEqualByComparingTo("20");
    }

    @Test
    void getBudget_wrongOwner_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        when(budgetRepository.findByIdAndUserId(id, "user-abc")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.getBudget(id, mockJwt))
                .isInstanceOf(BudgetNotFoundException.class);
    }
}
