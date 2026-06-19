package com.devopsflow.repository;

import com.devopsflow.entity.Incident;
import com.devopsflow.entity.IncidentSeverity;
import com.devopsflow.entity.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Page<Incident> findByStatusAndSeverity(IncidentStatus status, IncidentSeverity severity, Pageable pageable);
    Page<Incident> findByStatus(IncidentStatus status, Pageable pageable);
    Page<Incident> findBySeverity(IncidentSeverity severity, Pageable pageable);
    long countByStatusIn(Collection<IncidentStatus> statuses);
    List<Incident> findTop5ByOrderByCreatedAtDesc();
}
