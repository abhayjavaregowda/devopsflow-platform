package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.ExecutionStatus;
import com.devopsflow.service.PipelineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class PipelineController {
    private final PipelineService pipelines;
    @GetMapping("/pipelines") public Page<PipelineResponse> list(@RequestParam(required = false) Long projectId,
            @PageableDefault(size = 12, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) { return pipelines.list(projectId, pageable); }
    @PostMapping("/pipelines/{id}/trigger") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER','QA')")
    public DeploymentResponse trigger(@PathVariable Long id, @Valid @RequestBody TriggerDeploymentRequest request) { return pipelines.trigger(id, request); }
    @GetMapping("/deployments") public Page<DeploymentResponse> history(@RequestParam(required = false) Long pipelineId,
            @RequestParam(required = false) ExecutionStatus status,
            @PageableDefault(size = 15, sort = "startedAt", direction = Sort.Direction.DESC) Pageable pageable) { return pipelines.history(pipelineId, status, pageable); }
}
