// filename: IssueApi.java
package com.deloitte.its.userservice.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "issue-service")
public interface IssueApi {

    @GetMapping("/api/v1/issues/assignee/{assigneeId}")
    List<IssueClient.IssueInfo> getByAssignee(@PathVariable("assigneeId") Integer assigneeId);
}
