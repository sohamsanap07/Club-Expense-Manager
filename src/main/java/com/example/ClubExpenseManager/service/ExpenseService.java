package com.example.ClubExpenseManager.service;

import com.example.ClubExpenseManager.entity.*;
import com.example.ClubExpenseManager.repository.ExpenseRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    private boolean hasRole(String roleName) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(roleName::equals);
    }

    public Expense submitExpense(User requester, Club club, Expense expense) {
        expense.setRequester(requester);
        expense.setClub(club);
        expense.setStatus(ExpenseStatus.PENDING);
        expense.setExpenseDate(LocalDate.now());
        return expenseRepository.save(expense);
    }

    public Expense approveExpense(Long expenseId, User currentUser) {
        if (!hasRole("ROLE_REVENUE_MANAGER")) {
            throw new RuntimeException("Only revenue managers can approve expenses");
        }
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        if (!expense.getClub().getMembers().contains(currentUser)) {
            throw new RuntimeException("User is not a member of the club");
        }
        expense.setStatus(ExpenseStatus.APPROVED);
        return expenseRepository.save(expense);
    }

    public Expense rejectExpense(Long expenseId, User currentUser) {
        if (!hasRole("ROLE_REVENUE_MANAGER")) {
            throw new RuntimeException("Only revenue managers can reject expenses");
        }
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        if (!expense.getClub().getMembers().contains(currentUser)) {
            throw new RuntimeException("User is not a member of the club");
        }
        expense.setStatus(ExpenseStatus.REJECTED);
        return expenseRepository.save(expense);
    }

    public List<Expense> getExpensesByUser(User user) {
        return expenseRepository.findByRequester(user);
    }

    public List<Expense> getExpensesByCategory(User user, ExpenseCategory category) {
        return expenseRepository.findByRequesterAndCategory(user, category);
    }

    public List<Expense> getExpensesByDateRange(User user, LocalDate start, LocalDate end) {
        return expenseRepository.findByRequesterAndExpenseDateBetween(user, start, end);
    }

    public Expense getExpenseById(Long expenseId) {
        return expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    public BigDecimal getTotalExpensesByUser(User user) {
        return expenseRepository.getTotalExpensesByRequester(user);
    }

    public long countExpensesByUser(User user) {
        return expenseRepository.countByRequester(user);
    }
}
