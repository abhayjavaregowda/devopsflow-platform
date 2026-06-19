package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.ReleaseStatus;
import com.devopsflow.service.ReleaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/releases") @RequiredArgsConstructor
public class ReleaseController {
    private final ReleaseService releases;
    @GetMapping public Page<ReleaseResponse> list(@RequestParam(required = false) Long projectId, @RequestParam(required = false) ReleaseStatus status,
            @RequestParam(required = false) String search, @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) { return releases.list(projectId, status, search, pageable); }
    @GetMapping("/{id}") public ReleaseResponse get(@PathVariable Long id) { return releases.get(id); }
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") public ResponseEntity<ReleaseResponse> create(@Valid @RequestBody ReleaseRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(releases.create(request)); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") public ReleaseResponse update(@PathVariable Long id, @Valid @RequestBody ReleaseRequest request) { return releases.update(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { releases.delete(id); }
}
