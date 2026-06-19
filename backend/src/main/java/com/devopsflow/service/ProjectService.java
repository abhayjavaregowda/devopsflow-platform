package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.exception.*;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service @RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projects;
    private final UserRepository users;
    private final CurrentUserService currentUser;
    private final ProjectAccessService access;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public Page<ProjectResponse> list(String search, Boolean active, Long userId, Pageable pageable) {
        return projects.search(normalizeSearch(search), active, userId, pageable).map(mapper::project);
    }
    @Transactional(readOnly = true)
    public ProjectResponse get(Long id) { return mapper.project(find(id)); }
    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        access.requireAdmin();
        if (projects.existsByKeyIgnoreCase(request.key())) throw new ConflictException("Project key already exists");
        User owner = currentUser.get();
        Project project = Project.builder().name(request.name()).key(request.key().toUpperCase()).description(request.description())
                .repositoryUrl(request.repositoryUrl()).active(request.active() == null || request.active()).owner(owner)
                .members(new LinkedHashSet<>()).build();
        project.getMembers().add(owner);
        return mapper.project(projects.save(project));
    }
    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = find(id);
        access.requireProjectManager(project);
        if (!project.getKey().equalsIgnoreCase(request.key()) && projects.existsByKeyIgnoreCase(request.key())) throw new ConflictException("Project key already exists");
        project.setName(request.name()); project.setKey(request.key().toUpperCase()); project.setDescription(request.description());
        project.setRepositoryUrl(request.repositoryUrl()); if (request.active() != null) project.setActive(request.active());
        return mapper.project(projects.save(project));
    }
    @Transactional
    public ProjectResponse assignMembers(Long id, AssignMembersRequest request) {
        Project project = find(id);
        access.requireProjectManager(project);
        var members = new LinkedHashSet<>(users.findAllById(request.userIds()));
        if (members.size() != request.userIds().size()) throw new ResourceNotFoundException("One or more users", request.userIds());
        members.add(project.getOwner()); project.setMembers(members);
        return mapper.project(projects.save(project));
    }
    @Transactional public void delete(Long id) { Project project = find(id); access.requireAdmin(); projects.delete(project); }
    public Project find(Long id) { return projects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", id)); }
    private String normalizeSearch(String value) { return value == null || value.isBlank() ? "" : value.trim(); }
}
