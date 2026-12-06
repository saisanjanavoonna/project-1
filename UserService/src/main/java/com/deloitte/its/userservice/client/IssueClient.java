// filename: IssueClient.java
package com.deloitte.its.userservice.client;

import com.deloitte.its.userservice.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import feign.FeignException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class IssueClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record IssueInfo(Integer id, String summary, String description, String priority,
                            String status, String type, Integer project, Integer assignee,
                            Integer createdBy, String sprint, Integer storyPoint, String tags,
                            LocalDate createdOn, LocalDate lastUpdated) { }

    private final IssueApi issueApi;

    public IssueClient(IssueApi issueApi) {
        this.issueApi = issueApi;
    }

    /** Returns the user's assigned issues, or null if Issue Service answers 404 (user not found). */
    public List<IssueInfo> findByAssignee(Integer assigneeId) {
        try {
            return issueApi.getByAssignee(assigneeId);
        } catch (FeignException.NotFound e) {
            return null;
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Issue Service is unavailable");
        }
    }
}
