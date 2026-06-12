package com.fintrack.budget.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * SpendingSnapshot — a running total of EXPENSE transactions for a
 * user/category/period window, maintained by the Kafka listener.
 *
 * Why this table exists:
 *   When a transaction.created event arrives, we need to know:
 *   "How much has user-abc spent on Food this month so far?"
 *
 *   We can't query transaction-service's database (different service, different DB).
 *   Instead we maintain our own local snapshot: every EXPENSE event increments
 *   the spent_amount for the matching window. When the window ends (month changes),
 *   a new row is created for the new period.
 *
 * Example rows:
 *   user-abc | Food | MONTHLY | 2024-06-01 | 120.00  ← $120 spent on food this June
 *   user-abc | Food | MONTHLY | 2024-05-01 |  85.50  ← May is over, archived
 */
@Entity
@Table(name = "spending_snapshots")
public class SpendingSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false, length = 100)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BudgetPeriod period;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;      // First day of the current window (e.g. 2024-06-01)

    @Column(name = "spent_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal spentAmount = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SpendingSnapshot() {}

    public SpendingSnapshot(String userId, String category, BudgetPeriod period, LocalDate periodStart) {
        this.userId      = userId;
        this.category    = category;
        this.period      = period;
        this.periodStart = periodStart;
    }

    public UUID         getId()          { return id; }
    public String       getUserId()      { return userId; }
    public String       getCategory()    { return category; }
    public BudgetPeriod getPeriod()      { return period; }
    public LocalDate    getPeriodStart() { return periodStart; }
    public BigDecimal   getSpentAmount() { return spentAmount; }
    public Instant      getUpdatedAt()   { return updatedAt; }

    /** Adds the given amount to the running total. */
    public void addSpending(BigDecimal amount) {
        this.spentAmount = this.spentAmount.add(amount);
        this.updatedAt   = Instant.now();
    }
}
