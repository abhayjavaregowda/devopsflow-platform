package com.devopsflow.mapper;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class EntityMapper {
    public UserSummary user(User value) {
        return value == null ? null : new UserSummary(value.getId(), value.getName(), value.getEmail(), value.getRole(), value.isEnabled(), value.getAvatarUrl());
    }
    public ProjectResponse project(Project value) {
        return new ProjectResponse(value.getId(), value.getName(), value.getKey(), value.getDescription(), value.getRepositoryUrl(),
                value.isActive(), user(value.getOwner()), value.getMembers().stream().map(this::user).collect(Collectors.toSet()),
                value.getCreatedAt(), value.getUpdatedAt());
    }
    public ReleaseResponse release(Release value) {
        return new ReleaseResponse(value.getId(), value.getProject().getId(), value.getProject().getName(), value.getVersion(),
                value.getName(), value.getReleaseNotes(), value.getStatus(), value.getTargetDate(), user(value.getCreatedBy()), value.getCreatedAt());
    }
    public PipelineResponse pipeline(Pipeline value) {
        return new PipelineResponse(value.getId(), value.getRelease().getId(), value.getRelease().getVersion(),
                value.getRelease().getProject().getName(), value.getName(), value.getCurrentStage(), value.getStatus(), value.getUpdatedAt());
    }
    public DeploymentResponse deployment(Deployment value) {
        return new DeploymentResponse(value.getId(), value.getPipeline().getId(), value.getPipeline().getRelease().getProject().getName(),
                value.getPipeline().getRelease().getVersion(), value.getStage(), value.getStatus(), user(value.getTriggeredBy()),
                value.getStartedAt(), value.getFinishedAt(), value.getDurationSeconds(), value.getLogs(), value.getCommitSha());
    }
    public IncidentResponse incident(Incident value) {
        return new IncidentResponse(value.getId(), value.getTitle(), value.getDescription(), value.getSeverity(), value.getStatus(),
                value.getProject().getId(), value.getProject().getName(), value.getDeployment() == null ? null : value.getDeployment().getId(),
                user(value.getAssignedTo()), value.getResolution(), value.getCreatedAt(), value.getUpdatedAt());
    }
    public TaskResponse task(TeamTask value) {
        return new TaskResponse(value.getId(), value.getTitle(), value.getDescription(), value.getStatus(), value.getPriority(),
                value.getProject().getId(), value.getProject().getName(), user(value.getAssignee()), user(value.getCreatedBy()), value.getDueDate(), value.getCreatedAt());
    }
}
