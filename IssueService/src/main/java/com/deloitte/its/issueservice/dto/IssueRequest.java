package com.deloitte.its.issueservice.dto;

import com.deloitte.its.issueservice.model.IssueType;
import com.deloitte.its.issueservice.model.Priority;
import com.deloitte.its.issueservice.model.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** JSON the client sends. createdOn and lastUpdated are NOT here: the server sets them. */
public record IssueRequest(
        @NotBlank(message = "Summary is required") String summary,
        String description,
        @NotNull(message = "Priority is required") Priority priority,
        Status status,                                   // optional, defaults to TO_DO
        @NotNull(message = "Type is required") IssueType type,
        @NotNull(message = "Project id is required") Integer project,
        Integer assignee,                                // optional
        @NotNull(message = "createdBy (user id) is required") Integer createdBy,
        String sprint,
        @Min(value = 0, message = "Story point cannot be negative") Integer storyPoint,
        String tags
) { }
