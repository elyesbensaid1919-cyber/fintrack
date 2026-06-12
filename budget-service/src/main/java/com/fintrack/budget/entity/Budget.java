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
import java.util.UUID;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private String userId;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(name = "limit_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal limitAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BudgetPeriod period;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Budget() {}

    public Budget(String userId, String category, BigDecimal limitAmount, BudgetPeriod period) {
        this.userId      = userId;
        this.category    = category;
        this.limitAmount = limitAmount;
        this.period      = period;
    }

    public UUID        getId()          { return id; }
    public String      getUserId()      { return userId; }
    public String      getCategory()    { return category; }
    public BigDecimal  getLimitAmount() { return limitAmount; }
    public BudgetPeriod getPeriod()     { return period; }
    public Instant     getCreatedAt()   { return createdAt; }
    public Instant     getUpdatedAt()   { return updatedAt; }

    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }
    public void setUpdatedAt(Instant updatedAt)        { this.updatedAt   = updatedAt; }
}
