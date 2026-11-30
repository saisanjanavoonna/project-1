package com.deloitte.its.userservice.service;

import com.deloitte.its.userservice.dto.LoginRequest;
import com.deloitte.its.userservice.dto.SignUpRequest;
import com.deloitte.its.userservice.dto.UserResponse;
import com.deloitte.its.userservice.exception.ApiException;
import com.deloitte.its.userservice.model.User;
import com.deloitte.its.userservice.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The Service layer holds the BUSINESS RULES. Controllers stay thin. */
@Service
public class UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Dependency Injection: Spring creates the repository and the encoder and passes
     * them in. We never write "new UserRepository()". It also makes unit tests easy,
     * because we can pass in fake objects.
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** SIGN UP: email must be free, hash the password, save, return a safe response. */
    @Transactional
    public UserResponse signUp(SignUpRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");   // 409
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));   // store a HASH, never plain text
        user.setProfile(request.profile());
        user.setRole(request.role());

        return UserResponse.from(userRepository.save(user));
    }

    /**
     * LOGIN: find by email, compare the password hash, check the role.
     * Every failure gives the SAME 401 message, so an attacker can't tell whether the
     * email exists, the password was wrong, or the role was wrong.
     */
    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        return userRepository.findByEmail(request.email())
                .filter(user -> passwordEncoder.matches(request.password(), user.getPassword()))
                .filter(user -> user.getRole() == request.role())
                .map(UserResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    }

    /** GET ALL. */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    /** GET ONE: findById returns an Optional (a box that may be empty). Empty -> 404. */
    @Transactional(readOnly = true)
    public UserResponse getById(Integer userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found: " + userId));
    }
}
