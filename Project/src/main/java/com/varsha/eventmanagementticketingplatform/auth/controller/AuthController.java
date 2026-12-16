package com.varsha.eventmanagementticketingplatform.auth.controller;

import com.varsha.eventmanagementticketingplatform.auth.dto.AuthResponse;
import com.varsha.eventmanagementticketingplatform.auth.dto.LoginRequest;
import com.varsha.eventmanagementticketingplatform.auth.dto.RegisterRequest;
import com.varsha.eventmanagementticketingplatform.auth.service.LoginService;
import com.varsha.eventmanagementticketingplatform.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService) {
        this.registrationService = registrationService;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request) {
        return registrationService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {
        return loginService.login(
                request.email(),
                request.password()
        );
    }
}
