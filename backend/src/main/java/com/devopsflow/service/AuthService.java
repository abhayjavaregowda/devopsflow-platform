package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.exception.ConflictException;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.UserRepository;
import com.devopsflow.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EntityMapper mapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmailIgnoreCase(request.email())) throw new ConflictException("An account with this email already exists");
        User user = users.save(User.builder().name(request.name().trim()).email(request.email().trim().toLowerCase())
                .password(encoder.encode(request.password())).role(Role.DEVELOPER).enabled(true).build());
        return new AuthResponse(jwtService.generateToken(user), "Bearer", mapper.user(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = users.findByEmailIgnoreCase(request.email()).orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        return new AuthResponse(jwtService.generateToken(user), "Bearer", mapper.user(user));
    }
}
