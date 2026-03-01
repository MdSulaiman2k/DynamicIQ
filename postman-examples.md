# Postman / API Examples

Base URL: `http://localhost:8080`

## 1. Signup

**POST** `/auth/signup`

Headers:
- `Content-Type: application/json`

Body (raw JSON):
```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "secret123",
  "phoneNumber": "+1234567890"
}
```

Response (200):
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "jane@example.com",
  "name": "Jane Doe"
}
```

---

## 2. Login

**POST** `/auth/login`

Headers:
- `Content-Type: application/json`

Body (raw JSON):
```json
{
  "email": "jane@example.com",
  "password": "secret123"
}
```

Response (200): same shape as signup (token, type, userId, email, name).

Error (401): `{ "message": "Invalid email or password", ... }`

---

## 3. Get current user (protected)

**GET** `/users/me`

Headers:
- `Authorization: Bearer <paste-token-from-login-or-signup>`

Response (200):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Jane Doe",
  "email": "jane@example.com",
  "phoneNumber": "+1234567890",
  "accountId": null,
  "createdAt": "2025-03-01T12:00:00Z",
  "updatedAt": "2025-03-01T12:00:00Z"
}
```

---

## 4. Google OAuth2

In browser: open  
`http://localhost:8080/oauth2/authorization/google`  
After Google consent, backend redirects to:  
`http://localhost:5173/dashboard?token=<jwt>`

Use that token in `Authorization: Bearer <token>` for `/users/me`.
