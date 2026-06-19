package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "releases", uniqueConstraints = @UniqueConstraint(name = "uk_release_project_version", columnNames = {"project_id", "version"}))
public class Release extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private Project project;
    @Column(nullable = false, length = 50) private String version;
    @Column(nullable = false, length = 160) private String name;
    @Column(length = 4000) private String releaseNotes;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ReleaseStatus status;
    private LocalDate targetDate;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User createdBy;
}
