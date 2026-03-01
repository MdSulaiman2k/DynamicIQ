package com.dynamiciq.auth.service;

import com.dynamiciq.auth.config.JwtService;
import com.dynamiciq.auth.dao.UserDao;
import com.dynamiciq.auth.dto.AuthResponseDto;
import com.dynamiciq.auth.dto.LoginRequestDto;
import com.dynamiciq.auth.dto.SignupRequestDto;
import com.dynamiciq.auth.entity.User;
import com.dynamiciq.auth.exception.BadCredentialsException;
import com.dynamiciq.auth.exception.DuplicateEmailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String BEARER = "Bearer";

    private final UserDao userDao;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserDao userDao, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto request) {
        User user = userDao.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (user.getEncodedPassword() == null) {
            throw new BadCredentialsException("Please sign in with Google");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getEncodedPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        log.info("User logged in: {}", user.getEmail());
        return AuthResponseDto.builder()
                .token(token)
                .type(BEARER)
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @Transactional
    public AuthResponseDto signup(SignupRequestDto request) {
        if (userDao.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered");
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .encodedPassword(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .build();
        user = userDao.save(user);
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        log.info("User signed up: {}", user.getEmail());
        return AuthResponseDto.builder()
                .token(token)
                .type(BEARER)
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @Transactional
    public AuthResponseDto handleOAuth2User(String email, String name) {
        User user = userDao.findByEmail(email).orElse(null);
        if (user == null) {
            user = User.builder()
                    .email(email)
                    .name(name != null ? name : email)
                    .encodedPassword(null)
                    .build();
            user = userDao.save(user);
            log.info("Created new user from OAuth2: {}", email);
        } else {
            log.info("Existing user logged in via OAuth2: {}", email);
        }
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponseDto.builder()
                .token(token)
                .type(BEARER)
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }
}
