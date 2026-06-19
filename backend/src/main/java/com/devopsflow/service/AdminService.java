package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.User;
import com.devopsflow.entity.Role;
import com.devopsflow.exception.ConflictException;
import com.devopsflow.exception.ResourceNotFoundException;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AdminService {
    private final UserRepository users;
    private final CurrentUserService currentUser;
    private final EntityMapper mapper;
    @Transactional(readOnly = true) public Page<UserSummary> users(Pageable pageable) { return users.findAll(pageable).map(mapper::user); }
    @Transactional public UserSummary updateRole(Long id, RoleUpdateRequest request) {
        User user = find(id);
        User actor = currentUser.get();
        if (actor.getId().equals(user.getId()) && request.role() != Role.ADMIN) {
            throw new AccessDeniedException("Administrators cannot demote themselves");
        }
        guardFinalActiveAdmin(user, request.role() != Role.ADMIN);
        user.setRole(request.role());
        return mapper.user(users.save(user));
    }
    @Transactional public UserSummary toggleEnabled(Long id) {
        User user = find(id);
        User actor = currentUser.get();
        if (actor.getId().equals(user.getId())) {
            throw new AccessDeniedException("Administrators cannot disable themselves");
        }
        guardFinalActiveAdmin(user, user.isEnabled());
        user.setEnabled(!user.isEnabled());
        return mapper.user(users.save(user));
    }
    private User find(Long id) { return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id)); }
    private void guardFinalActiveAdmin(User user, boolean removesActiveAdmin) {
        if (removesActiveAdmin && user.isEnabled() && user.getRole() == Role.ADMIN
                && users.countByRoleAndEnabledTrue(Role.ADMIN) <= 1) {
            throw new ConflictException("The final active administrator cannot be disabled or demoted");
        }
    }
}
