package com.deloitte.its.projectservice.controller;

import com.deloitte.its.projectservice.dto.ProjectRequest;
import com.deloitte.its.projectservice.dto.ProjectResponse;
import com.deloitte.its.projectservice.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Project management endpoints")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    @Operation(summary = "List all projects")
    @ApiResponse(responseCode = "200", description = "Projects returned")
    public ResponseEntity<List<ProjectResponse>> getAll() {
        return ResponseEntity.ok(projectService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a project by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Project found"),
        @ApiResponse(responseCode = "404", description = "Project not found")})
    public ResponseEntity<ProjectResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(projectService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create a project")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Project created"),
        @ApiResponse(responseCode = "400", description = "Invalid input or user is not a PROJECT_OWNER"),
        @ApiResponse(responseCode = "404", description = "Owner user not found"),
        @ApiResponse(responseCode = "503", description = "User Service is unavailable")})
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
        ProjectResponse created = projectService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Project updated"),
        @ApiResponse(responseCode = "400", description = "Invalid input or user is not a PROJECT_OWNER"),
        @ApiResponse(responseCode = "404", description = "Project or owner not found"),
        @ApiResponse(responseCode = "503", description = "User Service is unavailable")})
    public ResponseEntity<ProjectResponse> update(@PathVariable Integer id,
                                                  @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Project deleted"),
        @ApiResponse(responseCode = "404", description = "Project not found")})
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "List projects of an owner")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Projects returned"),
        @ApiResponse(responseCode = "404", description = "Owner not found")})
    public ResponseEntity<List<ProjectResponse>> getByOwner(@PathVariable Integer ownerId) {
        return ResponseEntity.ok(projectService.getByOwner(ownerId));
    }
}
