package com.devopsflow.repository;

import com.devopsflow.entity.TaskStatus;
import com.devopsflow.entity.TeamTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface TeamTaskRepository extends JpaRepository<TeamTask, Long> {
    Page<TeamTask> findByProjectId(Long projectId, Pageable pageable);
    Page<TeamTask> findByAssigneeId(Long assigneeId, Pageable pageable);
    long countByStatusIn(Collection<TaskStatus> statuses);
}
