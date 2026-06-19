package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.exception.ResourceNotFoundException;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class IncidentService {
    private final IncidentRepository incidents;
    private final DeploymentRepository deployments;
    private final UserRepository users;
    private final ProjectService projectService;
    private final ProjectAccessService access;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public Page<IncidentResponse> list(IncidentStatus status, IncidentSeverity severity, Pageable pageable) {
        Page<Incident> page = status != null && severity != null ? incidents.findByStatusAndSeverity(status, severity, pageable)
                : status != null ? incidents.findByStatus(status, pageable) : severity != null ? incidents.findBySeverity(severity, pageable) : incidents.findAll(pageable);
        return page.map(mapper::incident);
    }
    @Transactional
    public IncidentResponse create(IncidentRequest request) {
        Project project = projectService.find(request.projectId());
        access.requireIncidentManager(project);
        Deployment deployment = findDeployment(request.deploymentId());
        requireDeploymentProject(deployment, project);
        User assignee = findUser(request.assignedToId());
        access.requireAssigneeMember(project, assignee);
        Incident incident = Incident.builder().title(request.title()).description(request.description()).severity(request.severity())
                .status(IncidentStatus.OPEN).project(project).deployment(deployment)
                .assignedTo(assignee).build();
        return mapper.incident(incidents.save(incident));
    }
    @Transactional
    public IncidentResponse update(Long id, IncidentUpdateRequest request) {
        Incident incident = find(id);
        access.requireIncidentManager(incident.getProject());
        if (request.status() != null) incident.setStatus(request.status());
        if (request.severity() != null) incident.setSeverity(request.severity());
        if (request.assignedToId() != null) {
            User assignee = findUser(request.assignedToId());
            access.requireAssigneeMember(incident.getProject(), assignee);
            incident.setAssignedTo(assignee);
        }
        if (request.resolution() != null) incident.setResolution(request.resolution());
        return mapper.incident(incidents.save(incident));
    }
    @Transactional public void delete(Long id) { Incident incident = find(id); access.requireAdmin(); incidents.delete(incident); }
    public Incident find(Long id) { return incidents.findById(id).orElseThrow(() -> new ResourceNotFoundException("Incident", id)); }
    private User findUser(Long id) { return id == null ? null : users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id)); }
    private Deployment findDeployment(Long id) { return id == null ? null : deployments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Deployment", id)); }
    private void requireDeploymentProject(Deployment deployment, Project project) {
        if (deployment != null && !deployment.getPipeline().getRelease().getProject().getId().equals(project.getId())) {
            throw new IllegalArgumentException("Deployment does not belong to the selected project");
        }
    }
}
