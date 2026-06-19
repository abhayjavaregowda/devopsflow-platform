package com.devopsflow.repository;

import com.devopsflow.entity.Deployment;
import com.devopsflow.entity.ExecutionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeploymentRepository extends JpaRepository<Deployment, Long> {
    Page<Deployment> findByPipelineId(Long pipelineId, Pageable pageable);
    Page<Deployment> findByStatus(ExecutionStatus status, Pageable pageable);
    List<Deployment> findTop5ByOrderByStartedAtDesc();
    long countByStatus(ExecutionStatus status);
}
