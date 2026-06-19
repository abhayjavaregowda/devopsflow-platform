package com.devopsflow.dto;

import com.devopsflow.entity.*;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ApiDtos {
    private ApiDtos() {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank @Size(max = 80) String name, @Email @NotBlank String email,
                                  @NotBlank @Size(min = 8, max = 72) String password) {}
    public record AuthResponse(String accessToken, String tokenType, UserSummary user) {}
    public record UserSummary(Long id, String name, String email, Role role, boolean enabled, String avatarUrl) {}

    public record ProjectRequest(@NotBlank @Size(max = 120) String name,
                                 @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9]{1,9}") String key,
                                 @Size(max = 1000) String description, String repositoryUrl, Boolean active) {}
    public record AssignMembersRequest(@NotEmpty Set<Long> userIds) {}
    public record ProjectResponse(Long id, String name, String key, String description, String repositoryUrl,
                                  boolean active, UserSummary owner, Set<UserSummary> members,
                                  Instant createdAt, Instant updatedAt) {}

    public record ReleaseRequest(@NotNull Long projectId, @NotBlank @Size(max = 50) String version,
                                 @NotBlank @Size(max = 160) String name, @Size(max = 4000) String releaseNotes,
                                 @NotNull ReleaseStatus status, LocalDate targetDate) {}
    public record ReleaseResponse(Long id, Long projectId, String projectName, String version, String name,
                                  String releaseNotes, ReleaseStatus status, LocalDate targetDate,
                                  UserSummary createdBy, Instant createdAt) {}

    public record PipelineResponse(Long id, Long releaseId, String releaseVersion, String projectName,
                                   String name, PipelineStage currentStage, ExecutionStatus status, Instant updatedAt) {}
    public record TriggerDeploymentRequest(@NotNull PipelineStage stage, @Size(max = 40) String commitSha,
                                           Boolean simulateFailure) {}
    public record DeploymentResponse(Long id, Long pipelineId, String projectName, String releaseVersion,
                                     PipelineStage stage, ExecutionStatus status, UserSummary triggeredBy,
                                     Instant startedAt, Instant finishedAt, Integer durationSeconds,
                                     String logs, String commitSha) {}

    public record IncidentRequest(@NotBlank @Size(max = 180) String title,
                                  @NotBlank @Size(max = 4000) String description,
                                  @NotNull IncidentSeverity severity, @NotNull Long projectId,
                                  Long deploymentId, Long assignedToId) {}
    public record IncidentUpdateRequest(IncidentStatus status, IncidentSeverity severity, Long assignedToId,
                                        @Size(max = 4000) String resolution) {}
    public record IncidentResponse(Long id, String title, String description, IncidentSeverity severity,
                                   IncidentStatus status, Long projectId, String projectName, Long deploymentId,
                                   UserSummary assignedTo, String resolution, Instant createdAt, Instant updatedAt) {}

    public record TaskRequest(@NotBlank @Size(max = 180) String title, @Size(max = 2000) String description,
                              @NotNull TaskStatus status, @NotNull TaskPriority priority, @NotNull Long projectId,
                              Long assigneeId, LocalDate dueDate) {}
    public record TaskResponse(Long id, String title, String description, TaskStatus status, TaskPriority priority,
                               Long projectId, String projectName, UserSummary assignee, UserSummary createdBy,
                               LocalDate dueDate, Instant createdAt) {}

    public record DashboardResponse(long projects, long activeReleases, long deployments, long openIncidents,
                                    long pendingTasks, double deploymentSuccessRate,
                                    Map<String, Long> deploymentsByStatus, List<DeploymentResponse> recentDeployments,
                                    List<IncidentResponse> recentIncidents) {}
    public record RepositoryStatus(String repository, String branch, String commitSha, String buildStatus,
                                   int openPullRequests, int openIssues, Instant checkedAt) {}
    public record RoleUpdateRequest(@NotNull Role role) {}
}
