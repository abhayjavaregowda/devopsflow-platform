package com.devopsflow.repository;

import com.devopsflow.entity.Release;
import com.devopsflow.entity.ReleaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReleaseRepository extends JpaRepository<Release, Long> {
    boolean existsByProjectIdAndVersionIgnoreCase(Long projectId, String version);
    long countByStatusNotIn(java.util.Collection<ReleaseStatus> statuses);
    @Query("select r from Release r where (:projectId is null or r.project.id = :projectId) " +
           "and (:status is null or r.status = :status) and (:search = '' or lower(r.name) like lower(concat('%', :search, '%')) " +
           "or lower(r.version) like lower(concat('%', :search, '%')))")
    Page<Release> search(@Param("projectId") Long projectId, @Param("status") ReleaseStatus status,
                         @Param("search") String search, Pageable pageable);
}
