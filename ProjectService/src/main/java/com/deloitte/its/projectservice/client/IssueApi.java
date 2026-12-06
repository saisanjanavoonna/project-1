// filename: IssueApi.java
package com.deloitte.its.projectservice.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "issue-service")
public interface IssueApi {

    @GetMapping("/api/v1/issues/project/{projectId}")
    List<IssueClient.IssueInfo> getByProject(@PathVariable("projectId") Integer projectId);
}
