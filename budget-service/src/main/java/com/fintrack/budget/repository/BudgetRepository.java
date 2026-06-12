package com.fintrack.budget.repository;

import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.entity.BudgetPeriod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    List<Budget> findAllByUserId(String userId);

    Optional<Budget> findByIdAndUserId(UUID id, String userId);

    boolean existsByIdAndUserId(UUID id, String userId);

    /**
     * Used by the Kafka listener to find all budget rules for a given
     * user + category combination.
     *
     * Example: transaction arrives for user-abc / Food / EXPENSE
     * → find all budget rules for user-abc on "Food"
     * → check each period's snapshot against its limit
     */
    List<Budget> findAllByUserIdAndCategory(String userId, String category);
}
