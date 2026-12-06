// filename: ProjectApi.java
package com.deloitte.its.issueservice.client;

import com.deloitte.its.issueservice.client.ProjectClient.ProjectInfo;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "project-service")
public interface ProjectApi {

    @GetMapping("/api/v1/projects/{id}")
    ProjectInfo getProject(@PathVariable("id") Integer id);

    @GetMapping("/api/v1/projects/owner/{ownerId}")
    List<ProjectInfo> getProjectsByOwner(@PathVariable("ownerId") Integer ownerId);
}
