package com.site.auth_service.dto;

import com.site.auth_service.model.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "role is required (USER or ADMIN)")
        Role role
) {
}