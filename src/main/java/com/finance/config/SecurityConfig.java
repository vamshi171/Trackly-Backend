package com.finance.config;

import com.finance.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 🔥 Production-Level Security Configuration
 * 
 * Role-Based Access Rules:
 * ========================
 * 1. /api/auth/** → PERMITALL (login, register, register/admin)
 * 2. /api/admin/** → ADMIN ONLY (hasRole("ADMIN"))
 * 3. /api/user/** → USER + ADMIN (hasAnyRole("USER", "ADMIN"))
 * 4. /api/expenses → USER + ADMIN (hasAnyRole("USER", "ADMIN")) - own data + mine
 * 5. /api/categories → USER + ADMIN (hasAnyRole("USER", "ADMIN")) - own data + mine
 * 6. Everything else → Authenticated users
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ✅ Disable CSRF (API token-based auth)
            .csrf(csrf -> csrf.disable())

            // ✅ Enable CORS
            .cors(cors -> {})

            // ✅ Stateless session (JWT-based)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 🔥 AUTHORIZATION RULES
            .authorizeHttpRequests(auth -> auth
                // ✅ Public endpoints - no auth required
                .requestMatchers("/api/auth/**").permitAll()
                
                // 🔥 Admin endpoints - ADMIN ONLY
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                //  User endpoints - USER + ADMIN
                .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
                
                // ✅ User data endpoints (expenses, categories)
                // Note: Service layer validates ownership/role-based access
                .requestMatchers("/api/expenses/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/categories/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/budgets/**").hasAnyRole("USER", "ADMIN")
                
                // ✅ Any other authenticated endpoint requires authentication
                .anyRequest().authenticated()
            )

            // 🔥 Add JWT filter BEFORE username/password filter
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ✅ Password encoder (BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✅ Authentication manager (for login)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}