// filename: IssueService.java
package com.deloitte.its.issueservice.service;
import com.deloitte.its.issueservice.client.ProjectClient.ProjectInfo;
import com.deloitte.its.issueservice.exception.ApiException;
import org.springframework.http.HttpStatus;
import com.deloitte.its.issueservice.client.ProjectClient;
import com.deloitte.its.issueservice.client.UserClient;
import com.deloitte.its.issueservice.client.UserClient.UserInfo;
import com.deloitte.its.issueservice.dto.IssueRequest;
import com.deloitte.its.issueservice.dto.IssueResponse;
//import com.deloitte.its.issueservice.exception.ApiException;
import com.deloitte.its.issueservice.model.Issue;
import com.deloitte.its.issueservice.model.Status;
import com.deloitte.its.issueservice.repository.IssueRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IssueService {
	public List<IssueResponse> getByOwner(Integer ownerId) {
        List<ProjectInfo> projects = projectClient.findProjectsByOwner(ownerId);
        if (projects == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Owner not found: " + ownerId);
        }
        return projects.stream()
                .flatMap(p -> issueRepository.findByProject(p.id()).stream())
                .map(IssueResponse::from)
                .toList();
    }

    private static final String ASSIGNEE_ROLE = "ASSIGNEE";

    private final IssueRepository issueRepository;
    private final UserClient userClient;
    private final ProjectClient projectClient;

    public IssueService(IssueRepository issueRepository, UserClient userClient,
                        ProjectClient projectClient) {
        this.issueRepository = issueRepository;
        this.userClient = userClient;
        this.projectClient = projectClient;
    }

    // No @Transactional: validateReferences() calls other services over HTTP,
    // and save() is already transactional on its own.
    public IssueResponse create(IssueRequest request) {
        validateReferences(request);

        Issue issue = new Issue();
        apply(issue, request);
        issue.setStatus(request.status() == null ? Status.TO_DO : request.status());
        issue.setCreatedBy(request.createdBy());
        issue.setCreatedOn(LocalDate.now());
        issue.setLastUpdated(LocalDate.now());
        return IssueResponse.from(issueRepository.save(issue));
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> getAll() {
        return issueRepository.findAll().stream().map(IssueResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public IssueResponse getById(Integer id) {
        return IssueResponse.from(find(id));
    }

    // Optional rule: 404 if the project doesn't exist
    public List<IssueResponse> getByProject(Integer projectId) {
        requireProject(projectId);
        return issueRepository.findByProject(projectId).stream().map(IssueResponse::from).toList();
    }

    // Optional rule: 404 if the user doesn't exist
    public List<IssueResponse> getByAssignee(Integer userId) {
        requireUser(userId, "Assignee");
        return issueRepository.findByAssignee(userId).stream().map(IssueResponse::from).toList();
    }

    /** On update, createdBy and createdOn stay as they were; lastUpdated moves to today. */
    public IssueResponse update(Integer id, IssueRequest request) {
        Issue issue = find(id);          // 404 first, before any remote call
        validateReferences(request);
        apply(issue, request);
        if (request.status() != null) {  // keep the current status if none is sent
            issue.setStatus(request.status());
        }
        issue.setLastUpdated(LocalDate.now());
        return IssueResponse.from(issueRepository.save(issue));
    }

    @Transactional
    public void delete(Integer id) {
        issueRepository.delete(find(id));
    }

    // ---------- helpers ----------

    private Issue find(Integer id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Issue not found: " + id));
    }

    /** Copies the editable fields. Status, createdBy and the dates are handled by the callers. */
    private void apply(Issue issue, IssueRequest r) {
        issue.setSummary(r.summary());
        issue.setDescription(r.description());
        issue.setPriority(r.priority());
        issue.setType(r.type());
        issue.setProject(r.project());
        issue.setAssignee(r.assignee());
        issue.setSprint(r.sprint());
        issue.setStoryPoint(r.storyPoint());
        issue.setTags(r.tags());
    }

    /** The project must exist, the assignee (if any) must be an ASSIGNEE, and the creator must exist. */
    private void validateReferences(IssueRequest r) {
        requireProject(r.project());

        if (r.assignee() != null) {
            UserInfo assignee = requireUser(r.assignee(), "Assignee");
            if (!ASSIGNEE_ROLE.equals(assignee.role())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "User " + assignee.userId() + " is not an ASSIGNEE");
            }
        }

        if (r.createdBy() != null) {
            requireUser(r.createdBy(), "Creator");
        }
    }

    private void requireProject(Integer projectId) {
        if (projectClient.findProject(projectId) == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Project not found: " + projectId);
        }
    }

    private UserInfo requireUser(Integer userId, String label) {
        UserInfo user = userClient.findUser(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, label + " not found: " + userId);
        }
        return user;
    }
}
