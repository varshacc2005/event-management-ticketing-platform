package com.varsha.eventmanagementticketingplatform.auth;

import com.varsha.eventmanagementticketingplatform.auth.dto.AuthResponse;
import com.varsha.eventmanagementticketingplatform.auth.dto.RegisterRequest;
import com.varsha.eventmanagementticketingplatform.auth.service.LoginService;
import com.varsha.eventmanagementticketingplatform.auth.service.RegistrationService;
import com.varsha.eventmanagementticketingplatform.security.service.CustomUserDetailsService;
import com.varsha.eventmanagementticketingplatform.security.service.JwtService;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthAndJwtUnitTests {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private AuthenticationManager authenticationManager;

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    @Test
    void registerAssignsAttendeeRoleAndHashesPassword() {
        RegistrationService service = new RegistrationService(
                userRepository, passwordEncoder, jwtService, userDetailsService);

        RegisterRequest request = new RegisterRequest(
                "Alice", "alice@example.com", "Password123!", "9876543210");

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername("alice@example.com").password("$2a$10$hashed").roles("ATTENDEE").build();
        when(userDetailsService.loadUserByUsername("alice@example.com")).thenReturn(details);
        when(jwtService.generateToken(details)).thenReturn("jwt-token");

        AuthResponse response = service.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(Role.ATTENDEE, captor.getValue().getRole());
        assertEquals("$2a$10$hashed", captor.getValue().getPassword());
        assertEquals("ATTENDEE", response.role());
        assertEquals("jwt-token", response.token());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegistrationService service = new RegistrationService(
                userRepository, passwordEncoder, jwtService, userDetailsService);

        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        RegisterRequest request = new RegisterRequest(
                "Dup", "dup@example.com", "Password123!", null);

        assertThrows(IllegalArgumentException.class, () -> service.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginAuthenticatesAndReturnsJwt() {
        LoginService service = new LoginService(
                authenticationManager, userRepository, userDetailsService, jwtService);

        User user = new User();
        user.setId(5L);
        user.setName("Bob");
        user.setEmail("bob@example.com");
        user.setRole(Role.ORGANISER);

        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername("bob@example.com").password("encoded").roles("ORGANISER").build();

        when(userDetailsService.loadUserByUsername("bob@example.com")).thenReturn(details);
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(details)).thenReturn("bob-jwt");

        AuthResponse response = service.login("bob@example.com", "secret123");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertEquals("bob-jwt", response.token());
        assertEquals("ORGANISER", response.role());
    }

    @Test
    void jwtServiceValidatesValidTokenAndRejectsExpiredOrInvalidToken() {
        JwtService realJwt = new JwtService(TEST_SECRET, 60_000L);
        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername("user@example.com").password("pw").roles("ATTENDEE").build();

        String token = realJwt.generateToken(details);
        assertEquals("user@example.com", realJwt.extractUsername(token));
        assertTrue(realJwt.isTokenValid(token, details));
        assertFalse(realJwt.isTokenValid(token + "tampered", details));

        JwtService expiredJwt = new JwtService(TEST_SECRET, -1_000L);
        String expiredToken = expiredJwt.generateToken(details);
        assertFalse(realJwt.isTokenValid(expiredToken, details));
    }
}
