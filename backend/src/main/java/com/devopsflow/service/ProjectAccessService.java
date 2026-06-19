package com.devopsflow.service;

import com.devopsflow.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProjectAccessService {
    private final CurrentUserService currentUserService;

    public User currentUser() {
        return currentUserService.get();
    }

    public void requireAdmin() {
        if (!isAdmin(currentUser())) deny("Administrator access is required");
    }

    public void requireProjectManager(Project project) {
        User user = currentUser();
        if (!isAdmin(user) && !(user.getRole() == Role.DEVOPS_MANAGER && isProjectMember(user, project))) {
            deny("You must manage this project to perform this action");
        }
    }

    public void requireIncidentManager(Project project) {
        User user = currentUser();
        boolean assignedOperator = (user.getRole() == Role.DEVOPS_MANAGER || user.getRole() == Role.QA)
                && isProjectMember(user, project);
        if (!isAdmin(user) && !assignedOperator) {
            deny("You must be assigned to this project to manage its incidents");
        }
    }

    public void requirePipelineTrigger(Project project, PipelineStage stage) {
        User user = currentUser();
        if (isAdmin(user)) return;
        boolean manager = user.getRole() == Role.DEVOPS_MANAGER && isProjectMember(user, project);
        boolean qaStage = user.getRole() == Role.QA && isProjectMember(user, project)
                && (stage == PipelineStage.TEST || stage == PipelineStage.SECURITY_SCAN);
        if (!manager && !qaStage) deny("You cannot trigger this pipeline stage for the project");
    }

    public void requireTaskCreate(Project project) {
        User user = currentUser();
        if (!isAdmin(user) && !(user.getRole() == Role.DEVOPS_MANAGER && isProjectMember(user, project))) {
            deny("You must manage this project to create tasks");
        }
    }

    public void requireTaskUpdate(TeamTask task) {
        User user = currentUser();
        boolean manager = user.getRole() == Role.DEVOPS_MANAGER && isProjectMember(user, task.getProject());
        boolean assignedContributor = (user.getRole() == Role.DEVELOPER || user.getRole() == Role.QA)
                && task.getAssignee() != null && Objects.equals(task.getAssignee().getId(), user.getId());
        if (!isAdmin(user) && !manager && !assignedContributor) {
            deny("You can update only tasks assigned to you");
        }
    }

    public void requireTaskDelete(TeamTask task) {
        User user = currentUser();
        if (!isAdmin(user) && !(user.getRole() == Role.DEVOPS_MANAGER && isProjectMember(user, task.getProject()))) {
            deny("You must manage this project to delete tasks");
        }
    }

    public void requireAssigneeMember(Project project, User assignee) {
        if (assignee != null && !isProjectMember(assignee, project)) {
            throw new IllegalArgumentException("Assignee must belong to the project");
        }
    }

    public boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    public boolean isProjectManager(User user, Project project) {
        return isAdmin(user) || (user.getRole() == Role.DEVOPS_MANAGER && isProjectMember(user, project));
    }

    public boolean isProjectMember(User user, Project project) {
        if (user == null || project == null || user.getId() == null) return false;
        if (project.getOwner() != null && Objects.equals(project.getOwner().getId(), user.getId())) return true;
        return project.getMembers() != null && project.getMembers().stream()
                .anyMatch(member -> Objects.equals(member.getId(), user.getId()));
    }

    private void deny(String message) {
        throw new AccessDeniedException(message);
    }
}
