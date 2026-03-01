# DynamicIQ Authentication System

Production-ready full-stack authentication with **React (Vite)**, **Spring Boot 3**, **MySQL**, **JWT**, and **Google OAuth2**.

## Features

- **Email + Password**: Signup and login with BCrypt
- **Google OAuth2**: Sign in with Google (create user if new)
- **JWT**: Stateless, 24h expiry, HS256
- **Protected routes**: Frontend and backend
- **Clean architecture**: Controllers, services, DAOs, repositories, DTOs

## Prerequisites

- **JDK 17+**
- **Node.js 18+** and npm
- **MySQL 8** (or 5.7+)
- **Google OAuth2** credentials (optional, for Google login)

---

## Backend (Spring Boot)

### 1. MySQL

Create database (optional; app can create it if `createDatabaseIfNotExist=true`):

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS dynamiciq_auth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

Or run the provided schema:

```bash
mysql -u root -p < schema.sql
```

### 2. Configuration

Edit `backend/src/main/resources/application.yml` or use environment variables:

| Variable | Description | Example |
|----------|-------------|---------|
| `DB_USERNAME` | MySQL user | `root` |
| `DB_PASSWORD` | MySQL password | (empty or your password) |
| `JWT_SECRET` | Secret for JWT (min 32 chars for HS256) | long-random-string-32-chars-minimum |
| `GOOGLE_CLIENT_ID` | Google OAuth2 client ID | from Google Cloud Console |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 client secret | from Google Cloud Console |
| `FRONTEND_URL` | Frontend URL (for OAuth redirect) | `http://localhost:5173` |
| `SERVER_PORT` | Backend port | `8080` |

**Google OAuth2:**

1. Go to [Google Cloud Console](https://console.cloud.google.com/) → APIs & Services → Credentials.
2. Create **OAuth 2.0 Client ID** (Web application).
3. Add **Authorized redirect URI**: `http://localhost:8080/login/oauth2/code/google` (or your backend URL + this path).
4. Set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`.

### 3. Run

```bash
cd backend
mvn spring-boot:run
```

(Or add the [Maven Wrapper](https://maven.apache.org/wrapper/) and use `./mvnw spring-boot:run`.)

Backend: **http://localhost:8080**

---

## Frontend (React + Vite)

### 1. Install and run

```bash
cd frontend
npm install
npm run dev
```

Frontend: **http://localhost:5173**

### 2. Environment (optional)

Create `frontend/.env`:

```env
# API base (default: /api, uses Vite proxy in dev)
VITE_API_URL=/api

# Backend URL for OAuth redirect (required in dev for Google login)
VITE_BACKEND_URL=http://localhost:8080
```

Without `VITE_BACKEND_URL`, "Continue with Google" will point to the same origin; in dev you need it so the browser hits the backend at 8080.

---

## API Overview

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | Email/password login → JWT |
| POST | `/auth/signup` | Create user → JWT (no Account created) |
| GET | `/oauth2/authorization/google` | Redirect to Google OAuth |
| GET | `/users/me` | Current user (requires `Authorization: Bearer <token>`) |

### Postman examples

- **Login**: POST `http://localhost:8080/auth/login`  
  Body (JSON): `{ "email": "user@example.com", "password": "password" }`

- **Signup**: POST `http://localhost:8080/auth/signup`  
  Body (JSON): `{ "name": "Jane", "email": "jane@example.com", "password": "secret123", "phoneNumber": "+1234567890" }`

- **Me**: GET `http://localhost:8080/users/me`  
  Header: `Authorization: Bearer <your-jwt>`

---

## Project layout

```
backend/
  config/          SecurityConfig, JwtService, JwtAuthenticationFilter
  controller/       AuthController, UserController
  service/          AuthService, UserService, UserMapper
  dao/              UserDao, AccountDao
  repository/       UserRepository, AccountRepository
  dto/              AuthResponseDto, LoginRequestDto, SignupRequestDto, UserResponseDto
  entity/           User, Account
  exception/        GlobalExceptionHandler, custom exceptions

frontend/
  src/
    pages/          Login, Signup, Dashboard
    services/       authService.js
    context/        AuthContext.jsx
    components/     ProtectedRoute.jsx
```

---

## Notes

- **Account** table exists but is **not** created automatically on signup (per requirements).
- **JWT** stores `userId` and `email`; expiry 24 hours.
- **Passwords** hashed with BCrypt; `encoded_password` is null for Google-only users.
- Use **jakarta.*** imports (Spring Boot 3); IDs are **UUID**.
