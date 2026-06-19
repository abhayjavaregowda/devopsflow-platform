package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service @RequiredArgsConstructor
public class DashboardService {
    private final ProjectRepository projects;
    private final ReleaseRepository releases;
    private final DeploymentRepository deployments;
    private final IncidentRepository incidents;
    private final TeamTaskRepository tasks;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public DashboardResponse get() {
        long total = deployments.count();
        long succeeded = deployments.countByStatus(ExecutionStatus.SUCCEEDED);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ExecutionStatus status : ExecutionStatus.values()) byStatus.put(status.name(), deployments.countByStatus(status));
        return new DashboardResponse(projects.count(), releases.countByStatusNotIn(List.of(ReleaseStatus.RELEASED, ReleaseStatus.CANCELLED)), total,
                incidents.countByStatusIn(List.of(IncidentStatus.OPEN, IncidentStatus.INVESTIGATING)),
                tasks.countByStatusIn(List.of(TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.IN_REVIEW)),
                total == 0 ? 0 : Math.round((succeeded * 10000.0 / total)) / 100.0, byStatus,
                deployments.findTop5ByOrderByStartedAtDesc().stream().map(mapper::deployment).toList(),
                incidents.findTop5ByOrderByCreatedAtDesc().stream().map(mapper::incident).toList());
    }
}
