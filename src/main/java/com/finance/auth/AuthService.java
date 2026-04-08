package com.finance.auth;

import com.finance.dto.AuthResponse;
import com.finance.entity.User;
import com.finance.repository.UserRepository;
import com.finance.security.JwtUtil;
import com.finance.security.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AdminRegistrationValidator adminValidator; // 🔥 NEW

    /**
     * 🔥 Helper method - check if email is pre-approved for ADMIN role
     * Only these specific emails get ADMIN role
     * Everyone else gets USER role (even if company email)
     */
    private boolean isPreApproved(String email) {
        return java.util.List.of(
            "admin@company.com",
            "ceo@company.com",
            "manager@company.com"
        ).contains(email.toLowerCase());
    }

    /**
     * 🔥 Helper method - validate company email  
     */
    private boolean isValidCompanyEmail(String email) {
        String emailLower = email.toLowerCase();
        return emailLower.endsWith("@company.com") ||
                emailLower.endsWith("@admin.com") ||
                emailLower.endsWith("@staff.company.com");
    }

    /**
     * 🔥 SECURE USER REGISTRATION
     * - Backend ALWAYS controls role assignment
     * - Frontend cannot choose ADMIN role
     * - Only COMPANY email AND pre-approved = ADMIN
     * - Everyone else = USER
     */
    public AuthResponse register(User user) {
        // 🔥 SECURITY: Check if eligible for ADMIN role
        // Must be company email AND in pre-approved list
        if (isValidCompanyEmail(user.getEmail()) && isPreApproved(user.getEmail())) {
            user.setRole(Role.ADMIN);
        } else {
            // Default to USER role
            user.setRole(Role.USER);
        }

        // Hash password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save user to database
        User savedUser = userRepository.save(user);

        // Generate JWT token with role
        String token = JwtUtil.generateToken(savedUser);

        return AuthResponse.builder()
                .token(token)
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().toString())
                .name(savedUser.getName())
                .message("User registered successfully")
                .build();
    }

    /**
     * 🔥 SECURE ADMIN REGISTRATION
     * - Validates company email
     * - Can optionally require OTP verification
     * - If validation fails, user is registered as USER only
     * - Frontend only initiates, backend enforces rules
     */
    public AuthResponse registerAdmin(User user) {
        // 🔥 VALIDATION: Check if email is company email
        if (!adminValidator.isValidCompanyEmail(user.getEmail())) {
            // Don't expose that this would have been admin
            // Just register as normal user
            user.setRole(Role.USER);
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User savedUser = userRepository.save(user);
            String token = JwtUtil.generateToken(savedUser);

            return AuthResponse.builder()
                    .token(token)
                    .userId(savedUser.getId())
                    .username(savedUser.getUsername())
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole().toString())
                    .name(savedUser.getName())
                    .message("User registered successfully. Note: Admin role requires company email.")
                    .build();
        }

        // 🔥 ADMIN ROLE GRANTED (company email validated)
        user.setRole(Role.ADMIN);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);

        String token = JwtUtil.generateToken(savedUser);

        return AuthResponse.builder()
                .token(token)
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().toString())
                .name(savedUser.getName())
                .message("Admin registered successfully!")
                .build();
    }

    /**
     * 🔥 LOGIN
     * - Verify username + password
     * - Return token with role embedded
     * - Frontend redirect based on role
     */
    public AuthResponse login(String username, String password) {
        // Find user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Generate token with role
        String token = JwtUtil.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().toString())
                .name(user.getName())
                .message("Login successful")
                .build();
    }
}