package com.dynamiciq.auth.dto;

import java.util.UUID;

public class AuthResponseDto {

    private String token;
    private String type;
    private UUID userId;
    private String email;
    private String name;

    public AuthResponseDto() {
    }

    public AuthResponseDto(String token, String type, UUID userId, String email, String name) {
        this.token = token;
        this.type = type;
        this.userId = userId;
        this.email = email;
        this.name = name;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String token;
        private String type;
        private UUID userId;
        private String email;
        private String name;

        private Builder() {}

        public Builder token(String token) { this.token = token; return this; }
        public Builder type(String type) { this.type = type; return this; }
        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder name(String name) { this.name = name; return this; }

        public AuthResponseDto build() {
            return new AuthResponseDto(token, type, userId, email, name);
        }
    }
}
