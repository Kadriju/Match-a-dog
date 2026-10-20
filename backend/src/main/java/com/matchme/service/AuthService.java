package com.matchme.service;

import com.matchme.dto.RegisterRequest;
import com.matchme.entity.AppUser;
import com.matchme.exception.EmailAlreadyUsedException;
import com.matchme.repository.AppUserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public Long register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setName(request.name().trim());
        user.setRole(request.role());

        try {
            return users.saveAndFlush(user).getId();
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException();
        }
    }
}