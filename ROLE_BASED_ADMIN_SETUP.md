# 🔐 Role-Based Authentication & Admin Setup Guide

## ✅ What's Implemented

Your Expense Tracker now has a complete **role-based access control system** with two roles:
- **USER** - Regular users managing expenses
- **ADMIN** - System administrators with elevated privileges

---

## 🏗️ Backend Implementation

### 1. **Role Enum**
- Location: `src/main/java/com/finance/security/Role.java`
- Defines: `USER`, `ADMIN`

### 2. **User Entity**
- Has role field: `@Enumerated(EnumType.STRING) private Role role;`
- Defaults to `USER` on registration

### 3. **JWT & Security**
- ✅ JWT tokens are generated correctly
- ✅ JwtFilter extracts user roles and sets Spring Security authorities
- ✅ SecurityConfig restricts `/api/admin/**` endpoints to `ROLE_ADMIN` users

### 4. **API Endpoints**

#### **Authentication Endpoints**
```
POST /api/auth/register
  - Register as regular USER (default)
  - Payload: { name, email, username, password, role: "USER" }
  - Returns: { token, userId, username, email, role, name, message }

POST /api/auth/register/admin
  - Register new ADMIN user (for setup/testing)
  - Payload: { name, email, username, password }
  - Returns: { token, userId, username, email, role: "ADMIN", name, message }

POST /api/auth/login
  - Login with username + password
  - Returns: { token, userId, username, email, role, name, message }
```

#### **Admin-Only Endpoints** (Require ADMIN role)
```
GET /api/admin/dashboard
  - Admin dashboard overview
  - Returns: { totalUsers, totalAdmins, regularUsers }

GET /api/admin/users?page=0&size=10
  - List all users (paginated)
  - Returns: Page of UserDTO objects

GET /api/admin/users/{userId}
  - Get specific user details
  - Returns: UserDTO with role info

PUT /api/admin/users/{userId}/promote
  - Promote regular USER to ADMIN
  - Returns: Updated UserDTO with ADMIN role

PUT /api/admin/users/{userId}/demote
  - Demote ADMIN to regular USER
  - Returns: Updated UserDTO with USER role

DELETE /api/admin/users/{id}
  - Delete a user from system
  - Returns: Success message

GET /api/admin/expenses?page=0&size=20
  - Get all system expenses (all users)
  - Returns: List of ExpenseDTO

GET /api/admin/analytics
  - Global system analytics
  - Returns: { totalUsers, totalExpenses, totalAmount, averageExpensePerUser }
```

---

## 🧪 Testing Workflow

### **Test 1: Register as Regular USER**

**Frontend**: Open `http://localhost:5174/register`
1. Select "User" account type
2. Fill in:
   - Name: `John Doe`
   - Email: `john@example.com`
   - Username: `johndoe`
   - Password: `password123`
3. Click "Create Account"
4. ✅ Should redirect to `/dashboard`
5. ✅ JWT stored in `localStorage.token`
6. ✅ User data stored in `localStorage.user`

**Postman** (Alternative):
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "username": "johndoe",
  "password": "password123",
  "role": "USER"
}
```

**Expected Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "role": "USER",
  "name": "John Doe",
  "message": "User registered successfully"
}
```

---

### **Test 2: Register as ADMIN**

**Frontend**: Open `http://localhost:5174/register`
1. Select "Admin" account type
2. Fill in:
   - Name: `Admin User`
   - Email: `admin@company.com` (⚠️ Must end with @company.com)
   - Username: `adminuser`
   - Password: `password123`
3. Click "Create Account"
4. ⚠️ Frontend will request OTP (backend endpoint not yet implemented)
   - For testing, bypass by using Postman below

**Postman** (Direct Admin Registration):
```
POST http://localhost:8080/api/auth/register/admin
Content-Type: application/json

{
  "name": "Admin User",
  "email": "admin@company.com",
  "username": "adminuser",
  "password": "password123"
}
```

**Expected Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 2,
  "username": "adminuser",
  "email": "admin@company.com",
  "role": "ADMIN",
  "name": "Admin User",
  "message": "User registered successfully"
}
```

---

### **Test 3: Login**

**Frontend**: Open `http://localhost:5174/login`
1. Enter username: `adminuser`
2. Enter password: `password123`
3. Click "Login"
4. ✅ Should redirect to `/admin` (if ADMIN) or `/dashboard` (if USER)
5. ✅ Token and user data stored

**Postman**:
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "adminuser",
  "password": "password123"
}
```

---

### **Test 4: Admin Dashboard Access**

**Postman** (with ADMIN token):
```
GET http://localhost:8080/api/admin/dashboard
Authorization: Bearer {admin_token_from_login}
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Admin dashboard retrieved successfully",
  "data": {
    "totalUsers": 2,
    "totalAdmins": 1,
    "regularUsers": 1
  }
}
```

---

### **Test 5: Regular USER Accessing Admin Endpoint**

**Postman** (with USER token):
```
GET http://localhost:8080/api/admin/dashboard
Authorization: Bearer {user_token_from_login}
```

**Expected Response** (403 Forbidden):
```json
{
  "error": "Access Denied",
  "status": 403
}
```

✅ **This proves role-based authorization is working!**

---

### **Test 6: Promote USER to ADMIN**

**Prerequisite**: 
- You must be logged in as ADMIN
- You need the user ID to promote (from previous registration)

**Postman**:
```
PUT http://localhost:8080/api/admin/users/{userId}/promote
Authorization: Bearer {admin_token}
```

**Example** (promote user ID 1 to ADMIN):
```
PUT http://localhost:8080/api/admin/users/1/promote
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "User promoted to ADMIN successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "username": "johndoe",
    "email": "john@example.com",
    "role": "ADMIN",  // ← Changed from USER
    "createdAt": "2025-01-10T10:30:00",
    "updatedAt": "2025-01-10T11:00:00"
  }
}
```

---

### **Test 7: Demote ADMIN to USER**

**Postman**:
```
PUT http://localhost:8080/api/admin/users/{userId}/demote
Authorization: Bearer {admin_token}
```

**Expected Response** (same as above but role = "USER")

---

## 📱 Frontend Integration

### **Updated Components**

1. **Register.jsx**
   - ✅ Role selection (USER / ADMIN buttons)
   - ✅ Conditional OTP flow for ADMINS
   - ✅ Uses `/auth/register/admin` endpoint for ADMIN registration
   - ✅ Stores user data from response

2. **Login.jsx**
   - ✅ Returns user role in response
   - ✅ Stores user data in localStorage
   - ✅ Redirects to `/admin` for ADMIN users
   - ✅ Redirects to `/dashboard` for regular users

3. **localStorage Keys**
   ```javascript
   localStorage.getItem("token")        // JWT token
   localStorage.getItem("user")          // User object: { userId, username, email, role, name }
   localStorage.getItem("savedCredentials")  // For "Remember Me"
   ```

---

## 🛡️ Security Best Practices

### ✅ **Currently Implemented**
1. Passwords are hashed with BCrypt
2. JWT tokens expire after 24 hours
3. Admin endpoints are protected with `@PreAuthorize` or `hasRole("ADMIN")`
4. CORS is configured
5. CSRF protection disabled (for API), but enable in production if using cookies

### ⚠️ **Still Need Implementation** (Backend)
1. **Email OTP Service**
   - Endpoints: `POST /api/auth/request-otp`, `POST /api/auth/verify-otp`
   - For ADMIN registration verification
   - Send 6-digit code to email, 5-minute expiry

2. **Password Reset**
   - Endpoints: `POST /api/auth/forgot-password`, `POST /api/auth/reset-password`
   - Generate secure reset tokens
   - Validate token expiry (1 hour)

3. **Role-Based Features** (Authorization Rules)
   - Restrict expense viewing to own user + ADMIN
   - Restrict category management to own user + ADMIN
   - Add `@PreAuthorize` to controller methods

---

## 🚀 Next Steps

1. **Test the flow** using the above Postman requests
2. **Create OTP Service** for email-based verification
3. **Add Admin Dashboard UI** (Admin-only pages)
4. **Implement Role Checks** in all endpoints
5. **Add Audit Logging** (who did what and when)
6. **Production Security**:
   - Use stronger JWT secret (environment variable)
   - Enable HTTPS
   - Add rate limiting
   - Implement JWT refresh tokens

---

## 📋 Quick Reference

| Feature | Status | Location |
|---------|--------|----------|
| Role Enum | ✅ Done | `security/Role.java` |
| User Entity Role | ✅ Done | `entity/User.java` |
| JWT Generation | ✅ Done | `security/JwtUtil.java` |
| Role in JWT | ⚠️ Partial | Uses user lookup, could store in JWT |
| JwtFilter | ✅ Done | `security/JwtFilter.java` |
| Security Config | ✅ Done | `config/SecurityConfig.java` |
| Auth Service | ✅ Done | `auth/AuthService.java` |
| Auth Controller | ✅ Done | `auth/AuthController.java` |
| Admin Controller | ✅ Done | `controller/AdminController.java` |
| Register Endpoint | ✅ Done | `POST /api/auth/register` |
| Admin Register Endpoint | ✅ Done | `POST /api/auth/register/admin` |
| Login Endpoint | ✅ Done | `POST /api/auth/login` |
| Admin Endpoints | ✅ Done | `GET/PUT/DELETE /api/admin/**` |
| Frontend Register | ✅ Done | `pages/Register.jsx` |
| Frontend Login | ✅ Done | `pages/Login.jsx` |
| OTP Service | ❌ Pending | Needed for email verification |
| Password Reset | ❌ Pending | `pages/ForgotPassword.jsx` (UI only) |

