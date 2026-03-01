package com.dynamiciq.auth.config;

import com.dynamiciq.auth.dto.AuthResponseDto;
import com.dynamiciq.auth.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2SuccessHandler.class);

    private final AuthService authService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public OAuth2SuccessHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        if (name == null && oauth2User.getAttributes().containsKey("email")) {
            Map<String, Object> attrs = oauth2User.getAttributes();
            if (attrs.containsKey("given_name") || attrs.containsKey("family_name")) {
                String given = attrs.get("given_name") != null ? String.valueOf(attrs.get("given_name")) : "";
                String family = attrs.get("family_name") != null ? String.valueOf(attrs.get("family_name")) : "";
                name = (given + " " + family).trim();
            }
        }
        if (email == null) {
            email = (String) oauth2User.getAttributes().get("email");
        }
        if (name == null) {
            name = (String) oauth2User.getAttribute("name");
        }
        if (name == null || name.isBlank()) {
            name = email != null ? email : "User";
        }

        log.info("OAuth2 login success for email: {}", email);
        AuthResponseDto authResponse = authService.handleOAuth2User(email, name);

        String redirectUrl = frontendUrl + "/dashboard?token=" + authResponse.getToken();
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
