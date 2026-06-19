package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "deployments", indexes = @Index(name = "idx_deployment_started", columnList = "startedAt"))
public class Deployment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private Pipeline pipeline;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PipelineStage stage;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ExecutionStatus status;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User triggeredBy;
    @Column(nullable = false) private Instant startedAt;
    private Instant finishedAt;
    private Integer durationSeconds;
    @Column(length = 4000) private String logs;
    private String commitSha;
}
