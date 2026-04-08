package com.finance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Title required
    @Column(nullable = false)
    private String title;

    // ✅ Use BigDecimal for money
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // ✅ Many expenses → one category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // ✅ Many expenses → one user (CRITICAL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ✅ Enum stored as string
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExpenseType type;

    // Optional note
    private String note;

    // ✅ Date required
    @Column(nullable = false)
    private LocalDate date;

    // ✅ Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ✅ Auto timestamps
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}