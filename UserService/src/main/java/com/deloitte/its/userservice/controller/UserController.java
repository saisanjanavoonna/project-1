// filename: UserController.java
package com.deloitte.its.userservice.controller;

import com.deloitte.its.userservice.client.IssueClient.IssueInfo;
import com.deloitte.its.userservice.dto.LoginRequest;
import com.deloitte.its.userservice.dto.SignUpRequest;
import com.deloitte.its.userservice.dto.UserResponse;
import com.deloitte.its.userservice.service.UserIssueService;
import com.deloitte.its.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Service", description = "User sign-up, login and lookup")
public class UserController {

    private final UserService userService;
    private final UserIssueService userIssueService;

    public UserController(UserService userService, UserIssueService userIssueService) {
        this.userService = userService;
        this.userIssueService = userIssueService;
    }

    @GetMapping
    @Operation(summary = "Retrieve all users")
    @ApiResponse(responseCode = "200", description = "Users returned")
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
    @Operation(summary = "Sign up a new user")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User created"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "409", description = "Email already registered")})
    public ResponseEntity<UserResponse> signUp(@Valid @RequestBody SignUpRequest request) {
        UserResponse created = userService.signUp(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{userId}").buildAndExpand(created.userId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/login")
    @Operation(summary = "Log in (returns the user's id and role)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login successful"),
        @ApiResponse(responseCode = "401", description = "Invalid email or password")})
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Retrieve a user by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User found"),
        @ApiResponse(responseCode = "404", description = "User not found")})
    public ResponseEntity<UserResponse> getById(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getById(userId));
    }

    @GetMapping("/{userId}/issues")
    @Operation(summary = "List the issues assigned to a user (calls Issue Service)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "503", description = "Issue Service is unavailable")})
    public ResponseEntity<List<IssueInfo>> getIssues(@PathVariable Integer userId) {
        return ResponseEntity.ok(userIssueService.issuesOfUser(userId));
    }

    @GetMapping("/username/{username}/issues")
    @Operation(summary = "List the issues assigned to a user, found by name (calls Issue Service)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "503", description = "Issue Service is unavailable")})
    public ResponseEntity<List<IssueInfo>> getIssuesByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userIssueService.issuesOfUsername(username));
    }
}
