package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.RepositoryStatus;
import com.devopsflow.entity.Project;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class IntegrationService {
    public RepositoryStatus status(Project project) {
        String sha = Integer.toHexString(Math.abs((project.getKey() + project.getUpdatedAt()).hashCode()));
        return new RepositoryStatus(project.getRepositoryUrl(), "main", sha, project.isActive() ? "PASSING" : "PAUSED",
                Math.abs(project.getKey().hashCode()) % 7, Math.abs(project.getName().hashCode()) % 12, Instant.now());
    }
}
