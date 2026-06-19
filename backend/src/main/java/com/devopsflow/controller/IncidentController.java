package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/incidents") @RequiredArgsConstructor
public class IncidentController {
    private final IncidentService incidents;
    @GetMapping public Page<IncidentResponse> list(@RequestParam(required = false) IncidentStatus status, @RequestParam(required = false) IncidentSeverity severity,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) { return incidents.list(status, severity, pageable); }
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER','QA')") public ResponseEntity<IncidentResponse> create(@Valid @RequestBody IncidentRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(incidents.create(request)); }
    @PatchMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER','QA')") public IncidentResponse update(@PathVariable Long id, @Valid @RequestBody IncidentUpdateRequest request) { return incidents.update(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { incidents.delete(id); }
}
