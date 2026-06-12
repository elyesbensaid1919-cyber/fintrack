package com.fintrack.user.repository;

import com.fintrack.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * UserRepository — the data access layer.
 *
 * What is JpaRepository?
 *   It is an interface provided by Spring Data JPA. By extending it,
 *   you get the following methods for FREE — no SQL, no implementation:
 *
 *     save(user)           → INSERT or UPDATE
 *     findById(id)         → SELECT WHERE id = ?   returns Optional<User>
 *     existsById(id)       → SELECT COUNT(*) WHERE id = ?
 *     delete(user)         → DELETE WHERE id = ?
 *     findAll()            → SELECT * FROM users
 *
 * The two generic parameters are:
 *   User   → the entity type this repository manages
 *   String → the type of the primary key (our Keycloak UUID is a String)
 *
 * We don't need any custom methods for now — findById is enough for
 * "GET /users/me" and save() handles both create and update.
 */
public interface UserRepository extends JpaRepository<User, String> {
    // No custom methods needed — JpaRepository covers all our use cases
}
