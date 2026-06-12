package com.fintrack.notification.listener;

import com.fintrack.notification.document.Notification;
import com.fintrack.notification.event.BudgetAlertEvent;
import com.fintrack.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test for BudgetAlertListener.
 * No Kafka broker needed — we call handleBudgetAlert() directly as a plain method.
 * No MongoDB needed — repository is mocked.
 */
@ExtendWith(MockitoExtension.class)
class BudgetAlertListenerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private BudgetAlertListener listener;

    @Test
    void handleBudgetAlert_savesNotificationWithCorrectFields() {
        // Arrange
        BudgetAlertEvent event = new BudgetAlertEvent(
                UUID.randomUUID(),
                "user-abc",
                "Food",
                "MONTHLY",
                new BigDecimal("300.00"),
                new BigDecimal("330.00")
        );
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        listener.handleBudgetAlert(event);

        // Assert — capture the Notification that was passed to save()
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        Notification saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo("user-abc");
        assertThat(saved.getCategory()).isEqualTo("Food");
        assertThat(saved.getPeriod()).isEqualTo("MONTHLY");
        assertThat(saved.getLimitAmount()).isEqualByComparingTo("300.00");
        assertThat(saved.getSpentAmount()).isEqualByComparingTo("330.00");
        assertThat(saved.isRead()).isFalse();                   // new = unread
        assertThat(saved.getMessage()).contains("Food");        // message was built
        assertThat(saved.getMessage()).contains("330");
        assertThat(saved.getMessage()).contains("300");
    }
}
