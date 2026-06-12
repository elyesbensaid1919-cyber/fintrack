package com.fintrack.notification.service;

import com.fintrack.notification.document.Notification;
import com.fintrack.notification.dto.NotificationResponse;
import com.fintrack.notification.exception.NotificationNotFoundException;
import com.fintrack.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock  private NotificationRepository notificationRepository;
    @InjectMocks private NotificationService notificationService;

    private Jwt mockJwt;
    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        mockJwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("user-abc")
                .claims(c -> c.putAll(Map.of("email", "test@fintrack.dev")))
                .build();

        sampleNotification = new Notification(
                "user-abc", "Food", "MONTHLY",
                new BigDecimal("300.00"), new BigDecimal("330.00")
        );
    }

    @Test
    void getAllNotifications_returnsAllForUser() {
        when(notificationRepository.findAllByUserIdOrderByCreatedAtDesc("user-abc"))
                .thenReturn(List.of(sampleNotification));

        List<NotificationResponse> result = notificationService.getAllNotifications(mockJwt);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).category()).isEqualTo("Food");
        assertThat(result.get(0).read()).isFalse();
    }

    @Test
    void getUnreadNotifications_returnsOnlyUnread() {
        when(notificationRepository.findAllByUserIdAndReadFalseOrderByCreatedAtDesc("user-abc"))
                .thenReturn(List.of(sampleNotification));

        List<NotificationResponse> result = notificationService.getUnreadNotifications(mockJwt);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).read()).isFalse();
    }

    @Test
    void markAsRead_updatesReadFlag() {
        when(notificationRepository.findByIdAndUserId("notif-1", "user-abc"))
                .thenReturn(Optional.of(sampleNotification));
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        NotificationResponse result = notificationService.markAsRead("notif-1", mockJwt);

        assertThat(result.read()).isTrue();
    }

    @Test
    void markAsRead_wrongOwner_throwsNotFoundException() {
        when(notificationRepository.findByIdAndUserId("notif-1", "user-abc"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead("notif-1", mockJwt))
                .isInstanceOf(NotificationNotFoundException.class);
    }

    @Test
    void markAllAsRead_savesAllUnreadNotifications() {
        Notification n1 = new Notification("user-abc", "Food",   "MONTHLY", new BigDecimal("300"), new BigDecimal("310"));
        Notification n2 = new Notification("user-abc", "Coffee", "WEEKLY",  new BigDecimal("20"),  new BigDecimal("25"));
        when(notificationRepository.findAllByUserIdAndReadFalseOrderByCreatedAtDesc("user-abc"))
                .thenReturn(List.of(n1, n2));

        notificationService.markAllAsRead(mockJwt);

        // saveAll was called with both notifications now marked as read
        verify(notificationRepository).saveAll(argThat(list -> {
            List<Notification> notifications = (List<Notification>) list;
            return notifications.stream().allMatch(Notification::isRead);
        }));
    }
}
