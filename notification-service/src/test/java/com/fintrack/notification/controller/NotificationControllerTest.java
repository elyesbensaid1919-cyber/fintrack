package com.fintrack.notification.controller;

import com.fintrack.notification.dto.NotificationResponse;
import com.fintrack.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@TestPropertySource(properties = {
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9999/fake-jwks"
})
class NotificationControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean  private NotificationService notificationService;

    private final NotificationResponse fakeNotification = new NotificationResponse(
            "notif-id-1", "user-abc", "Food", "MONTHLY",
            new BigDecimal("300.00"), new BigDecimal("330.00"),
            "You've exceeded your MONTHLY Food budget! Spent: $330.00 / Limit: $300.00",
            false, Instant.now()
    );

    @Test
    void getAll_withJwt_returns200AndList() throws Exception {
        when(notificationService.getAllNotifications(any(Jwt.class)))
                .thenReturn(List.of(fakeNotification));

        mockMvc.perform(get("/api/v1/notifications")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Food"))
                .andExpect(jsonPath("$[0].read").value(false))
                .andExpect(jsonPath("$[0].message").value(
                        "You've exceeded your MONTHLY Food budget! Spent: $330.00 / Limit: $300.00"));
    }

    @Test
    void getUnread_withJwt_returns200() throws Exception {
        when(notificationService.getUnreadNotifications(any(Jwt.class)))
                .thenReturn(List.of(fakeNotification));

        mockMvc.perform(get("/api/v1/notifications/unread")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void markAsRead_withJwt_returns200() throws Exception {
        NotificationResponse readNotif = new NotificationResponse(
                "notif-id-1", "user-abc", "Food", "MONTHLY",
                new BigDecimal("300.00"), new BigDecimal("330.00"),
                "You've exceeded your MONTHLY Food budget! Spent: $330.00 / Limit: $300.00",
                true, Instant.now()
        );
        when(notificationService.markAsRead(eq("notif-id-1"), any(Jwt.class)))
                .thenReturn(readNotif);

        mockMvc.perform(patch("/api/v1/notifications/notif-id-1/read")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));
    }

    @Test
    void markAllAsRead_withJwt_returns204() throws Exception {
        mockMvc.perform(patch("/api/v1/notifications/read-all")
                .with(SecurityMockMvcRequestPostProcessors.jwt().jwt(j -> j.subject("user-abc"))))
                .andExpect(status().isNoContent());

        verify(notificationService).markAllAsRead(any(Jwt.class));
    }

    @Test
    void anyEndpoint_withoutJwt_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isUnauthorized());
    }
}
