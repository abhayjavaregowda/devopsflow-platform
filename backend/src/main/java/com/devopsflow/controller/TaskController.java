package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/tasks") @RequiredArgsConstructor
public class TaskController {
    private final TaskService tasks;
    @GetMapping public Page<TaskResponse> list(@RequestParam(required = false) Long projectId, @RequestParam(required = false) Long assigneeId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) { return tasks.list(projectId, assigneeId, pageable); }
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(tasks.create(request)); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER','DEVELOPER','QA')") public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) { return tasks.update(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DEVOPS_MANAGER')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { tasks.delete(id); }
}
