package com.deloitte.its.issueservice.dto;

import com.deloitte.its.issueservice.model.IssueType;
import com.deloitte.its.issueservice.model.Priority;
import com.deloitte.its.issueservice.model.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** JSON the client sends. createdOn and lastUpdated are NOT here: the server sets them. */
public record IssueRequest(
        @NotBlank(message = "Summary is required") String summary,
        String description,
        @Schema(description = "1 Low, 2 Medium, 3 High", allowableValues = {"1", "2", "3"})
        @NotNull(message = "Priority is required") Priority priority,
        @Schema(description = "1 To-Do, 2 Development, 3 Testing, 4 Completed", allowableValues = {"1", "2", "3", "4"})
        Status status,
        @Schema(description = "1 Bug, 2 Task, 3 Story", allowableValues = {"1", "2", "3"})
        @NotNull(message = "Type is required") IssueType type,
        @NotNull(message = "Project id is required") Integer project,
        Integer assignee,                                // optional
        @NotNull(message = "createdBy (user id) is required") Integer createdBy,
        String sprint,
        @Min(value = 0, message = "Story point cannot be negative") Integer storyPoint,
        String tags
) { }
