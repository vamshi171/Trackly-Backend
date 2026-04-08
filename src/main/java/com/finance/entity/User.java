package com.finance.entity;

import com.finance.security.Role;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.*;

@Entity
@Table(name = "users") // avoid reserved keyword conflict
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Full name
    @Column(nullable = false)
    private String name;

    // ✅ Unique + Not Null
    @Column(nullable = false, unique = true)
    private String username;

    // ✅ Unique + Not Null (email)
    @Column(nullable = false, unique = true)
    private String email;

    // ✅ Not Null (store hashed password, not plain text)
    @Column(nullable = false)
    private String password;

    // ✅ User role (USER or ADMIN)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // ✅ One user → many expenses
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Expense> expenses;

    // ✅ One user → many categories
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Category> categories;

    // ✅ Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ✅ Automatically set timestamps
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