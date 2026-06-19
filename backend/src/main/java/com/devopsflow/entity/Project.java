package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "projects")
public class Project extends BaseEntity {
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, unique = true, length = 30) private String key;
    @Column(length = 1000) private String description;
    private String repositoryUrl;
    @Column(nullable = false) @Builder.Default private boolean active = true;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User owner;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "project_members", joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    @Builder.Default private Set<User> members = new LinkedHashSet<>();
}
