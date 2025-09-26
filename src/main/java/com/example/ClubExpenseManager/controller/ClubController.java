package com.example.ClubExpenseManager.controller;

import com.example.ClubExpenseManager.dto.ClubRequest;
import com.example.ClubExpenseManager.dto.ClubResponse;
import com.example.ClubExpenseManager.entity.Club;
import com.example.ClubExpenseManager.entity.User;
import com.example.ClubExpenseManager.exception.ClubNotFoundException;
import com.example.ClubExpenseManager.exception.UserNotFoundException;
import com.example.ClubExpenseManager.service.ClubService;
import com.example.ClubExpenseManager.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;
    private final UserService userService;

    public ClubController(ClubService clubService, UserService userService) {
        this.clubService = clubService;
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ClubResponse> createClub(@RequestBody ClubRequest dto, Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.createClub(dto.toEntity(), user);
        return ResponseEntity.ok(ClubResponse.fromEntity(club));
    }

    @PostMapping("/{clubId}/join")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ClubResponse> joinClub(@PathVariable Long clubId, Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.sendJoinRequest(clubId, user);
        return ResponseEntity.ok(ClubResponse.fromEntity(club));
    }

    @PostMapping("/{clubId}/leave")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ClubResponse> leaveClub(@PathVariable Long clubId, Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.leaveClub(clubId, user);
        return ResponseEntity.ok(ClubResponse.fromEntity(club));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ClubResponse>> getClubs(Authentication auth) {
        String username = auth.getName();
        User user = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        List<Club> clubs = clubService.getClubsForMember(user);
        List<ClubResponse> response = clubs.stream()
                .map(ClubResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{clubId}/members/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClubResponse> addMember(@PathVariable Long clubId, @PathVariable Long userId) {
        User user = userService.findUserById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.addMemberToClub(clubId, user);
        return ResponseEntity.ok(ClubResponse.fromEntity(club));
    }

    @DeleteMapping("/{clubId}/members/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClubResponse> removeMember(@PathVariable Long clubId, @PathVariable Long userId) {
        User user = userService.findUserById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.removeMemberFromClub(clubId, user);
        return ResponseEntity.ok(ClubResponse.fromEntity(club));
    }

    @PatchMapping("/{clubId}/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClubResponse> changeAdmin(@PathVariable Long clubId, @RequestParam Long newAdminId) {
        User newAdmin = userService.findUserById(newAdminId).orElseThrow(() -> new UserNotFoundException("User not found"));
        Club club = clubService.changeAdmin(clubId, newAdmin);
        return ResponseEntity.ok(ClubResponse.fromEntity(club));
    }

    @DeleteMapping("/{clubId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteClub(@PathVariable Long clubId) {
        clubService.deleteClub(clubId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClubResponse>> getAdminClubs(Authentication auth) {
        String username = auth.getName();
        User admin = userService.findUserByUsername(username).orElseThrow(() -> new UserNotFoundException("User not found"));
        List<Club> clubs = clubService.getClubByAdmin(admin)
                .map(List::of)
                .orElse(List.of());
        List<ClubResponse> response = clubs.stream().map(ClubResponse::fromEntity).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
