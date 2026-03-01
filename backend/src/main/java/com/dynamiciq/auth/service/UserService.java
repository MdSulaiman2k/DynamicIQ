package com.dynamiciq.auth.service;

import com.dynamiciq.auth.config.JwtPrincipal;
import com.dynamiciq.auth.dao.UserDao;
import com.dynamiciq.auth.dto.UserResponseDto;
import com.dynamiciq.auth.entity.User;
import com.dynamiciq.auth.exception.ResourceNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserDao userDao;
    private final UserMapper userMapper;

    public UserService(UserDao userDao, UserMapper userMapper) {
        this.userDao = userDao;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public UserResponseDto getCurrentUser() {
        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return getById(principal.getUserId());
    }

    @Transactional(readOnly = true)
    public UserResponseDto getById(UUID id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return userMapper.toDto(user);
    }
}
