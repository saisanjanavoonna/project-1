// filename: UserIssueService.java
package com.deloitte.its.userservice.service;

import com.deloitte.its.userservice.client.IssueClient;
import com.deloitte.its.userservice.client.IssueClient.IssueInfo;
import com.deloitte.its.userservice.dto.UserResponse;
import com.deloitte.its.userservice.exception.ApiException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** User endpoints that need data from Issue Service. Kept separate so UserService is untouched. */
@Service
public class UserIssueService {

    private final UserService userService;
    private final IssueClient issueClient;

    public UserIssueService(UserService userService, IssueClient issueClient) {
        this.userService = userService;
        this.issueClient = issueClient;
    }

    public List<IssueInfo> issuesOfUser(Integer userId) {
        return fetchIssues(userId);
    }

    public List<IssueInfo> issuesOfUsername(String username) {
        UserResponse user = userService.getAllUsers().stream()
                .filter(u -> u.name() != null && u.name().equalsIgnoreCase(username))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "User not found: " + username));
        return fetchIssues(user.userId());
    }

    private List<IssueInfo> fetchIssues(Integer userId) {
        List<IssueInfo> issues = issueClient.findByAssignee(userId);
        if (issues == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found: " + userId);
        }
        return issues;
    }
}
