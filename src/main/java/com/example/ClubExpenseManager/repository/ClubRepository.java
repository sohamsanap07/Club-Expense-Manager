package com.example.ClubExpenseManager.repository;

import com.example.ClubExpenseManager.entity.Club;
import com.example.ClubExpenseManager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {

    // Find a club by its name
    Optional<Club> findByName(String name);

    // Find all clubs where a specific user is a member
    List<Club> findByMembersContains(User user);

    // Find the club owned by a specific admin
    Optional<Club> findByAdmin(User admin);
}
