package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.RoleUpdateRequest;
import com.devopsflow.entity.Role;
import com.devopsflow.entity.User;
import com.devopsflow.exception.ConflictException;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {
    @Mock UserRepository users;
    @Mock CurrentUserService currentUser;
    AdminService service;

    @BeforeEach void setUp() {
        service = new AdminService(users, currentUser, new EntityMapper());
    }

    @Test void adminCannotDisableOrDemoteSelf() {
        User admin = admin(1L);
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        when(currentUser.get()).thenReturn(admin);

        assertThrows(AccessDeniedException.class, () -> service.toggleEnabled(1L));
        assertThrows(AccessDeniedException.class, () -> service.updateRole(1L, new RoleUpdateRequest(Role.DEVELOPER)));
        verify(users, never()).save(any());
    }

    @Test void finalActiveAdminCannotBeDemoted() {
        User actor = admin(1L);
        User finalAdmin = admin(2L);
        when(users.findById(2L)).thenReturn(Optional.of(finalAdmin));
        when(currentUser.get()).thenReturn(actor);
        when(users.countByRoleAndEnabledTrue(Role.ADMIN)).thenReturn(1L);

        assertThrows(ConflictException.class,
                () -> service.updateRole(2L, new RoleUpdateRequest(Role.DEVOPS_MANAGER)));
        verify(users, never()).save(any());
    }

    private User admin(long id) {
        User user = User.builder().name("Admin").email(id + "@test.com").role(Role.ADMIN).enabled(true).build();
        user.setId(id);
        return user;
    }
}
