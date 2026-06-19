package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin") @PreAuthorize("hasRole('ADMIN')") @RequiredArgsConstructor
public class AdminController {
    private final AdminService admin;
    @GetMapping("/users") public Page<UserSummary> users(@PageableDefault(size = 20, sort = "name") Pageable pageable) { return admin.users(pageable); }
    @PatchMapping("/users/{id}/role") public UserSummary role(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) { return admin.updateRole(id, request); }
    @PatchMapping("/users/{id}/enabled") public UserSummary enabled(@PathVariable Long id) { return admin.toggleEnabled(id); }
}
