package com.fintrack.budget.listener;

import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.entity.BudgetPeriod;
import com.fintrack.budget.entity.SpendingSnapshot;
import com.fintrack.budget.event.BudgetAlertEvent;
import com.fintrack.budget.event.TransactionCreatedEvent;
import com.fintrack.budget.event.TransactionCreatedEvent.TransactionType;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.budget.repository.SpendingSnapshotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the Kafka listener — the core of the event-driven logic.
 *
 * We test the business rules directly by calling handleTransactionCreated()
 * as a plain method — no Kafka broker, no Spring context needed.
 */
@ExtendWith(MockitoExtension.class)
class BudgetAlertListenerTest {

    @Mock private BudgetRepository           budgetRepository;
    @Mock private SpendingSnapshotRepository snapshotRepository;
    @Mock private KafkaTemplate<String, BudgetAlertEvent> kafkaTemplate;

    @InjectMocks private BudgetAlertListener listener;

    private Budget foodBudget;
    private final String userId = "user-abc";

    @BeforeEach
    void setUp() {
        foodBudget = new Budget(userId, "Food", new BigDecimal("300.00"), BudgetPeriod.MONTHLY);
    }

    // ── Helper to build a transaction event ───────────────────────────────────

    private TransactionCreatedEvent expenseEvent(BigDecimal amount, LocalDate date) {
        return new TransactionCreatedEvent(
                UUID.randomUUID(), userId, amount, TransactionType.EXPENSE, "Food", date
        );
    }

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test
    void incomeEvent_isIgnoredEntirely() {
        TransactionCreatedEvent income = new TransactionCreatedEvent(
                UUID.randomUUID(), userId, new BigDecimal("1000"),
                TransactionType.INCOME, "Salary", LocalDate.now()
        );

        listener.handleTransactionCreated(income);

        // Budget and snapshot repos must NOT be touched for INCOME events
        verifyNoInteractions(budgetRepository, snapshotRepository, kafkaTemplate);
    }

    @Test
    void expenseEvent_noMatchingBudget_noAlertPublished() {
        // No budget rules for this user/category
        when(budgetRepository.findAllByUserIdAndCategory(userId, "Food")).thenReturn(List.of());

        listener.handleTransactionCreated(expenseEvent(new BigDecimal("50"), LocalDate.now()));

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void expenseEvent_belowLimit_snapshotUpdated_noAlertPublished() {
        // Arrange: existing snapshot with $120 spent, budget limit is $300
        LocalDate periodStart = LocalDate.now().withDayOfMonth(1);
        SpendingSnapshot snapshot = new SpendingSnapshot(userId, "Food", BudgetPeriod.MONTHLY, periodStart);
        snapshot.addSpending(new BigDecimal("120.00"));

        when(budgetRepository.findAllByUserIdAndCategory(userId, "Food"))
                .thenReturn(List.of(foodBudget));
        when(snapshotRepository.findByUserIdAndCategoryAndPeriodAndPeriodStart(
                userId, "Food", BudgetPeriod.MONTHLY, periodStart))
                .thenReturn(Optional.of(snapshot));
        when(snapshotRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // New expense: $50 — total becomes $170, still under $300 limit
        listener.handleTransactionCreated(expenseEvent(new BigDecimal("50.00"), LocalDate.now()));

        // Snapshot saved but NO alert published
        verify(snapshotRepository).save(snapshot);
        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void expenseEvent_exceedsLimit_alertPublished() {
        // Arrange: $280 already spent, limit is $300
        LocalDate periodStart = LocalDate.now().withDayOfMonth(1);
        SpendingSnapshot snapshot = new SpendingSnapshot(userId, "Food", BudgetPeriod.MONTHLY, periodStart);
        snapshot.addSpending(new BigDecimal("280.00"));

        when(budgetRepository.findAllByUserIdAndCategory(userId, "Food"))
                .thenReturn(List.of(foodBudget));
        when(snapshotRepository.findByUserIdAndCategoryAndPeriodAndPeriodStart(
                userId, "Food", BudgetPeriod.MONTHLY, periodStart))
                .thenReturn(Optional.of(snapshot));
        when(snapshotRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // New expense: $50 — total becomes $330, exceeds $300 limit
        listener.handleTransactionCreated(expenseEvent(new BigDecimal("50.00"), LocalDate.now()));

        // Capture the alert event that was published
        ArgumentCaptor<BudgetAlertEvent> alertCaptor = ArgumentCaptor.forClass(BudgetAlertEvent.class);
        verify(kafkaTemplate).send(eq("budget.alert"), eq(userId), alertCaptor.capture());

        BudgetAlertEvent alert = alertCaptor.getValue();
        assertThat(alert.userId()).isEqualTo(userId);
        assertThat(alert.category()).isEqualTo("Food");
        assertThat(alert.period()).isEqualTo("MONTHLY");
        assertThat(alert.limitAmount()).isEqualByComparingTo("300.00");
        assertThat(alert.spentAmount()).isEqualByComparingTo("330.00");
    }

    @Test
    void expenseEvent_noExistingSnapshot_createsNewOne() {
        // First expense ever in this category/period — no snapshot row yet
        LocalDate periodStart = LocalDate.now().withDayOfMonth(1);

        when(budgetRepository.findAllByUserIdAndCategory(userId, "Food"))
                .thenReturn(List.of(foodBudget));
        when(snapshotRepository.findByUserIdAndCategoryAndPeriodAndPeriodStart(
                userId, "Food", BudgetPeriod.MONTHLY, periodStart))
                .thenReturn(Optional.empty());   // ← no existing snapshot
        when(snapshotRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Small expense — well under limit
        listener.handleTransactionCreated(expenseEvent(new BigDecimal("10.00"), LocalDate.now()));

        // A new snapshot was saved (called twice: once for create, once after addSpending)
        verify(snapshotRepository, times(2)).save(any(SpendingSnapshot.class));
        verifyNoInteractions(kafkaTemplate);
    }
}
