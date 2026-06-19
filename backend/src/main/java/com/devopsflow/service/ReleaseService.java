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

@Service @RequiredArgsConstructor
public class ReleaseService {
    private final ReleaseRepository releases;
    private final PipelineRepository pipelines;
    private final ProjectService projectService;
    private final CurrentUserService currentUser;
    private final ProjectAccessService access;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public Page<ReleaseResponse> list(Long projectId, ReleaseStatus status, String search, Pageable pageable) {
        return releases.search(projectId, status, search == null || search.isBlank() ? "" : search.trim(), pageable).map(mapper::release);
    }
    @Transactional(readOnly = true) public ReleaseResponse get(Long id) { return mapper.release(find(id)); }
    @Transactional
    public ReleaseResponse create(ReleaseRequest request) {
        if (releases.existsByProjectIdAndVersionIgnoreCase(request.projectId(), request.version())) throw new ConflictException("Release version already exists in this project");
        Project project = projectService.find(request.projectId());
        access.requireProjectManager(project);
        Release release = releases.save(Release.builder().project(project).version(request.version())
                .name(request.name()).releaseNotes(request.releaseNotes()).status(request.status()).targetDate(request.targetDate()).createdBy(currentUser.get()).build());
        pipelines.save(Pipeline.builder().release(release).name(release.getProject().getKey() + " " + release.getVersion() + " pipeline")
                .currentStage(PipelineStage.BUILD).status(ExecutionStatus.QUEUED).build());
        return mapper.release(release);
    }
    @Transactional
    public ReleaseResponse update(Long id, ReleaseRequest request) {
        Release release = find(id);
        access.requireProjectManager(release.getProject());
        if ((!release.getProject().getId().equals(request.projectId()) || !release.getVersion().equalsIgnoreCase(request.version()))
                && releases.existsByProjectIdAndVersionIgnoreCase(request.projectId(), request.version())) throw new ConflictException("Release version already exists in this project");
        Project project = projectService.find(request.projectId());
        access.requireProjectManager(project);
        release.setProject(project); release.setVersion(request.version()); release.setName(request.name());
        release.setReleaseNotes(request.releaseNotes()); release.setStatus(request.status()); release.setTargetDate(request.targetDate());
        Release updated = releases.save(release);
        pipelines.findByReleaseId(id).ifPresent(pipeline -> {
            pipeline.setName(project.getKey() + " " + updated.getVersion() + " pipeline");
            pipelines.save(pipeline);
        });
        return mapper.release(updated);
    }
    @Transactional public void delete(Long id) {
        Release release = find(id);
        access.requireProjectManager(release.getProject());
        if (pipelines.findByReleaseId(id).isPresent()) {
            throw new ConflictException("Release cannot be deleted because pipeline or deployment history exists");
        }
        releases.delete(release);
    }
    public Release find(Long id) { return releases.findById(id).orElseThrow(() -> new ResourceNotFoundException("Release", id)); }
}
