package com.finance.auth;

import com.finance.dto.AuthRequest;
import com.finance.dto.AuthResponse;
import com.finance.dto.LoginRequest;
import com.finance.entity.User;
import com.finance.security.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AuthController {

    private final AuthService authService;
    
    // 🔥 Temporary OTP storage (in production, use Redis or database)
    private final Map<String, String> otpStorage = new HashMap<>();
    private final Map<String, Long> otpTimestamp = new HashMap<>();
    private static final long OTP_EXPIRY_TIME = 5 * 60 * 1000; // 5 minutes

    /**
     * 🔥 POST /api/auth/request-otp
     * Request OTP for admin registration
     * - Only company emails allowed
     * - Generates 6-digit OTP
     * - Stores OTP temporarily (5 min expiry)
     */
    @PostMapping("/request-otp")
    public ResponseEntity<Map<String, Object>> requestOtp(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();

        // 🔥 Validate company email
        if (!isValidCompanyEmail(email)) {
            response.put("success", false);
            response.put("message", "Only company emails allowed");
            return ResponseEntity.badRequest().body(response);
        }

        // 🔥 Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(1000000));

        // 🔥 Store OTP with timestamp
        otpStorage.put(email, otp);
        otpTimestamp.put(email, System.currentTimeMillis());

        // 🔥 Log for debugging (in production, send via email)
        System.out.println("✅ OTP for " + email + " is: " + otp);

        response.put("success", true);
        response.put("message", "OTP sent successfully (Check console/logs for demo)");
        response.put("data", "OTP-" + otp);
        return ResponseEntity.ok(response);
    }

    /**
     * 🔥 POST /api/auth/verify-otp
     * Verify OTP for admin registration
     * - Check if OTP matches
     * - Check if OTP not expired
     * - Return success/failure
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(
            @RequestParam String email,
            @RequestParam String otp
    ) {
        Map<String, Object> response = new HashMap<>();

        // 🔥 Check if OTP exists
        String storedOtp = otpStorage.get(email);
        if (storedOtp == null) {
            response.put("success", false);
            response.put("message", "No OTP requested for this email");
            return ResponseEntity.badRequest().body(response);
        }

        // 🔥 Check if OTP expired
        Long timestamp = otpTimestamp.get(email);
        if (timestamp != null && System.currentTimeMillis() - timestamp > OTP_EXPIRY_TIME) {
            otpStorage.remove(email);
            otpTimestamp.remove(email);
            response.put("success", false);
            response.put("message", "OTP expired. Request a new one.");
            return ResponseEntity.badRequest().body(response);
        }

        // 🔥 Check if OTP matches
        if (!storedOtp.equals(otp)) {
            response.put("success", false);
            response.put("message", "Invalid OTP");
            return ResponseEntity.badRequest().body(response);
        }

        // 🔥 OTP verified - clean up
        otpStorage.remove(email);
        otpTimestamp.remove(email);

        response.put("success", true);
        response.put("message", "OTP verified successfully");
        return ResponseEntity.ok(response);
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
     * 🔥 POST /api/auth/register
     * Regular USER registration (default)
     * - Email can be any valid email
     * - User is registered as USER role
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .username(request.getUsername())
                .password(request.getPassword())
                // 🔥 DO NOT SET ROLE HERE - service handles it
                .build();

        AuthResponse response = authService.register(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 🔥 POST /api/auth/register/admin
     * ADMIN registration (WITH VALIDATION)
     * - Email MUST be company email (@company.com, etc)
     * - Backend validates and assigns ADMIN role
     * - If email is not company email, falls back to USER role
     *
     * Frontend can show this option, but backend enforces the rules
     */
    @PostMapping("/register/admin")
    public ResponseEntity<AuthResponse> registerAdmin(@RequestBody AuthRequest request) {
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .username(request.getUsername())
                .password(request.getPassword())
                // 🔥 Service will validate email and assign role
                .build();

        AuthResponse response = authService.registerAdmin(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 🔥 POST /api/auth/login
     * Login endpoint - username + password only
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(response);
    }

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
}