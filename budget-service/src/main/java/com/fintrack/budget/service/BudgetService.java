package com.fintrack.budget.service;

import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.CreateBudgetRequest;
import com.fintrack.budget.dto.UpdateBudgetRequest;
import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.exception.BudgetNotFoundException;
import com.fintrack.budget.exception.DuplicateBudgetException;
import com.fintrack.budget.repository.BudgetRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getAllBudgets(Jwt jwt) {
        return budgetRepository.findAllByUserId(jwt.getSubject())
                .stream()
                .map(BudgetResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BudgetResponse getBudget(UUID id, Jwt jwt) {
        return budgetRepository.findByIdAndUserId(id, jwt.getSubject())
                .map(BudgetResponse::from)
                .orElseThrow(() -> new BudgetNotFoundException(id));
    }

    @Transactional
    public BudgetResponse createBudget(CreateBudgetRequest request, Jwt jwt) {
        Budget budget = new Budget(
                jwt.getSubject(),
                request.category(),
                request.limitAmount(),
                request.period()
        );
        try {
            return BudgetResponse.from(budgetRepository.save(budget));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateBudgetException(request.category(), request.period());
        }
    }

    @Transactional
    public BudgetResponse updateBudget(UUID id, UpdateBudgetRequest request, Jwt jwt) {
        Budget budget = budgetRepository.findByIdAndUserId(id, jwt.getSubject())
                .orElseThrow(() -> new BudgetNotFoundException(id));

        if (request.limitAmount() != null) budget.setLimitAmount(request.limitAmount());
        budget.setUpdatedAt(Instant.now());

        return BudgetResponse.from(budgetRepository.save(budget));
    }

    @Transactional
    public void deleteBudget(UUID id, Jwt jwt) {
        if (!budgetRepository.existsByIdAndUserId(id, jwt.getSubject())) {
            throw new BudgetNotFoundException(id);
        }
        budgetRepository.deleteById(id);
    }
}
