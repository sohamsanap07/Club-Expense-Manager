package com.example.ClubExpenseManager.controller;

import com.example.ClubExpenseManager.dto.ExpenseRequest;
import com.example.ClubExpenseManager.entity.Expense;
import com.example.ClubExpenseManager.entity.ExpenseCategory;
import com.example.ClubExpenseManager.entity.ExpenseStatus;
import com.example.ClubExpenseManager.entity.User;
import com.example.ClubExpenseManager.entity.Club;
import com.example.ClubExpenseManager.exception.ClubNotFoundException;
import com.example.ClubExpenseManager.exception.UserNotFoundException;
import com.example.ClubExpenseManager.service.ExpenseService;
import com.example.ClubExpenseManager.service.ClubService;
import com.example.ClubExpenseManager.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final ClubService clubService;
    private final UserService userService;

    public ExpenseController(ExpenseService expenseService, ClubService clubService, UserService userService) {
        this.expenseService = expenseService;
        this.clubService = clubService;
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Expense> submitExpense(@RequestBody ExpenseRequest expenseRequest, Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.getClubById(expenseRequest.getClubId()).orElseThrow(() -> new ClubNotFoundException("Club not found"));
        Expense expense = Expense.builder()
                .amount(expenseRequest.getAmount())
                .description(expenseRequest.getDescription())
                .category(expenseRequest.getCategory())
                .build();
        Expense saved = expenseService.submitExpense(user, club, expense);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/self")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Expense>> getOwnExpenses(
            @RequestParam(required = false) ExpenseCategory category,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));

        if (category != null) {
            return ResponseEntity.ok(expenseService.getExpensesByCategory(user, category));
        } else if (startDate != null && endDate != null) {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            return ResponseEntity.ok(expenseService.getExpensesByDateRange(user, start, end));
        } else {
            return ResponseEntity.ok(expenseService.getExpensesByUser(user));
        }
    }

    @GetMapping("/self/total")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BigDecimal> getTotalExpenses(Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        BigDecimal total = expenseService.getTotalExpensesByUser(user);
        return ResponseEntity.ok(total);
    }

    @PatchMapping("/{expenseId}/status")
    @PreAuthorize("hasRole('REVENUE_MANAGER')")
    public ResponseEntity<Expense> updateExpenseStatus(
            @PathVariable Long expenseId,
            @RequestParam String status,
            Authentication auth) {

        ExpenseStatus newStatus;
        try {
            newStatus = ExpenseStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));

        Expense expense;
        if (newStatus == ExpenseStatus.APPROVED) {
            expense = expenseService.approveExpense(expenseId, user);
        } else if (newStatus == ExpenseStatus.REJECTED) {
            expense = expenseService.rejectExpense(expenseId, user);
        } else {
            throw new IllegalArgumentException("Cannot change to status: " + status);
        }

        return ResponseEntity.ok(expense);
    }

    @GetMapping("/{expenseId}")
    @PreAuthorize("hasRole('REVENUE_MANAGER')")
    public ResponseEntity<Expense> getExpenseDetails(@PathVariable Long expenseId) {
        Expense expense = expenseService.getExpenseById(expenseId);
        return ResponseEntity.ok(expense);
    }
}
