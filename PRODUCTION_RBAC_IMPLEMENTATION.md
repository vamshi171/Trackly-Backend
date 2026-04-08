# 🔒 Production-Level Role-Based Access Control (RBAC) - Complete Implementation

## Architecture Overview

This document describes the complete role-based access control system for the Expense Tracker application.

---

## 1. Access Control Matrix

| Endpoint | PUBLIC | USER | ADMIN | Notes |
|----------|--------|------|-------|-------|
| **AUTH** | | | | |
| POST /api/auth/register | ✅ | ✗ | ✗ | Register as USER (default) |
| POST /api/auth/register/admin | ✅ | ✗ | ✗ | Register with company email validation |
| POST /api/auth/login | ✅ | ✗ | ✗ | Login only (username + password) |
| **USER DATA** | | | | |
| GET /api/users/me | ✗ | ✅ | ✅ | Own profile |
| PUT /api/users/me | ✗ | ✅ | ✅ | Update own profile |
| POST /api/users/change-password | ✗ | ✅ | ✅ | Change own password |
| DELETE /api/users/me | ✗ | ✅ | ✅ | Delete own account |
| **EXPENSES** | | | | |
| GET /api/expenses | ✗ | ✅ | ✅ | Own expenses (USER), all (ADMIN) |
| POST /api/expenses | ✗ | ✅ | ✅ | Create own expense |
| GET /api/expenses/{id} | ✗ | ✅ | ✅ | View if owner or ADMIN |
| PUT /api/expenses/{id} | ✗ | ✅ | ✅ | Edit if owner or ADMIN |
| DELETE /api/expenses/{id} | ✗ | ✅ | ✅ | Delete if owner or ADMIN |
| **CATEGORIES** | | | | |
| GET /api/categories | ✗ | ✅ | ✅ | Own categories (USER), all (ADMIN) |
| POST /api/categories | ✗ | ✅ | ✅ | Create own category |
| PUT /api/categories/{id} | ✗ | ✅ | ✅ | Edit if owner or ADMIN |
| DELETE /api/categories/{id} | ✗ | ✅ | ✅ | Delete if owner or ADMIN |
| **ADMIN** | | | | |
| GET /api/admin/dashboard | ✗ | ✗ | ✅ | Admin dashboard stats |
| GET /api/admin/users | ✗ | ✗ | ✅ | List all users |
| GET /api/admin/users/{id} | ✗ | ✗ | ✅ | User details |
| PUT /api/admin/users/{id}/promote | ✗ | ✗ | ✅ | Promote to ADMIN |
| PUT /api/admin/users/{id}/demote | ✗ | ✗ | ✅ | Demote to USER |
| DELETE /api/admin/users/{id} | ✗ | ✗ | ✅ | Delete user |
| GET /api/admin/expenses | ✗ | ✗ | ✅ | All system expenses |
| GET /api/admin/analytics | ✗ | ✗ | ✅ | System-wide analytics |

---

## 2. JWT Token Structure

### Generated Token
```json
{
  "sub": "johndoe",              // username
  "role": "USER",                // Role (USER or ADMIN)
  "userId": 1,                   // User ID
  "iat": 1704067200,            // Issued at
  "exp": 1704153600             // Expires (24 hours)
}
```

### Token Usage
- Sent in every request header: `Authorization: Bearer {token}`
- Extracted by JwtFilter
- Role is extracted from token (NOT from database)
- Authorities are created for Spring Security

---

## 3. Backend Classes & Responsibilities

### Core Security Classes

**JwtUtil.java** (Updated)
```java
// Generate token WITH role
public static String generateToken(User user)

// Extract role from token
public static String extractRole(String token)

// Extract userId from token
public static Long extractUserId(String token)
```

**JwtFilter.java** (Updated)
- Extracts token from Authorization header
- Calls JwtUtil to extract username and role
- Creates SimpleGrantedAuthority with ROLE_ prefix
- Sets SecurityContext for Spring Security authorization

**SecurityConfig.java** (Updated)
- PERMITALL: `/api/auth/**`
- ADMIN ONLY: `/api/admin/**`
- USER + ADMIN: `/api/user/**`, `/api/expenses/**`, `/api/categories/**`
- AUTHENTICATED: Everything else

### Authentication Classes

**AuthService.java** (New Logic)
```java
// Regular user registration (default USER role)
public AuthResponse register(User user)

// Admin registration (company email validation)
public AuthResponse registerAdmin(User user)

// Login (returns JWT with role)
public AuthResponse login(String username, String password)
```

**AdminRegistrationValidator.java** (New)
```java
// Check if email is company email
public boolean isValidCompanyEmail(String email)

// Generate OTP (simulated)
public String generateAndSimulateOTP(String email)

// Validate OTP (simulated)
public boolean validateOTP(String email, String otp)
```

**AuthController.java** (Updated)
- POST `/api/auth/register` → Regular user
- POST `/api/auth/register/admin` → Company email validated
- POST `/api/auth/login` → Username + password

---

## 4. DTOs

**AuthRequest.java** (Request)
- name, email, username, password
- Used for registration endpoints
- NO role field (backend controls)

**LoginRequest.java** (Request)
- username, password
- Used for login endpoint

**AuthResponse.java** (Response)
- token, userId, username, email, role, name, message
- Returned by all auth endpoints

---

## 5. Entity Relationships

```
User (id, name, email, username, password, role)
  ├── 1 ─→ Many: Expenses
  └── 1 ─→ Many: Categories

Expense (id, title, amount, user_id, category_id, date)
  └── Many ─→ 1: User

Category (id, name, user_id)
  └── Many ─→ 1: User
```

**Important**: Both Expense and Category have `user_id` foreign key. This allows:
- Users to see only their own data
- ADMIN to see all data
- Service layer validates ownership

---

## 6. Role-Based Access Implementation

### Frontend
1. **Token Decoding**: Decode JWT and extract role
2. **Conditional Routes**: Show routes based on role
3. **API Calls**: Send token in Authorization header
4. **Error Handling**: Handle 403 Forbidden responses

### Backend
1. **SecurityConfig**: Define route-level auth rules
2. **JwtFilter**: Extract role from token
3. **Service Layer**: Validate data ownership (USER can only see own data)
4. **Controller**: Return appropriate responses

### Example: Expense Access

```java
// Controller receives request
String username = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
Long userId = userService.getUserByUsername(username).getId();

// Service checks if user owns the expense OR is ADMIN
// If USER: validate userId == expense.userId
// If ADMIN: allow access to any expense
```

---

## 7. Security Best Practices Implemented

✅ **Password Security**
- Passwords hashed with BCrypt
- Never store plain text
- Never return password in API

✅ **JWT Security**
- Include role in token (don't query database for auth)
- Include userId for quick lookups
- Stateless (no session storage required)
- 24-hour expiration

✅ **Authorization Security**
- Role extracted from token (trust JWT)
- Service layer validates data ownership
- Admin can override user restrictions
- No client-side role trust

✅ **Email Validation**
- Company email required for ADMIN
- Backend strictly enforces rules
- Frontend cannot bypass validation

✅ **CORS & CSRF**
- CSRF disabled for JWT API
- CORS enabled (configure in production)
- Stateless sessions

---

## 8. Testing the Implementation

### Test 1: Register as USER
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John User",
    "email": "john@gmail.com",
    "username": "johnuser",
    "password": "password123"
  }'
```

**Response**: 201 Created
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "johnuser",
  "email": "john@gmail.com",
  "role": "USER",
  "name": "John User",
  "message": "User registered successfully"
}
```

### Test 2: Register as ADMIN (Company Email)
```bash
curl -X POST http://localhost:8080/api/auth/register/admin \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin User",
    "email": "admin@company.com",
    "username": "adminuser",
    "password": "password123"
  }'
```

**Response**: 201 Created
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 2,
  "username": "adminuser",
  "email": "admin@company.com",
  "role": "ADMIN",
  "name": "Admin User",
  "message": "Admin registered successfully!"
}
```

### Test 3: Register as ADMIN (Non-Company Email)
```bash
curl -X POST http://localhost:8080/api/auth/register/admin \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fake Admin",
    "email": "fake@gmail.com",
    "username": "fakeadmin",
    "password": "password123"
  }'
```

**Response**: 201 Created (falls back to USER)
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 3,
  "username": "fakeadmin",
  "email": "fake@gmail.com",
  "role": "USER",  // ← Registered as USER (company email required)
  "name": "Fake Admin",
  "message": "User registered successfully. Note: Admin role requires company email."
}
```

### Test 4: Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "adminuser",
    "password": "password123"
  }'
```

**Response**: 200 OK
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 2,
  "username": "adminuser",
  "email": "admin@company.com",
  "role": "ADMIN",
  "name": "Admin User",
  "message": "Login successful"
}
```

### Test 5: Access Admin Endpoint (ADMIN User)
```bash
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**Response**: 200 OK (admin token)

### Test 6: Access Admin Endpoint (USER User)
```bash
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer {user_token}"
```

**Response**: 403 Forbidden
```json
{
  "error": "Access Denied",
  "status": 403
}
```

---

## 9. Frontend Implementation Summary

### Authentication Flow
1. User registers → Backend assigns role
2. User login → Backend returns JWT with role
3. Frontend decodes JWT → Extracts role
4. Frontend renders UI based on role:
   - USER → Dashboard only
   - ADMIN → Dashboard + Admin pages
5. Protected routes check role before rendering

### Protected Routes
```jsx
<ProtectedRoute 
  element={<Dashboard />} 
  requiredRole="USER" 
/>

<ProtectedRoute 
  element={<AdminDashboard />} 
  requiredRole="ADMIN" 
/>
```

### Token Decoding
```javascript
import { jwtDecode }from 'jwt-decode';

const token = localStorage.getItem('token');
const decoded = jwtDecode(token);
const role = decoded.role;  // USER or ADMIN
```

---

## 10. Production Checklist

- [ ] Update JWT secret to strong random value (environment variable)
- [ ] Enable HTTPS (required for production)
- [ ] Configure CORS for your domain
- [ ] Implement email OTP service for ADMIN verification
- [ ] Add refresh tokens (long-lived for renewal)
- [ ] Add rate limiting on auth endpoints
- [ ] Add audit logging for admin actions
- [ ] Add request/response logging
- [ ] Set up database backup strategy
- [ ] Add monitoring and alerting
- [ ] Add password complexity requirements
- [ ] Add account lockout after failed attempts
- [ ] Implement 2FA for admin accounts
- [ ] Regular security audits

---

## 11. File Changes Summary

### New Files Created
- `AdminRegistrationValidator.java` - Email validation & OTP simulation
- `LoginRequest.java` - Login DTO

### Modified Files
- `JwtUtil.java` - Now includes role in token
- `JwtFilter.java` - Extracts role from token
- `AuthService.java` - Secure admin registration logic
- `AuthRequest.java` - Removed role field
- `AuthController.java` - Separate register/register-admin/login endpoints
- `SecurityConfig.java` - Enhanced authorization rules
- `AuthResponse.java` - Added user details fields

### Unchanged Files
- `User.java` - Already has role field
- `Expense.java` - Already linked to User
- `Category.java` - Already linked to User
- `AdminController.java` - Already has admin endpoints
- `ExpenseController.java` - Works with current security

---

## Next Steps

1. ✅ Backend implementation complete
2. ⏳ Frontend integration pending:
   - Update Register component
   - Update Login component
   - Add token decoding utility
   - Create ProtectedRoute component
   - Add role-based route protection
   - Create Admin pages
   - Update sidebars based on role
3. ⏳ Testing & validation
4. ⏳ Production deployment

