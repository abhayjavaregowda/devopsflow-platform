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

import java.time.Instant;

@Service @RequiredArgsConstructor
public class PipelineService {
    private final PipelineRepository pipelines;
    private final DeploymentRepository deployments;
    private final IncidentRepository incidents;
    private final CurrentUserService currentUser;
    private final ProjectAccessService access;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public Page<PipelineResponse> list(Long projectId, Pageable pageable) {
        return (projectId == null ? pipelines.findAll(pageable) : pipelines.findByReleaseProjectId(projectId, pageable)).map(mapper::pipeline);
    }
    @Transactional(readOnly = true)
    public Page<DeploymentResponse> history(Long pipelineId, ExecutionStatus status, Pageable pageable) {
        Page<Deployment> page = pipelineId != null ? deployments.findByPipelineId(pipelineId, pageable)
                : status != null ? deployments.findByStatus(status, pageable) : deployments.findAll(pageable);
        return page.map(mapper::deployment);
    }
    @Transactional
    public DeploymentResponse trigger(Long pipelineId, TriggerDeploymentRequest request) {
        Pipeline pipeline = pipelines.findById(pipelineId).orElseThrow(() -> new ResourceNotFoundException("Pipeline", pipelineId));
        access.requirePipelineTrigger(pipeline.getRelease().getProject(), request.stage());
        boolean failed = Boolean.TRUE.equals(request.simulateFailure());
        Instant start = Instant.now();
        Deployment deployment = deployments.save(Deployment.builder().pipeline(pipeline).stage(request.stage())
                .status(failed ? ExecutionStatus.FAILED : ExecutionStatus.SUCCEEDED).triggeredBy(currentUser.get())
                .startedAt(start).finishedAt(start.plusSeconds(failed ? 18 : 42)).durationSeconds(failed ? 18 : 42)
                .commitSha(request.commitSha() == null || request.commitSha().isBlank() ? "local-demo" : request.commitSha())
                .logs(failed ? "Deployment failed during " + request.stage() + ". Review the linked incident." : request.stage() + " completed successfully.").build());
        pipeline.setCurrentStage(request.stage()); pipeline.setStatus(deployment.getStatus()); pipelines.save(pipeline);
        if (failed) {
            incidents.save(Incident.builder().title("Failed " + request.stage() + " deployment for " + pipeline.getRelease().getVersion())
                    .description("Automatically created from deployment #" + deployment.getId()).severity(IncidentSeverity.HIGH)
                    .status(IncidentStatus.OPEN).project(pipeline.getRelease().getProject()).deployment(deployment).assignedTo(pipeline.getRelease().getProject().getOwner()).build());
        }
        return mapper.deployment(deployment);
    }
}
