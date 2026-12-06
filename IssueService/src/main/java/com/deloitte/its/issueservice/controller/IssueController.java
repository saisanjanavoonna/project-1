// filename: IssueController.java
package com.deloitte.its.issueservice.controller;

import com.deloitte.its.issueservice.dto.IssueRequest;
import com.deloitte.its.issueservice.dto.IssueResponse;
import com.deloitte.its.issueservice.service.IssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/issues")
@Tag(name = "Issues", description = "Issue management endpoints")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping
    @Operation(summary = "Retrieve all issues")
    @ApiResponse(responseCode = "200", description = "Issues returned")
    public ResponseEntity<List<IssueResponse>> getAll() {
        return ResponseEntity.ok(issueService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve an issue by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issue found"),
        @ApiResponse(responseCode = "404", description = "Issue not found")})
    public ResponseEntity<IssueResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(issueService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create an issue")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Issue created"),
        @ApiResponse(responseCode = "400", description = "Invalid input or user has the wrong role"),
        @ApiResponse(responseCode = "404", description = "Project, assignee or creator not found"),
        @ApiResponse(responseCode = "503", description = "Project or User Service is unavailable")})
    public ResponseEntity<IssueResponse> create(@Valid @RequestBody IssueRequest request) {
        IssueResponse created = issueService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an issue")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issue updated"),
        @ApiResponse(responseCode = "400", description = "Invalid input or user has the wrong role"),
        @ApiResponse(responseCode = "404", description = "Issue, project or user not found"),
        @ApiResponse(responseCode = "503", description = "Project or User Service is unavailable")})
    public ResponseEntity<IssueResponse> update(@PathVariable Integer id,
                                                @Valid @RequestBody IssueRequest request) {
        return ResponseEntity.ok(issueService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an issue")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Issue deleted"),
        @ApiResponse(responseCode = "404", description = "Issue not found")})
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        issueService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "Retrieve all issues of a project")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "Project not found")})
    public ResponseEntity<List<IssueResponse>> getByProject(@PathVariable Integer projectId) {
        return ResponseEntity.ok(issueService.getByProject(projectId));
    }

    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Retrieve all issues in the projects owned by a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "Owner not found"),
        @ApiResponse(responseCode = "503", description = "Project Service is unavailable")})
    public ResponseEntity<List<IssueResponse>> getByOwner(@PathVariable Integer ownerId) {
        return ResponseEntity.ok(issueService.getByOwner(ownerId));
    }

    @GetMapping("/assignee/{assigneeId}")
    @Operation(summary = "Retrieve all issues assigned to a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Issues returned"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "503", description = "User Service is unavailable")})
    public ResponseEntity<List<IssueResponse>> getByAssignee(@PathVariable Integer assigneeId) {
        return ResponseEntity.ok(issueService.getByAssignee(assigneeId));
    }
}
