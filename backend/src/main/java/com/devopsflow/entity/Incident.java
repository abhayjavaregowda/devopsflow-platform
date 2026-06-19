package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "incidents")
public class Incident extends BaseEntity {
    @Column(nullable = false, length = 180) private String title;
    @Column(nullable = false, length = 4000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private IncidentSeverity severity;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private IncidentStatus status;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private Project project;
    @OneToOne(fetch = FetchType.LAZY) private Deployment deployment;
    @ManyToOne(fetch = FetchType.LAZY) private User assignedTo;
    @Column(length = 4000) private String resolution;
}
