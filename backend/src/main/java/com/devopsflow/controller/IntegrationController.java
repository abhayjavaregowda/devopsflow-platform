package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.RepositoryStatus;
import com.devopsflow.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/integrations") @RequiredArgsConstructor
public class IntegrationController {
    private final ProjectService projects;
    private final IntegrationService integration;
    @GetMapping("/projects/{projectId}/repository") public RepositoryStatus repository(@PathVariable Long projectId) { return integration.status(projects.find(projectId)); }
}
