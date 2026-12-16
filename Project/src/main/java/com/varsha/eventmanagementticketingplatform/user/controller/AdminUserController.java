package com.varsha.eventmanagementticketingplatform.user.controller;

import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Page<UserSummaryResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return userService.listUsers(
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(UserSummaryResponse::from);
    }

    @PatchMapping("/{userId}/role")
    public UserSummaryResponse updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateRoleRequest request) {
        return UserSummaryResponse.from(userService.updateRole(userId, request.role()));
    }

    public record UpdateRoleRequest(@NotNull Role role) {}

    public record UserSummaryResponse(
            Long id,
            String name,
            String email,
            String phone,
            String role,
            boolean active,
            LocalDateTime createdAt
    ) {
        public static UserSummaryResponse from(User user) {
            return new UserSummaryResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getRole().name(),
                    user.isActive(),
                    user.getCreatedAt()
            );
        }
    }
}
