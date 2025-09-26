package com.example.ClubExpenseManager.dto;

import lombok.Data;
import com.example.ClubExpenseManager.entity.Club;

@Data
public class ClubResponse {
    private Long id;
    private String name;
    private String description;

    public static ClubResponse fromEntity(Club club) {
        ClubResponse dto = new ClubResponse();
        dto.setId(club.getId());
        dto.setName(club.getName());
        dto.setDescription(club.getDescription());
        return dto;
    }
}
