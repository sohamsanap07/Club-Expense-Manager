package com.example.ClubExpenseManager.repository;

import com.example.ClubExpenseManager.entity.Expense;
import com.example.ClubExpenseManager.entity.ExpenseCategory;
import com.example.ClubExpenseManager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Find all expenses for a user
    List<Expense> findByRequester(User requester);

    // Find expenses by category for a user
    List<Expense> findByRequesterAndCategory(User requester, ExpenseCategory category);

    // Find expenses by date range for a user
    List<Expense> findByRequesterAndExpenseDateBetween(User requester, LocalDate start, LocalDate end);

    // Aggregate: Total expenses for a user
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.requester = :requester")
    BigDecimal getTotalExpensesByRequester(User requester);

    // Count total expenses for a user
    long countByRequester(User requester);
}
