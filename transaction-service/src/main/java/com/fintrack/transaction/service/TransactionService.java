package com.fintrack.transaction.service;

import com.fintrack.transaction.config.KafkaConfig;
import com.fintrack.transaction.dto.CreateTransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.dto.UpdateTransactionRequest;
import com.fintrack.transaction.entity.Transaction;
import com.fintrack.transaction.event.TransactionCreatedEvent;
import com.fintrack.transaction.exception.TransactionNotFoundException;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate;

    public TransactionService(
            TransactionRepository transactionRepository,
            KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate
    ) {
        this.transactionRepository = transactionRepository;
        this.kafkaTemplate         = kafkaTemplate;
    }

    @Transactional(readOnly = true)     // readOnly skips write lock overhead
    public List<TransactionResponse> getAllTransactions(Jwt jwt) {
        String userId = jwt.getSubject();
        return transactionRepository
                .findAllByUserIdOrderByDateDesc(userId)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)     // readOnly skips write lock overhead
    public TransactionResponse getTransaction(UUID id, Jwt jwt) {
        String userId = jwt.getSubject();
        return transactionRepository
                .findByIdAndUserId(id, userId)
                .map(TransactionResponse::from)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request, Jwt jwt) {
        String userId = jwt.getSubject();

        Transaction transaction = new Transaction(
                userId,
                request.amount(),
                request.type(),
                request.category(),
                request.description(),
                request.date()
        );
        Transaction saved = transactionRepository.save(transaction);

        TransactionCreatedEvent event = new TransactionCreatedEvent(
                saved.getId(),
                saved.getUserId(),
                saved.getAmount(),
                saved.getType(),
                saved.getCategory(),
                saved.getDate()
        );
        kafkaTemplate.send(KafkaConfig.TRANSACTION_CREATED_TOPIC, userId, event);

        return TransactionResponse.from(saved);
    }

    @Transactional
    public TransactionResponse updateTransaction(UUID id, UpdateTransactionRequest request, Jwt jwt) {
        String userId = jwt.getSubject();

        Transaction transaction = transactionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        if (request.amount()      != null) transaction.setAmount(request.amount());
        if (request.type()        != null) transaction.setType(request.type());
        if (request.category()    != null) transaction.setCategory(request.category());
        if (request.description() != null) transaction.setDescription(request.description());
        if (request.date()        != null) transaction.setDate(request.date());
        transaction.setUpdatedAt(Instant.now());

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public void deleteTransaction(UUID id, Jwt jwt) {
        String userId = jwt.getSubject();

        if (!transactionRepository.existsByIdAndUserId(id, userId)) {
            throw new TransactionNotFoundException(id);
        }
        transactionRepository.deleteById(id);
    }
}
