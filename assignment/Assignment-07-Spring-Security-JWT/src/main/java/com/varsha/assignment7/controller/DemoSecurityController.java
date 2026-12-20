package com.varsha.assignment7.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoSecurityController {

    @PostMapping("/auth/login")
    public Map<String, String> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String token = username.startsWith("admin") ? "test-admin-token" : "test-student-token";
        return Map.of("token", token);
    }

    @GetMapping("/student/profile")
    public Map<String, String> studentProfile() {
        return Map.of("message", "Student profile accessed");
    }

    @GetMapping("/admin/dashboard")
    public Map<String, String> adminDashboard() {
        return Map.of("message", "Admin dashboard accessed");
    }
}
