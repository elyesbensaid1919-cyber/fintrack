package com.fintrack.notification.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Notification — a MongoDB document stored in the "notifications" collection.
 *
 * Key differences from a JPA @Entity:
 *
 *   @Document("notifications")
 *     ↔ @Entity + @Table(name = "notifications")
 *     MongoDB calls tables "collections" and rows "documents"
 *
 *   @Id String id
 *     MongoDB auto-generates a 24-character hex ObjectId (e.g. "507f1f77bcf86cd799439011")
 *     We store it as String — Spring Data handles the ObjectId ↔ String conversion
 *
 *   No schema migration needed
 *     MongoDB is schema-less: adding a new field to this class automatically
 *     appears in new documents without any ALTER TABLE or migration script
 *
 *   @Indexed
 *     Creates a MongoDB index on userId for fast per-user queries
 *     Equivalent to: CREATE INDEX idx_notifications_user_id ON notifications(user_id)
 *
 * Why MongoDB for notifications instead of PostgreSQL?
 *   Notifications are append-only logs — we never UPDATE them, only INSERT and SELECT.
 *   MongoDB excels at this pattern. Also, notification shape might vary over time
 *   (different alert types with different fields) — MongoDB's schema flexibility
 *   handles that naturally without migrations.
 */
@Document(collection = "notifications")
public class Notification {

    @Id
    private String id;                  // MongoDB ObjectId as String

    @Indexed
    @Field("user_id")
    private String userId;              // Keycloak sub — who this notification belongs to

    private String category;            // e.g. "Food"
    private String period;              // e.g. "MONTHLY"

    @Field("limit_amount")
    private BigDecimal limitAmount;     // the budget cap that was exceeded

    @Field("spent_amount")
    private BigDecimal spentAmount;     // how much was actually spent

    /**
     * Human-readable message pre-built here so the frontend doesn't
     * need any formatting logic:
     *   "You've exceeded your MONTHLY Food budget! Spent: $330.00 / Limit: $300.00"
     */
    private String message;

    private boolean read = false;       // false = unread (shown as badge in frontend)

    @Field("created_at")
    @Indexed
    private Instant createdAt = Instant.now();

    // ── Constructor ───────────────────────────────────────────────────────────

    protected Notification() {}         // Required by Spring Data MongoDB

    public Notification(String userId, String category, String period,
                        BigDecimal limitAmount, BigDecimal spentAmount) {
        this.userId      = userId;
        this.category    = category;
        this.period      = period;
        this.limitAmount = limitAmount;
        this.spentAmount = spentAmount;
        this.message     = buildMessage(category, period, limitAmount, spentAmount);
    }

    private static String buildMessage(String category, String period,
                                       BigDecimal limit, BigDecimal spent) {
        return String.format(
            "You've exceeded your %s %s budget! Spent: $%s / Limit: $%s",
            period, category, spent.toPlainString(), limit.toPlainString()
        );
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String      getId()          { return id; }
    public String      getUserId()      { return userId; }
    public String      getCategory()    { return category; }
    public String      getPeriod()      { return period; }
    public BigDecimal  getLimitAmount() { return limitAmount; }
    public BigDecimal  getSpentAmount() { return spentAmount; }
    public String      getMessage()     { return message; }
    public boolean     isRead()         { return read; }
    public Instant     getCreatedAt()   { return createdAt; }

    public void markAsRead() { this.read = true; }
}
