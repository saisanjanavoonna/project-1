package com.deloitte.its.issueservice.dto;

import com.deloitte.its.issueservice.model.Issue;
import com.deloitte.its.issueservice.model.IssueType;
import com.deloitte.its.issueservice.model.Priority;
import com.deloitte.its.issueservice.model.Status;
import java.time.LocalDate;

public record IssueResponse(Integer id, String summary, String description, Priority priority,
                            Status status, IssueType type, Integer project, Integer assignee,
                            Integer createdBy, String sprint, Integer storyPoint, String tags,
                            LocalDate createdOn, LocalDate lastUpdated) {

    public static IssueResponse from(Issue i) {
        return new IssueResponse(i.getId(), i.getSummary(), i.getDescription(), i.getPriority(),
                i.getStatus(), i.getType(), i.getProject(), i.getAssignee(), i.getCreatedBy(),
                i.getSprint(), i.getStoryPoint(), i.getTags(), i.getCreatedOn(), i.getLastUpdated());
    }
}
