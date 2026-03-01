package com.dynamiciq.auth.config;

import java.util.UUID;

public class JwtPrincipal {

    private final UUID userId;
    private final String email;

    public JwtPrincipal(UUID userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}
