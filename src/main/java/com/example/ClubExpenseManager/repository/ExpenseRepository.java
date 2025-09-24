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

    // Find all expenses of a user
    List<Expense> findByUser(User user);

    // Find expenses by category
    List<Expense> findByUserAndCategory(User user, ExpenseCategory category);

    // Find expenses by date range
    List<Expense> findByUserAndExpenseDateBetween(User user, LocalDate start, LocalDate end);

    // Aggregate: Total expenses for a user
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user")
    BigDecimal getTotalExpensesByUser(User user);

    // Count total number of expenses for a user
    long countByUser(User user);
}
