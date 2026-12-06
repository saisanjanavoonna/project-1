// filename: ProjectController.java
package com.deloitte.its.projectservice.controller;

import com.deloitte.its.projectservice.client.IssueClient.IssueInfo;
import com.deloitte.its.projectservice.dto.ProjectInsights;
import com.deloitte.its.projectservice.dto.ProjectRequest;
import com.deloitte.its.projectservice.dto.ProjectResponse;
import com.deloitte.its.projectservice.service.ProjectIssueService;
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
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects", description = "Project management endpoints")
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectIssueService projectIssueService;

    public ProjectController(ProjectService projectService, ProjectIssueService projectIssueService) {
        this.projectService = projectService;
        this.projectIssueService = projectIssueService;
    }

    @GetMapping
    @Operation(summary = "List all projects")
    @ApiResponse(responseCode = "200", description = "Projects returned")
    public ResponseEntity<List<ProjectResponse>> getAll() {
        return ResponseEntity.ok(projectService.getAll());
    }

    @GetMapping("/{projectId}")
    @Operation(summary = "Get a project by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Project found"),
        @ApiResponse(responseCode = "404", description = "Project not found")})
    public ResponseEntity<ProjectResponse> getById(@PathVariable Integer projectId) {
        return ResponseEntity.ok(projectService.getById(projectId));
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

    @PutMapping("/{projectId}")
    @Operation(summary = "Update a project")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Project updated"),
        @ApiResponse(responseCode = "400", description = "Invalid input or user is not a PROJECT_OWNER"),
        @ApiResponse(responseCode = "404", description = "Project or owner not found"),
        @ApiResponse(responseCode = "503", description = "User Service is unavailable")})
    public ResponseEntity<ProjectResponse> update(@PathVariable Integer projectId,
                                                  @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.update(projectId, request));
    }

    @DeleteMapping("/{projectId}")
    @Operation(summary = "Delete a project")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Project deleted"),
        @ApiResponse(responseCode = "404", description = "Project not found")})
    public ResponseEntity<Void> delete(@PathVariable Integer projectId) {
        projectService.delete(projectId);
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

    @GetMapping("/{projectId}/issues")
    @Operation(summary = "List the issues of a project (calls Issue Service)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "503", description = "Issue Service is unavailable")})
    public ResponseEntity<List<IssueInfo>> getIssues(@PathVariable Integer projectId) {
        return ResponseEntity.ok(projectIssueService.issuesOfProject(projectId));
    }

    @GetMapping("/projectName/{projectName}/issues")
    @Operation(summary = "List the issues of a project by its name (calls Issue Service)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "503", description = "Issue Service is unavailable")})
    public ResponseEntity<List<IssueInfo>> getIssuesByName(@PathVariable String projectName) {
        return ResponseEntity.ok(projectIssueService.issuesOfProjectName(projectName));
    }

    @GetMapping("/{projectId}/insights")
    @Operation(summary = "Issue counts and story points of a project (calls Issue Service)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Insights returned"),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "503", description = "Issue Service is unavailable")})
    public ResponseEntity<ProjectInsights> getInsights(@PathVariable Integer projectId) {
        return ResponseEntity.ok(projectIssueService.insights(projectId));
    }
}
