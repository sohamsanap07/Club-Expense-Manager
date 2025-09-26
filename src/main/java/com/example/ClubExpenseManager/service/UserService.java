package com.example.ClubExpenseManager.service;

import com.example.ClubExpenseManager.entity.Role;
import com.example.ClubExpenseManager.entity.User;
import com.example.ClubExpenseManager.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> findUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }

    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }


    public long countActiveUsers() {
        return userRepository.countActiveUsers();
    }

    public void deleteUserByEmail(String email) {
        userRepository.deleteByEmail(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    private boolean hasRole(String roleName) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(roleName::equals);
    }

    public User promoteToAdmin(Long userId) {
        if (!hasRole("ROLE_ADMIN")) {
            throw new RuntimeException("Only admins can promote members");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getRoles().add(Role.ROLE_ADMIN);
        return userRepository.save(user);
    }

    public User assignRevenueManager(Long userId) {
        if (!hasRole("ROLE_ADMIN")) {
            throw new RuntimeException("Only admins can assign revenue managers");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getRoles().add(Role.REVENUE_MANAGER);
        return userRepository.save(user);
    }
}
