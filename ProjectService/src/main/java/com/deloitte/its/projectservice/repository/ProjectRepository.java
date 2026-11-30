package com.deloitte.its.projectservice.repository;

import com.deloitte.its.projectservice.model.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Integer> {

    /** Derived query: Spring writes "WHERE project_owner = ?" from the method name. */
    List<Project> findByProjectOwner(Integer projectOwner);
}
