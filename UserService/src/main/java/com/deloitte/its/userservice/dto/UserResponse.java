// filename: dto/UserResponse.java
package com.deloitte.its.userservice.dto;

import com.deloitte.its.userservice.model.Role;
import com.deloitte.its.userservice.model.User;

/**
 * JSON we send back to the client.
 * There is deliberately NO password field, so the hash can never leak.
 */
public record UserResponse(Integer userId, String name, String email, String profile, Role role) {

    /** Converts a database User entity into a safe response object. */
    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getEmail(),
                                user.getProfile(), user.getRole());
    }
}
