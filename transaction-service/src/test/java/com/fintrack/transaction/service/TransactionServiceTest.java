package com.fintrack.transaction.service;

import com.fintrack.transaction.dto.CreateTransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.entity.Transaction;
import com.fintrack.transaction.entity.TransactionType;
import com.fintrack.transaction.event.TransactionCreatedEvent;
import com.fintrack.transaction.exception.TransactionNotFoundException;
import com.fintrack.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;

    // KafkaTemplate is also mocked — no real Kafka broker needed in unit tests
    @Mock private KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate;

    @InjectMocks private TransactionService transactionService;

    private Jwt mockJwt;

    @BeforeEach
    void setUp() {
        mockJwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("user-abc")
                .claims(c -> c.putAll(Map.of("email", "test@fintrack.dev")))
                .build();
    }

    @Test
    void createTransaction_savesAndPublishesEvent() {
        // ARRANGE
        CreateTransactionRequest request = new CreateTransactionRequest(
                new BigDecimal("50.00"), TransactionType.EXPENSE,
                "Food", "Lunch", LocalDate.now()
        );

        Transaction saved = new Transaction(
                "user-abc", new BigDecimal("50.00"),
                TransactionType.EXPENSE, "Food", "Lunch", LocalDate.now()
        );
        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);

        // ACT
        TransactionResponse response = transactionService.createTransaction(request, mockJwt);

        // ASSERT — transaction was saved
        assertThat(response.amount()).isEqualByComparingTo("50.00");
        assertThat(response.category()).isEqualTo("Food");

        // ASSERT — Kafka event was published to the correct topic
        verify(kafkaTemplate).send(
                eq("transaction.created"),
                eq("user-abc"),         // key = userId
                any(TransactionCreatedEvent.class)
        );
    }

    @Test
    void getAllTransactions_returnsOnlyCurrentUsersTransactions() {
        // ARRANGE
        Transaction t1 = new Transaction("user-abc", new BigDecimal("100"), TransactionType.INCOME, "Salary", null, LocalDate.now());
        Transaction t2 = new Transaction("user-abc", new BigDecimal("30"),  TransactionType.EXPENSE, "Coffee", null, LocalDate.now());
        when(transactionRepository.findAllByUserIdOrderByDateDesc("user-abc"))
                .thenReturn(List.of(t1, t2));

        // ACT
        List<TransactionResponse> results = transactionService.getAllTransactions(mockJwt);

        // ASSERT
        assertThat(results).hasSize(2);
        assertThat(results).allMatch(r -> r.userId().equals("user-abc"));
    }

    @Test
    void getTransaction_wrongOwner_throwsNotFoundException() {
        // ARRANGE — repo returns empty (UUID exists but doesn't belong to this user)
        UUID id = UUID.randomUUID();
        when(transactionRepository.findByIdAndUserId(id, "user-abc"))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThatThrownBy(() -> transactionService.getTransaction(id, mockJwt))
                .isInstanceOf(TransactionNotFoundException.class);
    }

    @Test
    void deleteTransaction_notOwned_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        when(transactionRepository.existsByIdAndUserId(id, "user-abc")).thenReturn(false);

        assertThatThrownBy(() -> transactionService.deleteTransaction(id, mockJwt))
                .isInstanceOf(TransactionNotFoundException.class);
    }
}
