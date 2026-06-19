package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "pipelines")
public class Pipeline extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(unique = true) private Release release;
    @Column(nullable = false, length = 120) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PipelineStage currentStage;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ExecutionStatus status;
}
