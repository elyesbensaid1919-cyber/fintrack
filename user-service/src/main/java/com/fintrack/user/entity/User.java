package com.fintrack.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(nullable = false, updatable = false)
    private String id;              // Keycloak "sub" claim — used as PK

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected User() {}             // JPA-required no-arg constructor

    public User(String id, String email, String firstName, String lastName) {
        this.id        = id;
        this.email     = email;
        this.firstName = firstName;
        this.lastName  = lastName;
    }

    public String  getId()        { return id; }
    public String  getEmail()     { return email; }
    public String  getFirstName() { return firstName; }
    public String  getLastName()  { return lastName; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName  = lastName; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
