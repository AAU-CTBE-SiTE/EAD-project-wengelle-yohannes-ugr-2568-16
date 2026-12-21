package com.site.auth_service.controller;

import com.site.auth_service.dto.UpdateRoleRequest;
import com.site.auth_service.dto.UpdateStatusRequest;
import com.site.auth_service.dto.UserResponse;
import com.site.auth_service.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ADMIN only (checked by the gateway AND by this service's SecurityConfig)
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return adminUserService.getAllUsers();
    }

    @PutMapping("/{id}/status")
    public UserResponse updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody UpdateStatusRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return adminUserService.setActive(id, request.active(), adminId(jwt));
    }

    @PutMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id,
                                   @Valid @RequestBody UpdateRoleRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return adminUserService.setRole(id, request.role(), adminId(jwt));
    }

    private Long adminId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}