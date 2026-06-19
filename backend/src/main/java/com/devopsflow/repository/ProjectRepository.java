package com.devopsflow.repository;

import com.devopsflow.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByKeyIgnoreCase(String key);
    @Query("select distinct p from Project p left join p.members m where " +
           "(:search = '' or lower(p.name) like lower(concat('%', :search, '%')) or lower(p.key) like lower(concat('%', :search, '%'))) " +
           "and (:active is null or p.active = :active) and (:userId is null or p.owner.id = :userId or m.id = :userId)")
    Page<Project> search(@Param("search") String search, @Param("active") Boolean active,
                         @Param("userId") Long userId, Pageable pageable);
}
