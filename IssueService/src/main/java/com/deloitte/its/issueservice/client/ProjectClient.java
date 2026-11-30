package com.deloitte.its.issueservice.client;

import com.deloitte.its.issueservice.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ProjectClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProjectInfo(Integer id, String projectName) { }

    private final ProjectApi projectApi;

    public ProjectClient(ProjectApi projectApi) {
        this.projectApi = projectApi;
    }

    /** Returns the project, or null if Project Service answers 404. */
    public ProjectInfo findProject(Integer projectId) {
        try {
            return projectApi.getProject(projectId);
        } catch (FeignException.NotFound e) {
            return null;
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Project Service is unavailable");
        }
    }
}
