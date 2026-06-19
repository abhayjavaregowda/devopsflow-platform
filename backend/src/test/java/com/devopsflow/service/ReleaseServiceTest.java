package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReleaseServiceTest {
    @Mock ReleaseRepository releases; @Mock PipelineRepository pipelines; @Mock ProjectService projects; @Mock CurrentUserService currentUser; @Mock ProjectAccessService access;
    ReleaseService service;
    @BeforeEach void setUp() { service = new ReleaseService(releases, pipelines, projects, currentUser, access, new EntityMapper()); }
    @Test void createAlsoCreatesPipeline() {
        Project project = Project.builder().name("Platform").key("PLAT").owner(User.builder().name("Owner").build()).build();
        User author = User.builder().name("Dev").email("dev@test.com").role(Role.DEVELOPER).build();
        when(projects.find(1L)).thenReturn(project); when(currentUser.get()).thenReturn(author); when(releases.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ReleaseResponse result = service.create(new ReleaseRequest(1L, "v1.0.0", "Launch", "Notes", ReleaseStatus.PLANNED, LocalDate.now()));
        assertEquals("v1.0.0", result.version()); verify(pipelines).save(argThat(p -> p.getCurrentStage() == PipelineStage.BUILD));
    }
    @Test void deleteRejectsReleaseWithLinkedPipelineHistory() {
        Project project = Project.builder().name("Platform").key("PLAT").build();
        Release release = Release.builder().project(project).version("v1.0.0").build();
        Pipeline pipeline = Pipeline.builder().release(release).build();
        when(releases.findById(4L)).thenReturn(Optional.of(release));
        when(pipelines.findByReleaseId(4L)).thenReturn(Optional.of(pipeline));

        var error = assertThrows(com.devopsflow.exception.ConflictException.class, () -> service.delete(4L));

        assertTrue(error.getMessage().contains("pipeline or deployment history"));
        verify(releases, never()).delete(any());
    }
}
