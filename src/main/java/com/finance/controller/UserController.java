package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.UserDTO;
import com.finance.entity.User;
import com.finance.repository.UserRepository;
import com.finance.service.UserService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * GET /api/users/me - Get current authenticated user's profile
     * ✅ Extracts username from JWT SecurityContext
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        UserDTO userDTO = convertToUserDTO(user);
        
        return ResponseEntity.ok(
            ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User profile retrieved successfully")
                .data(userDTO)
                .build()
        );
    }

    /**
     * GET /api/users/{username} - Get user by username (for admin lookup)
     */
    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        UserDTO userDTO = convertToUserDTO(user);
        
        return ResponseEntity.ok(
            ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User retrieved successfully")
                .data(userDTO)
                .build()
        );
    }

    /**
     * PUT /api/users/me - Update current user's profile
     */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(
            @RequestBody Map<String, String> updates) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (updates.containsKey("name")) {
            user.setName(updates.get("name"));
        }
        if (updates.containsKey("email")) {
            user.setEmail(updates.get("email"));
        }

        User updatedUser = userRepository.save(user);
        UserDTO userDTO = convertToUserDTO(updatedUser);

        return ResponseEntity.ok(
            ApiResponse.<UserDTO>builder()
                .success(true)
                .message("Profile updated successfully")
                .data(userDTO)
                .build()
        );
    }

    /**
     * POST /api/users/change-password - Change password
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody Map<String, String> request) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.<String>builder()
                    .success(false)
                    .message("Old password and new password are required")
                    .build()
                );
        }

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.<String>builder()
                    .success(false)
                    .message("Old password is incorrect")
                    .build()
                );
        }

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Password changed successfully")
                .data("Password updated")
                .build()
        );
    }

    /**
     * DELETE /api/users/me - Delete current user account
     */
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<String>> deleteAccount() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);

        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Account deleted successfully")
                .data("User: " + username)
                .build()
        );
    }

    // ✅ Helper method
    private UserDTO convertToUserDTO(User user) {
        return UserDTO.builder()
            .id(user.getId())
            .name(user.getName())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole().toString())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }
}