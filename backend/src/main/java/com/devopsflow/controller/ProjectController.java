package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/projects") @RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projects;
    @GetMapping public Page<ProjectResponse> list(@RequestParam(required = false) String search, @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Long userId, @PageableDefault(size = 12, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) { return projects.list(search, active, userId, pageable); }
    @GetMapping("/{id}") public ProjectResponse get(@PathVariable Long id) { return projects.get(id); }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(projects.create(request)); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) { return projects.update(id, request); }
    @PutMapping("/{id}/members") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") public ProjectResponse members(@PathVariable Long id, @Valid @RequestBody AssignMembersRequest request) { return projects.assignMembers(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { projects.delete(id); }
}
