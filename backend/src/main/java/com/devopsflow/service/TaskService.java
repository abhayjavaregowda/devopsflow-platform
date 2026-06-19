package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.exception.ResourceNotFoundException;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service @RequiredArgsConstructor
public class TaskService {
    private final TeamTaskRepository tasks;
    private final UserRepository users;
    private final ProjectService projectService;
    private final CurrentUserService currentUser;
    private final ProjectAccessService access;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public Page<TaskResponse> list(Long projectId, Long assigneeId, Pageable pageable) {
        Page<TeamTask> page = projectId != null ? tasks.findByProjectId(projectId, pageable) : assigneeId != null ? tasks.findByAssigneeId(assigneeId, pageable) : tasks.findAll(pageable);
        return page.map(mapper::task);
    }
    @Transactional
    public TaskResponse create(TaskRequest request) {
        Project project = projectService.find(request.projectId());
        access.requireTaskCreate(project);
        User assignee = findUser(request.assigneeId());
        access.requireAssigneeMember(project, assignee);
        return mapper.task(tasks.save(build(new TeamTask(), request, project, assignee, true)));
    }
    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        TeamTask task = find(id);
        access.requireTaskUpdate(task);
        User actor = access.currentUser();
        Project targetProject = projectService.find(request.projectId());
        if (!access.isProjectManager(actor, task.getProject())) {
            if (!Objects.equals(task.getProject().getId(), targetProject.getId())
                    || !Objects.equals(request.assigneeId(), actor.getId())) {
                throw new AccessDeniedException("Assigned contributors cannot reassign or move tasks");
            }
        } else if (!access.isAdmin(actor)) {
            access.requireProjectManager(targetProject);
        }
        User assignee = findUser(request.assigneeId());
        access.requireAssigneeMember(targetProject, assignee);
        return mapper.task(tasks.save(build(task, request, targetProject, assignee, false)));
    }
    @Transactional public void delete(Long id) { TeamTask task = find(id); access.requireTaskDelete(task); tasks.delete(task); }
    private TeamTask build(TeamTask task, TaskRequest request, Project project, User assignee, boolean create) {
        task.setTitle(request.title()); task.setDescription(request.description()); task.setStatus(request.status()); task.setPriority(request.priority());
        task.setProject(project); task.setAssignee(assignee);
        task.setDueDate(request.dueDate()); if (create) task.setCreatedBy(currentUser.get()); return task;
    }
    private User findUser(Long id) { return id == null ? null : users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id)); }
    private TeamTask find(Long id) { return tasks.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task", id)); }
}
