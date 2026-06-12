package com.fintrack.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintrack.user.dto.UpdateUserRequest;
import com.fintrack.user.dto.UserResponse;
import com.fintrack.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice test — tests only the HTTP layer.
 *
 * @WebMvcTest(UserController.class)
 *   Starts a lightweight Spring context with ONLY the web layer:
 *   - UserController
 *   - SecurityConfig (filter chain)
 *   - GlobalExceptionHandler
 *   Does NOT start JPA, Flyway, DB, or Kafka.
 *   Much faster than a full @SpringBootTest.
 *
 * @MockBean UserService
 *   Replaces the real UserService with a mock so we control its output.
 */
@WebMvcTest(UserController.class)
@TestPropertySource(properties = {
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9999/fake-jwks"
})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    // A pre-built fake response that the mock service returns
    private final UserResponse fakeUser = new UserResponse(
            "user-123", "test@fintrack.dev", "John", "Doe",
            Instant.now(), Instant.now()
    );

    @Test
    void getMe_withValidJwt_returns200() throws Exception {
        when(userService.getOrCreateCurrentUser(any(Jwt.class))).thenReturn(fakeUser);

        mockMvc.perform(get("/api/v1/users/me")
                // jwt() injects a fake JWT so Spring Security doesn't reject the request
                .with(SecurityMockMvcRequestPostProcessors.jwt()
                        .jwt(j -> j.subject("user-123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("user-123"))
                .andExpect(jsonPath("$.email").value("test@fintrack.dev"));
    }

    @Test
    void getMe_withoutJwt_returns401() throws Exception {
        // No .with(jwt()) → Spring Security rejects with 401
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateMe_withValidBody_returns200() throws Exception {
        when(userService.updateCurrentUser(any(Jwt.class), any(UpdateUserRequest.class)))
                .thenReturn(fakeUser);

        mockMvc.perform(put("/api/v1/users/me")
                .with(SecurityMockMvcRequestPostProcessors.jwt()
                        .jwt(j -> j.subject("user-123")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new UpdateUserRequest("Jane", "Smith"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("user-123"));
    }

    @Test
    void updateMe_withTooLongName_returns400() throws Exception {
        // firstName is 101 chars — violates @Size(max = 100)
        String tooLong = "A".repeat(101);

        mockMvc.perform(put("/api/v1/users/me")
                .with(SecurityMockMvcRequestPostProcessors.jwt()
                        .jwt(j -> j.subject("user-123")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new UpdateUserRequest(tooLong, null))))
                .andExpect(status().isBadRequest());
    }
}
