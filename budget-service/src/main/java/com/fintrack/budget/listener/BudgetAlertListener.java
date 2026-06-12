package com.fintrack.budget.listener;

import com.fintrack.budget.config.KafkaConfig;
import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.entity.BudgetPeriod;
import com.fintrack.budget.entity.SpendingSnapshot;
import com.fintrack.budget.event.BudgetAlertEvent;
import com.fintrack.budget.event.TransactionCreatedEvent;
import com.fintrack.budget.event.TransactionCreatedEvent.TransactionType;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.budget.repository.SpendingSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class BudgetAlertListener {

    private static final Logger log = LoggerFactory.getLogger(BudgetAlertListener.class);

    private final BudgetRepository           budgetRepository;
    private final SpendingSnapshotRepository snapshotRepository;
    private final KafkaTemplate<String, BudgetAlertEvent> kafkaTemplate;

    public BudgetAlertListener(
            BudgetRepository budgetRepository,
            SpendingSnapshotRepository snapshotRepository,
            KafkaTemplate<String, BudgetAlertEvent> kafkaTemplate
    ) {
        this.budgetRepository   = budgetRepository;
        this.snapshotRepository = snapshotRepository;
        this.kafkaTemplate      = kafkaTemplate;
    }

    @KafkaListener(
        topics           = KafkaConfig.TRANSACTION_CREATED_TOPIC,
        groupId          = "budget-service-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void handleTransactionCreated(TransactionCreatedEvent event) {
        log.info("Received transaction event: id={}, user={}, type={}, category={}, amount={}",
                event.transactionId(), event.userId(), event.type(), event.category(), event.amount());

        if (event.type() != TransactionType.EXPENSE) {
            return;
        }

        List<Budget> budgets = budgetRepository
                .findAllByUserIdAndCategory(event.userId(), event.category());

        if (budgets.isEmpty()) {
            return;
        }

        for (Budget budget : budgets) {
            checkAndAlert(event, budget);
        }
    }

    private void checkAndAlert(TransactionCreatedEvent event, Budget budget) {
        LocalDate periodStart = getPeriodStart(event.date(), budget.getPeriod());

        SpendingSnapshot snapshot = snapshotRepository
                .findByUserIdAndCategoryAndPeriodAndPeriodStart(
                        event.userId(), event.category(), budget.getPeriod(), periodStart)
                .orElseGet(() -> {
                    SpendingSnapshot newSnapshot = new SpendingSnapshot(
                            event.userId(), event.category(),
                            budget.getPeriod(), periodStart
                    );
                    return snapshotRepository.save(newSnapshot);
                });

        snapshot.addSpending(event.amount());
        snapshotRepository.save(snapshot);

        log.debug("Spending snapshot updated: user={}, category={}, period={}, spent={}, limit={}",
                event.userId(), event.category(), budget.getPeriod(),
                snapshot.getSpentAmount(), budget.getLimitAmount());

        if (snapshot.getSpentAmount().compareTo(budget.getLimitAmount()) > 0) {
            log.warn("BUDGET EXCEEDED: user={}, category={}, spent={}, limit={}",
                    event.userId(), event.category(),
                    snapshot.getSpentAmount(), budget.getLimitAmount());

            BudgetAlertEvent alert = new BudgetAlertEvent(
                    budget.getId(),
                    event.userId(),
                    event.category(),
                    budget.getPeriod().name(),
                    budget.getLimitAmount(),
                    snapshot.getSpentAmount()
            );

            kafkaTemplate.send(KafkaConfig.BUDGET_ALERT_TOPIC, event.userId(), alert);
        }
    }

    private LocalDate getPeriodStart(LocalDate date, BudgetPeriod period) {
        return switch (period) {
            case WEEKLY  -> date.with(java.time.DayOfWeek.MONDAY);
            case MONTHLY -> date.withDayOfMonth(1);
            case YEARLY  -> date.withDayOfYear(1);
        };
    }
}
