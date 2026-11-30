package com.deloitte.its.userservice.dto;

import com.deloitte.its.userservice.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * JSON the client sends to log in (email + password + role).
 * Assumption to state in the interview: name and profile image are not needed
 * to identify a user, so login doesn't ask for them.
 */
public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Password is required")
        String password,

        @NotNull(message = "Role is required (PROJECT_OWNER or ASSIGNEE)")
        Role role
) { }
