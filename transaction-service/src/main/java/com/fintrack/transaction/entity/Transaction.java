package com.fintrack.transaction.entity;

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
 * Transaction entity — one row per income/expense entry.
 *
 * Key design choices:
 *
 * UUID id (not Long)
 *   UUIDs are safe to expose in URLs. Sequential Long IDs leak information:
 *   a user can guess "/transactions/1001" exists if they see "/transactions/1000".
 *   UUIDs are random and unguessable.
 *
 * BigDecimal amount (not double or float)
 *   NEVER use floating-point for money. 0.1 + 0.2 = 0.30000000000000004 in
 *   floating-point arithmetic. BigDecimal is exact — no rounding errors.
 *   Stored as NUMERIC(19,4) in Postgres (up to 15 digits before decimal, 4 after).
 *
 * LocalDate date (not Instant/Timestamp)
 *   A transaction date is "June 5th" — a calendar date with no time component.
 *   Using Instant would force you to handle timezones for something that
 *   doesn't need them. LocalDate maps to SQL DATE.
 *
 * String userId (not a @ManyToOne User)
 *   Microservices don't share databases. user-service owns the users table.
 *   transaction-service can't JOIN across service boundaries — it just stores
 *   the Keycloak user ID as a plain string reference.
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private String userId;              // Keycloak "sub" — never changes

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)        // Stores "INCOME" / "EXPENSE" as text in DB
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(length = 500)
    private String description;         // Optional

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    // ── Constructors ──────────────────────────────────────────────────────────

    protected Transaction() {}          // JPA requires this

    public Transaction(String userId, BigDecimal amount, TransactionType type,
                       String category, String description, LocalDate date) {
        this.userId      = userId;
        this.amount      = amount;
        this.type        = type;
        this.category    = category;
        this.description = description;
        this.date        = date;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public UUID            getId()          { return id; }
    public String          getUserId()      { return userId; }
    public BigDecimal      getAmount()      { return amount; }
    public TransactionType getType()        { return type; }
    public String          getCategory()    { return category; }
    public String          getDescription() { return description; }
    public LocalDate       getDate()        { return date; }
    public Instant         getCreatedAt()   { return createdAt; }
    public Instant         getUpdatedAt()   { return updatedAt; }

    // ── Setters (only mutable fields) ─────────────────────────────────────────

    public void setAmount(BigDecimal amount)         { this.amount      = amount; }
    public void setType(TransactionType type)        { this.type        = type; }
    public void setCategory(String category)         { this.category    = category; }
    public void setDescription(String description)   { this.description = description; }
    public void setDate(LocalDate date)              { this.date        = date; }
    public void setUpdatedAt(Instant updatedAt)      { this.updatedAt   = updatedAt; }
}
