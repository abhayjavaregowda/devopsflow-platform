package com.devopsflow.controller;

import com.devopsflow.config.SecurityConfig;
import com.devopsflow.security.JwtAuthenticationFilter;
import com.devopsflow.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {ProjectController.class, ReleaseController.class, PipelineController.class,
                IncidentController.class, TaskController.class},
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthenticationFilter.class}))
@Import(ControllerSecurityTest.TestSecurityConfig.class)
class ControllerSecurityTest {
    @Autowired MockMvc mvc;
    @MockBean ProjectService projects;
    @MockBean ReleaseService releases;
    @MockBean PipelineService pipelines;
    @MockBean IncidentService incidents;
    @MockBean TaskService tasks;

    @Test void anonymousRequestsAreRejected() throws Exception {
        mvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
    }

    @Test @WithMockUser(roles = "DEVELOPER")
    void developerCannotCreateProjectsOrReleases() throws Exception {
        mvc.perform(post("/api/projects").contentType("application/json")
                        .content("""
                                {"name":"Platform","key":"PLAT","active":true}
                                """))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/releases").contentType("application/json")
                        .content("""
                                {"projectId":1,"version":"v1.0.0","name":"Launch","status":"PLANNED"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles = "DEVELOPER")
    void developerCannotDeleteTasks() throws Exception {
        mvc.perform(delete("/api/tasks/8")).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles = "QA")
    void qaCanReachIncidentUpdateEndpoint() throws Exception {
        mvc.perform(patch("/api/incidents/3").contentType("application/json")
                        .content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isOk());
        verify(incidents).update(eq(3L), any());
    }

    @Test @WithMockUser(roles = "DEVOPS_MANAGER")
    void managerCanReachReleaseCreateEndpoint() throws Exception {
        mvc.perform(post("/api/releases").contentType("application/json")
                        .content("""
                                {"projectId":1,"version":"v1.0.0","name":"Launch","status":"PLANNED"}
                                """))
                .andExpect(status().isCreated());
        verify(releases).create(any());
    }

    @TestConfiguration
    @EnableMethodSecurity
    static class TestSecurityConfig {
        @Bean
        SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            return http.csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                    .httpBasic(Customizer.withDefaults())
                    .build();
        }
    }
}
