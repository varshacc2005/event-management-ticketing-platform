package com.varsha.eventmanagementticketingplatform.auth.service;

import com.varsha.eventmanagementticketingplatform.auth.dto.AuthResponse;
import com.varsha.eventmanagementticketingplatform.auth.dto.RegisterRequest;
import com.varsha.eventmanagementticketingplatform.security.service.CustomUserDetailsService;
import com.varsha.eventmanagementticketingplatform.security.service.JwtService;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(Role.ATTENDEE);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        var userDetails =
                userDetailsService.loadUserByUsername(savedUser.getEmail());

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }
}
