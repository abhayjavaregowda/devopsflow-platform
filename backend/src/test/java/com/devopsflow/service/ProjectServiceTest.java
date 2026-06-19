package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    @Mock ProjectRepository projects; @Mock UserRepository users; @Mock CurrentUserService currentUser; @Mock ProjectAccessService access;
    ProjectService service;
    @BeforeEach void setUp() { service = new ProjectService(projects, users, currentUser, access, new EntityMapper()); }
    @Test void createAddsOwnerAsMember() {
        User owner = User.builder().name("Owner").email("owner@test.com").role(Role.DEVOPS_MANAGER).build();
        when(currentUser.get()).thenReturn(owner); when(projects.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ProjectResponse result = service.create(new ProjectRequest("Platform", "PLAT", "Core", "https://github.com/acme/core", true));
        assertEquals("PLAT", result.key()); assertEquals(1, result.members().size()); verify(projects).save(any(Project.class));
    }
}
