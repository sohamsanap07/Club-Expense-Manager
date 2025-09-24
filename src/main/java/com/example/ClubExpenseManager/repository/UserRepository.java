package com.example.ClubExpenseManager.repository;

import com.example.ClubExpenseManager.entity.User;
import com.example.ClubExpenseManager.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Basic lookups
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    // Admin features

    // Get all users with a specific role
    List<User> findByRoles(Role role);

    // Count total active users
    @Query("SELECT COUNT(u) FROM User u")
    long countActiveUsers();

    void deleteByEmail(String email);
}
