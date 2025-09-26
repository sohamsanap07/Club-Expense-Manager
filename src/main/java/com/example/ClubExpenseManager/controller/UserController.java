package com.example.ClubExpenseManager.controller;

import com.example.ClubExpenseManager.entity.User;
import com.example.ClubExpenseManager.exception.UserNotFoundException;
import com.example.ClubExpenseManager.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/{userId}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> promoteUser(@PathVariable Long userId) {
        User user = userService.promoteToAdmin(userId);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/{userId}/assign-revenue-manager")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> assignRevenueManager(@PathVariable Long userId) {
        User user = userService.assignRevenueManager(userId);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long userId) {
        User user = userService.findUserById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        return ResponseEntity.ok(user);
    }
}
