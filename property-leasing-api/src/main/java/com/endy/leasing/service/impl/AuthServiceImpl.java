package com.endy.leasing.service.impl;

import com.endy.leasing.model.dto.request.LoginRequest;
import com.endy.leasing.model.dto.response.CurrentUserResponse;
import com.endy.leasing.model.dto.response.LoginResponse;
import com.endy.leasing.model.entity.AppUser;
import com.endy.leasing.repository.AppUserRepository;
import com.endy.leasing.security.AuthUser;
import com.endy.leasing.security.JwtAuthenticationConverter;
import com.endy.leasing.security.JwtService;
import com.endy.leasing.service.AuthService;
import com.endy.leasing.utils.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /** Compared when the email is unknown, so a missing user and a wrong password cost the same time. */
    private static final String DUMMY_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOa1x7rMZ3p0FJ8Qm3sN5v9kYq1uXn0W6";

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email().trim()).orElse(null);
        boolean matches = passwordEncoder.matches(request.password(), user != null ? user.getPasswordHash() : DUMMY_HASH);
        if (user == null || !matches || !user.isEnabled()) {
            throw new BadCredentialsException("Bad credentials");
        }
        AuthUser authUser = JwtAuthenticationConverter.toAuthUser(user);
        CurrentUserResponse current = UserMapper.toCurrent(authUser);
        return new LoginResponse(jwtService.issue(user.getId(), user.getEmail()), "Bearer", jwtService.expiresInSeconds(), current);
    }
}
