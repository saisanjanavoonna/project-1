// filename: ProjectIssueService.java
package com.deloitte.its.projectservice.service;

import com.deloitte.its.projectservice.client.IssueClient;
import com.deloitte.its.projectservice.client.IssueClient.IssueInfo;
import com.deloitte.its.projectservice.dto.ProjectInsights;
import com.deloitte.its.projectservice.dto.ProjectResponse;
import com.deloitte.its.projectservice.exception.ApiException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Project endpoints that need data from Issue Service. Kept separate so ProjectService is untouched. */
@Service
public class ProjectIssueService {

    private final ProjectService projectService;
    private final IssueClient issueClient;

    public ProjectIssueService(ProjectService projectService, IssueClient issueClient) {
        this.projectService = projectService;
        this.issueClient = issueClient;
    }

    public List<IssueInfo> issuesOfProject(Integer projectId) {
        projectService.getById(projectId);            // 404 if the project doesn't exist
        return fetchIssues(projectId);
    }

    public List<IssueInfo> issuesOfProjectName(String projectName) {
        return fetchIssues(findByName(projectName).id());
    }

    public ProjectInsights insights(Integer projectId) {
        ProjectResponse project = projectService.getById(projectId);
        List<IssueInfo> issues = fetchIssues(projectId);
        int points = issues.stream()
                .map(IssueInfo::storyPoint)
                .filter(p -> p != null)
                .mapToInt(Integer::intValue).sum();
        return new ProjectInsights(project.id(), project.projectName(), issues.size(), points,
                countBy(issues, IssueInfo::status),
                countBy(issues, IssueInfo::priority),
                countBy(issues, IssueInfo::type));
    }

    // ---------- helpers ----------

    private ProjectResponse findByName(String projectName) {
        return projectService.getAll().stream()
                .filter(p -> p.projectName() != null && p.projectName().equalsIgnoreCase(projectName))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Project not found: " + projectName));
    }

    private List<IssueInfo> fetchIssues(Integer projectId) {
        List<IssueInfo> issues = issueClient.findByProject(projectId);
        if (issues == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Project not found: " + projectId);
        }
        return issues;
    }

    private Map<String, Long> countBy(List<IssueInfo> issues, Function<IssueInfo, String> field) {
        return issues.stream().collect(Collectors.groupingBy(
                i -> field.apply(i) == null ? "UNKNOWN" : field.apply(i),
                TreeMap::new, Collectors.counting()));
    }
}
