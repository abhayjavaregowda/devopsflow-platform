package com.devopsflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "app_users", indexes = @Index(name = "idx_user_email", columnList = "email", unique = true))
public class User extends BaseEntity {
    @Column(nullable = false, length = 80) private String name;
    @Column(nullable = false, unique = true, length = 160) private String email;
    @Column(nullable = false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private Role role;
    @Column(nullable = false) @Builder.Default private boolean enabled = true;
    private String avatarUrl;
}
