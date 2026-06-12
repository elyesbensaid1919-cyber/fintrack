package com.fintrack.user.service;

import com.fintrack.user.dto.UpdateUserRequest;
import com.fintrack.user.dto.UserResponse;
import com.fintrack.user.entity.User;
import com.fintrack.user.exception.UserNotFoundException;
import com.fintrack.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UserService.
 *
 * Key concepts used here:
 *
 * @ExtendWith(MockitoExtension) → enables Mockito annotations in this test
 * @Mock    → creates a fake UserRepository — no real DB, no Spring context
 * @InjectMocks → creates a real UserService and injects the mock repo into it
 *
 * "Mocking" means: "when this method is called, return this value"
 * instead of actually hitting a database.
 * This makes tests fast (milliseconds, not seconds) and self-contained.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private Jwt mockJwt;

    @BeforeEach
    void setUp() {
        // Build a fake JWT with the claims our service reads
        mockJwt = Jwt.withTokenValue("fake-token")
                .header("alg", "RS256")
                .subject("user-123")                        // "sub" claim → our primary key
                .claims(claims -> claims.putAll(Map.of(
                        "email",       "test@fintrack.dev",
                        "given_name",  "John",
                        "family_name", "Doe"
                )))
                .build();
    }

    @Test
    void getOrCreateCurrentUser_existingUser_returnsProfile() {
        // ARRANGE — fake the repo returning an existing user
        User existing = new User("user-123", "test@fintrack.dev", "John", "Doe");
        when(userRepository.findById("user-123")).thenReturn(Optional.of(existing));

        // ACT
        UserResponse result = userService.getOrCreateCurrentUser(mockJwt);

        // ASSERT
        assertThat(result.id()).isEqualTo("user-123");
        assertThat(result.email()).isEqualTo("test@fintrack.dev");
        assertThat(result.firstName()).isEqualTo("John");
    }

    @Test
    void getOrCreateCurrentUser_newUser_createsAndReturnsProfile() {
        // ARRANGE — repo returns nothing (first login)
        when(userRepository.findById("user-123")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT
        UserResponse result = userService.getOrCreateCurrentUser(mockJwt);

        // ASSERT — user was created from JWT claims
        assertThat(result.id()).isEqualTo("user-123");
        assertThat(result.email()).isEqualTo("test@fintrack.dev");
        assertThat(result.firstName()).isEqualTo("John");
        assertThat(result.lastName()).isEqualTo("Doe");
    }

    @Test
    void updateCurrentUser_nonExistentUser_throwsUserNotFoundException() {
        // ARRANGE
        when(userRepository.findById("user-123")).thenReturn(Optional.empty());

        // ACT + ASSERT — service throws, GlobalExceptionHandler converts to 404
        assertThatThrownBy(() ->
                userService.updateCurrentUser(mockJwt, new UpdateUserRequest("Jane", null))
        ).isInstanceOf(UserNotFoundException.class)
         .hasMessageContaining("user-123");
    }

    @Test
    void updateCurrentUser_validRequest_updatesOnlyProvidedFields() {
        // ARRANGE
        User existing = new User("user-123", "test@fintrack.dev", "John", "Doe");
        when(userRepository.findById("user-123")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT — only updating firstName, lastName is null (keep existing)
        UserResponse result = userService.updateCurrentUser(
                mockJwt, new UpdateUserRequest("Jane", null)
        );

        // ASSERT
        assertThat(result.firstName()).isEqualTo("Jane");
        assertThat(result.lastName()).isEqualTo("Doe");  // unchanged
    }
}
