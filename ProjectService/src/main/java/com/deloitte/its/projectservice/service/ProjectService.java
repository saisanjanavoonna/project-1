package com.deloitte.its.projectservice.service;

import com.deloitte.its.projectservice.client.UserClient;
import com.deloitte.its.projectservice.client.UserClient.UserInfo;
import com.deloitte.its.projectservice.dto.ProjectRequest;
import com.deloitte.its.projectservice.dto.ProjectResponse;
import com.deloitte.its.projectservice.exception.ApiException;
import com.deloitte.its.projectservice.model.Project;
import com.deloitte.its.projectservice.repository.ProjectRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private static final String PROJECT_OWNER_ROLE = "PROJECT_OWNER";

    private final ProjectRepository projectRepository;
    private final UserClient userClient;

    public ProjectService(ProjectRepository projectRepository, UserClient userClient) {
        this.projectRepository = projectRepository;
        this.userClient = userClient;
    }

    // No @Transactional: validate() calls User Service over HTTP,
    // and save() is already transactional on its own.
    public ProjectResponse create(ProjectRequest request) {
        validate(request);
        Project project = new Project();
        apply(project, request);
        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream().map(ProjectResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(Integer id) {
        return ProjectResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getByOwner(Integer ownerId) {
        requireUser(ownerId); // 404 if the owner doesn't exist (optional rule)
        return projectRepository.findByProjectOwner(ownerId).stream()
                .map(ProjectResponse::from).toList();
    }

    public ProjectResponse update(Integer id, ProjectRequest request) {
        Project project = find(id);   // 404 first, before any remote call
        validate(request);
        apply(project, request);
        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional
    public void delete(Integer id) {
        projectRepository.delete(find(id));
    }

    // ---------- helpers ----------

    private Project find(Integer id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found: " + id));
    }

    private void apply(Project project, ProjectRequest request) {
        project.setProjectName(request.projectName());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setProjectOwner(request.projectOwner());
    }

    /** Business rules: dates make sense, and the owner is a real PROJECT_OWNER user. */
    private void validate(ProjectRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End date cannot be before start date");
        }
        UserInfo owner = requireUser(request.projectOwner());
        if (!PROJECT_OWNER_ROLE.equals(owner.role())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "User " + owner.userId() + " is not a PROJECT_OWNER");
        }
    }

    private UserInfo requireUser(Integer userId) {
        UserInfo user = userClient.findUser(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Owner user not found: " + userId);
        }
        return user;
    }
}
