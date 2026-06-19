package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {
    @Mock IncidentRepository incidents; @Mock DeploymentRepository deployments; @Mock UserRepository users; @Mock ProjectService projects; @Mock ProjectAccessService access;
    IncidentService service;
    @BeforeEach void setUp() { service = new IncidentService(incidents, deployments, users, projects, access, new EntityMapper()); }
    @Test void updateResolvesIncident() {
        Project project = Project.builder().name("Platform").key("PLAT").build();
        Incident incident = Incident.builder().title("Failure").description("Deploy failed").severity(IncidentSeverity.HIGH).status(IncidentStatus.OPEN).project(project).build();
        when(incidents.findById(3L)).thenReturn(Optional.of(incident)); when(incidents.save(any())).thenAnswer(inv -> inv.getArgument(0));
        IncidentResponse result = service.update(3L, new IncidentUpdateRequest(IncidentStatus.RESOLVED, null, null, "Rolled back"));
        assertEquals(IncidentStatus.RESOLVED, result.status()); assertEquals("Rolled back", result.resolution());
    }
}
