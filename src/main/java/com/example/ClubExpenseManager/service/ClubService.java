package com.example.ClubExpenseManager.service;

import com.example.ClubExpenseManager.entity.Club;
import com.example.ClubExpenseManager.entity.Role;
import com.example.ClubExpenseManager.entity.User;
import com.example.ClubExpenseManager.repository.ClubRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClubService {

    private final ClubRepository clubRepository;

    public ClubService(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    public Club createClub(Club club, User creator) {
        if (club.getDescription() == null || club.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Club description is required");
        }
        club.setAdmin(creator);
        // Roles in JWT, assume creator already has ROLE_ADMIN for this club context
        club.getMembers().add(creator);
        return clubRepository.save(club);
    }

    public Optional<Club> getClubById(Long clubId) {
        return clubRepository.findById(clubId);
    }

    public Optional<Club> getClubByName(String name) {
        return clubRepository.findByName(name);
    }

    public List<Club> getClubsForMember(User user) {
        return clubRepository.findByMembersContains(user);
    }

    public Optional<Club> getClubByAdmin(User admin) {
        return clubRepository.findByAdmin(admin);
    }

    public Club addMemberToClub(Long clubId, User userToAdd) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        boolean added = club.getMembers().add(userToAdd);
        if (!added) {
            throw new RuntimeException("User is already a member of this club");
        }
        return clubRepository.save(club);
    }

    public Club removeMemberFromClub(Long clubId, User userToRemove) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        boolean removed = club.getMembers().remove(userToRemove);
        if (!removed) {
            throw new RuntimeException("User is not a member of this club");
        }
        return clubRepository.save(club);
    }

    public Club changeAdmin(Long clubId, User newAdmin) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        club.setAdmin(newAdmin);
        return clubRepository.save(club);
    }

    public void deleteClub(Long clubId) {
        clubRepository.deleteById(clubId);
    }

    public List<Club> getAllClubs() {
        return clubRepository.findAll();
    }

    // Member leaves club
    public Club leaveClub(Long clubId, User user) {
        return removeMemberFromClub(clubId, user);
    }

    // Send join request (simple auto-approve)
    public Club sendJoinRequest(Long clubId, User user) {
        return addMemberToClub(clubId, user);
    }
}
