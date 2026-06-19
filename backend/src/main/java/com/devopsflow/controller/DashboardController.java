package com.devopsflow.controller;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/dashboard") @RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboard;
    @GetMapping public DashboardResponse get() { return dashboard.get(); }
}
