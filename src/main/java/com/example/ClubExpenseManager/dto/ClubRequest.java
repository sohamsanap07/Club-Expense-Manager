package com.example.ClubExpenseManager.dto;

import lombok.Data;
import com.example.ClubExpenseManager.entity.Club;

@Data
public class ClubRequest {
    private String name;
    private String description;

    public Club toEntity() {
        return Club.builder()
                .name(this.name)
                .description(this.description)
                .build();
    }
}
