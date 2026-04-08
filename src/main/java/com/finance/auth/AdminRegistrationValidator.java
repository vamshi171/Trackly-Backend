package com.finance.auth;

import org.springframework.stereotype.Component;

/**
 * 🔥 Validates admin registration requirements
 * - Company email check
 * - OTP verification simulation
 *
 * In production, integrate with actual email service
 */
@Component
public class AdminRegistrationValidator {

    // List of allowed company email domains
    private static final String[] ALLOWED_DOMAINS = {
            "@company.com",
            "@admin.com",
            "@staff.company.com"
    };

    /**
     * Check if email is a valid company email
     * @param email User email
     * @return true if valid, false otherwise
     */
    public boolean isValidCompanyEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        for (String domain : ALLOWED_DOMAINS) {
            if (email.toLowerCase().endsWith(domain)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Simulate OTP sending (in production, use email service)
     * @param email Email to send OTP to
     * @return OTP code (simulated)
     */
    public String generateAndSimulateOTP(String email) {
        // Generate random 6-digit OTP
        String otp = String.format("%06d", (int) (Math.random() * 1000000));
        
        // In production: Send OTP via email service
        System.out.println("🔐 [SIMULATED OTP] Sending " + otp + " to " + email);
        
        return otp;
    }

    /**
     * Validate OTP (simulated - in production check against database)
     * @param email Email that requested OTP
     * @param otp Provided OTP
     * @return true if valid, false otherwise
     */
    public boolean validateOTP(String email, String otp) {
        // In production: Check against OTP stored in database with timestamp
        // For now, simulate as always valid
        System.out.println("✅ [SIMULATED] OTP verified for " + email);
        return otp != null && !otp.isBlank() && otp.length() == 6;
    }
}
