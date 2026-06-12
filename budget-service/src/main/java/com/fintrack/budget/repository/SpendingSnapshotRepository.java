package com.fintrack.budget.repository;

import com.fintrack.budget.entity.BudgetPeriod;
import com.fintrack.budget.entity.SpendingSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface SpendingSnapshotRepository extends JpaRepository<SpendingSnapshot, UUID> {

    /**
     * Finds the snapshot for a specific user/category/period/window.
     *
     * Example: "How much has user-abc spent on Food in the MONTHLY window starting 2024-06-01?"
     *
     * If no row found → this is the first expense in this window → create a new snapshot.
     */
    Optional<SpendingSnapshot> findByUserIdAndCategoryAndPeriodAndPeriodStart(
            String userId,
            String category,
            BudgetPeriod period,
            LocalDate periodStart
    );
}
