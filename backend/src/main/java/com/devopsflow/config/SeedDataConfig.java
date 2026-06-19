package com.devopsflow.config;

import com.devopsflow.entity.*;
import com.devopsflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.*;
import java.util.LinkedHashSet;

@Configuration @RequiredArgsConstructor
public class SeedDataConfig {
    private final UserRepository users;
    private final ProjectRepository projects;
    private final ReleaseRepository releases;
    private final PipelineRepository pipelines;
    private final DeploymentRepository deployments;
    private final IncidentRepository incidents;
    private final TeamTaskRepository tasks;
    private final PasswordEncoder encoder;

    @Bean CommandLineRunner seedData() {
        return args -> {
            if (users.count() > 0) return;
            User admin = users.save(user("System Admin", "admin@devopsflow.io", Role.ADMIN));
            User dev = users.save(user("Maya Chen", "developer@devopsflow.io", Role.DEVELOPER));
            User qa = users.save(user("Noah Williams", "qa@devopsflow.io", Role.QA));
            User manager = users.save(user("Priya Sharma", "manager@devopsflow.io", Role.DEVOPS_MANAGER));

            Project platform = Project.builder().name("Commerce Platform").key("COMMERCE").description("Customer-facing commerce services and web applications.")
                    .repositoryUrl("https://github.com/example/commerce-platform").active(true).owner(manager)
                    .members(new LinkedHashSet<>(java.util.List.of(manager, dev, qa, admin))).build();
            platform = projects.save(platform);
            Project identity = projects.save(Project.builder().name("Identity Services").key("IDENTITY").description("Authentication, authorization, and profile services.")
                    .repositoryUrl("https://github.com/example/identity-services").active(true).owner(admin)
                    .members(new LinkedHashSet<>(java.util.List.of(admin, dev, qa))).build());

            Release release = releases.save(Release.builder().project(platform).version("v2.8.0").name("Summer Checkout")
                    .releaseNotes("Faster checkout, fraud signals, and deployment guardrails.").status(ReleaseStatus.IN_PROGRESS)
                    .targetDate(LocalDate.now().plusDays(12)).createdBy(dev).build());
            Release released = releases.save(Release.builder().project(identity).version("v1.14.2").name("Token Hardening")
                    .releaseNotes("Rotation improvements and stricter audience validation.").status(ReleaseStatus.RELEASED)
                    .targetDate(LocalDate.now().minusDays(4)).createdBy(admin).build());
            Pipeline main = pipelines.save(Pipeline.builder().release(release).name("COMMERCE v2.8.0 pipeline").currentStage(PipelineStage.STAGING).status(ExecutionStatus.SUCCEEDED).build());
            Pipeline auth = pipelines.save(Pipeline.builder().release(released).name("IDENTITY v1.14.2 pipeline").currentStage(PipelineStage.PRODUCTION).status(ExecutionStatus.SUCCEEDED).build());

            Deployment success = deployments.save(Deployment.builder().pipeline(auth).stage(PipelineStage.PRODUCTION).status(ExecutionStatus.SUCCEEDED).triggeredBy(manager)
                    .startedAt(Instant.now().minusSeconds(7200)).finishedAt(Instant.now().minusSeconds(7148)).durationSeconds(52).commitSha("9af31c2").logs("Production deployment completed successfully.").build());
            Deployment failed = deployments.save(Deployment.builder().pipeline(main).stage(PipelineStage.STAGING).status(ExecutionStatus.FAILED).triggeredBy(dev)
                    .startedAt(Instant.now().minusSeconds(3600)).finishedAt(Instant.now().minusSeconds(3579)).durationSeconds(21).commitSha("e21bc70").logs("Health check threshold exceeded.").build());
            incidents.save(Incident.builder().title("Checkout staging health checks failed").description("Elevated error rate after staging rollout.")
                    .severity(IncidentSeverity.HIGH).status(IncidentStatus.INVESTIGATING).project(platform).deployment(failed).assignedTo(manager).build());

            tasks.save(TeamTask.builder().title("Validate checkout regression suite").description("Run payment and cart scenarios before production promotion.")
                    .status(TaskStatus.IN_PROGRESS).priority(TaskPriority.HIGH).project(platform).assignee(qa).createdBy(manager).dueDate(LocalDate.now().plusDays(2)).build());
            tasks.save(TeamTask.builder().title("Review deployment runbook").description("Confirm rollback steps for v2.8.0.")
                    .status(TaskStatus.TODO).priority(TaskPriority.MEDIUM).project(platform).assignee(dev).createdBy(manager).dueDate(LocalDate.now().plusDays(4)).build());
        };
    }
    private User user(String name, String email, Role role) {
        return User.builder().name(name).email(email).password(encoder.encode("Password123!")).role(role).enabled(true).build();
    }
}
