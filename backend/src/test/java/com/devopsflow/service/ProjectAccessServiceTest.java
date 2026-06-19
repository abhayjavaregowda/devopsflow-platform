package com.devopsflow.service;

import com.devopsflow.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.LinkedHashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectAccessServiceTest {
    @Mock CurrentUserService currentUser;

    @Test void managerCannotModifyUnassignedProject() {
        User manager = user(10L, Role.DEVOPS_MANAGER);
        Project project = Project.builder().owner(user(20L, Role.ADMIN)).members(new LinkedHashSet<>()).build();
        when(currentUser.get()).thenReturn(manager);

        ProjectAccessService access = new ProjectAccessService(currentUser);

        assertThrows(AccessDeniedException.class, () -> access.requireProjectManager(project));
    }

    @Test void developerCanUpdateOnlyTheirAssignedTask() {
        User developer = user(10L, Role.DEVELOPER);
        User anotherDeveloper = user(11L, Role.DEVELOPER);
        Project project = Project.builder().owner(user(20L, Role.ADMIN)).build();
        TeamTask assigned = TeamTask.builder().project(project).assignee(developer).build();
        TeamTask unassigned = TeamTask.builder().project(project).assignee(anotherDeveloper).build();
        when(currentUser.get()).thenReturn(developer);

        ProjectAccessService access = new ProjectAccessService(currentUser);

        assertDoesNotThrow(() -> access.requireTaskUpdate(assigned));
        assertThrows(AccessDeniedException.class, () -> access.requireTaskUpdate(unassigned));
    }

    @Test void qaCanTriggerOnlyTestingStagesOnAssignedProject() {
        User qa = user(10L, Role.QA);
        LinkedHashSet<User> members = new LinkedHashSet<>();
        members.add(qa);
        Project project = Project.builder().owner(user(20L, Role.ADMIN)).members(members).build();
        when(currentUser.get()).thenReturn(qa);

        ProjectAccessService access = new ProjectAccessService(currentUser);

        assertDoesNotThrow(() -> access.requirePipelineTrigger(project, PipelineStage.TEST));
        assertThrows(AccessDeniedException.class, () -> access.requirePipelineTrigger(project, PipelineStage.PRODUCTION));
    }

    private User user(long id, Role role) {
        User user = User.builder().name("User").email(id + "@test.com").role(role).build();
        user.setId(id);
        return user;
    }
}
