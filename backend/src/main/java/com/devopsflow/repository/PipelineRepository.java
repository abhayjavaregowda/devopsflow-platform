package com.devopsflow.repository;

import com.devopsflow.entity.Pipeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PipelineRepository extends JpaRepository<Pipeline, Long> {
    Optional<Pipeline> findByReleaseId(Long releaseId);
    Page<Pipeline> findByReleaseProjectId(Long projectId, Pageable pageable);
}
