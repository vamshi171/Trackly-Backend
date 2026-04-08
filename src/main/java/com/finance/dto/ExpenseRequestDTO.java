package com.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.finance.entity.ExpenseType;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseRequestDTO {

    @NotBlank(message = "Title is required")
    private String title;

    // ✅ Use BigDecimal
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    // ✅ Correct validation
    @NotNull(message = "Category is required")
    private Long categoryId;

    // ✅ Enum instead of String
    @NotNull(message = "Type is required")
    private ExpenseType type;

    private String note;

    // ✅ LocalDate instead of String
    @NotNull(message = "Date is required")
    private LocalDate date;
}