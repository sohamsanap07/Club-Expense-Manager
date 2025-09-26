// ExpenseRequest.java
package com.example.ClubExpenseManager.dto;

import com.example.ClubExpenseManager.entity.ExpenseCategory;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ExpenseRequest {
    private Long clubId;
    private BigDecimal amount;
    private String description;
    private ExpenseCategory category;
}
