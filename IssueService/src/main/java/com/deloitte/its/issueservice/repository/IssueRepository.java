package com.deloitte.its.issueservice.repository;

import com.deloitte.its.issueservice.model.Issue;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IssueRepository extends JpaRepository<Issue, Integer> {

    List<Issue> findByProject(Integer project);

    List<Issue> findByAssignee(Integer assignee);
    
}
