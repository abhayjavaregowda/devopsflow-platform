package com.devopsflow.service;

import com.devopsflow.entity.User;
import com.devopsflow.exception.ResourceNotFoundException;
import com.devopsflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class CurrentUserService {
    private final UserRepository users;
    public User get() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResourceNotFoundException("User", email));
    }
}
