package com.deloitte.its.issueservice.client;
import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.its.issueservice.client.ProjectClient.ProjectInfo;

@FeignClient(name = "project-service")

public interface ProjectApi {

@GetMapping("/api/projects/{id}")

ProjectInfo getProject(@PathVariable("id") Integer id);

}


