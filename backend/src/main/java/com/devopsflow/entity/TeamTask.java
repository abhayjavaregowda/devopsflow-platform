package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "team_tasks")
public class TeamTask extends BaseEntity {
    @Column(nullable = false, length = 180) private String title;
    @Column(length = 2000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskStatus status;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskPriority priority;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private Project project;
    @ManyToOne(fetch = FetchType.LAZY) private User assignee;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User createdBy;
    private LocalDate dueDate;
}
