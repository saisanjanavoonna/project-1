// filename: ProjectClient.java
package com.deloitte.its.issueservice.client;

import com.deloitte.its.issueservice.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import feign.FeignException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ProjectClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProjectInfo(@JsonAlias("projectId") Integer id, String projectName) { }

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

    /** Returns the owner's projects, or null if Project Service answers 404 (owner not found). */
    public List<ProjectInfo> findProjectsByOwner(Integer ownerId) {
        try {
            return projectApi.getProjectsByOwner(ownerId);
        } catch (FeignException.NotFound e) {
            return null;
        } catch (FeignException.BadRequest e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "User " + ownerId + " is not a PROJECT_OWNER");
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Project Service is unavailable");
        }
    }
}
