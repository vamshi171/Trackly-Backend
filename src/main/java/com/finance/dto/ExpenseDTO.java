package com.finance.dto;

import com.finance.entity.ExpenseType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseDTO {

    private Long id;
    private String title;
    private BigDecimal amount;

    private Long categoryId;
    private String categoryName;

    private Long userId;
    private String username;

    private ExpenseType type;

    private String note;

    private LocalDate date;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}