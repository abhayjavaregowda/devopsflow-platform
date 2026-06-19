package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.UserSummary;
import com.devopsflow.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/users") @RequiredArgsConstructor
public class UserController {
    private final AdminService users;
    @GetMapping public Page<UserSummary> list(@PageableDefault(size = 50, sort = "name") Pageable pageable) {
        return users.users(pageable);
    }
}
