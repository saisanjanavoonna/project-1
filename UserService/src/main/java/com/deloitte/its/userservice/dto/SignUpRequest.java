package com.deloitte.its.userservice.dto;

import com.deloitte.its.userservice.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * JSON the client sends to sign up. A "record" is a short immutable class made only of fields.
 * The annotations are validation rules. If one fails, Spring replies 400 and
 * GlobalExceptionHandler formats the message.
 */
public record SignUpRequest(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,

        String profile,                                    // optional, so no rule

        @NotNull(message = "Role is required (PROJECT_OWNER or ASSIGNEE)")
        Role role
) { }
