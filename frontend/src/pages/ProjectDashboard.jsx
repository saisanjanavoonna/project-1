import { useState } from "react";
import { FolderOpen } from "lucide-react";
import { Link, useNavigate, useOutletContext, useParams } from "react-router-dom";
import IssueBoard from "../components/IssueBoard";
import Resource from "../components/Resource";
import { priorityLabels } from "../services/issueLabels";

function ProjectIssues({ project, projects, issues, users, user, search }) {
  const [assignee, setAssignee] = useState("");
  const [priority, setPriority] = useState("");
  const usersById = new Map(users.map((person) => [person.userId, person]));
  const projectIssues = issues.filter((issue) => issue.project === project.id);
  const assignedIds = new Set(projectIssues.map((issue) => issue.assignee));
  const matching = projectIssues.filter((issue) =>
    (!assignee || (assignee === "unassigned" ? !issue.assignee : String(issue.assignee) === assignee))
    && (!priority || String(issue.priority) === priority)
  );

  return <>
    <section className="project-overview">
      <div className="workspace-section-heading">
        <h1>Project dashboard</h1>
        <Link className="workspace-secondary" to={`/projects/${project.id}/edit`}>Edit project</Link>
      </div>
      <ProjectControls project={project} projects={projects} user={user} />
      <div className="workspace-grid workspace-filters">
        <label>Filter by assignee<select value={assignee} onChange={(event) => setAssignee(event.target.value)}>
          <option value="">All assignees</option>
          {assignedIds.has(null) && <option value="unassigned">Unassigned</option>}
          {users.filter((person) => assignedIds.has(person.userId)).map((person) =>
            <option key={person.userId} value={person.userId}>{person.name}</option>)}
        </select></label>
        <label>Filter by priority<select value={priority} onChange={(event) => setPriority(event.target.value)}>
          <option value="">All priorities</option>
          {Object.entries(priorityLabels).map(([code, label]) => <option key={code} value={code}>{label}</option>)}
        </select></label>
      </div>
    </section>
    <IssueBoard issues={matching} path="/issues" search={search} usersById={usersById} />
  </>;
}

function ProjectControls({ project, projects, user }) {
  const navigate = useNavigate();
  return <>
    <div className="workspace-grid">
      <label>Project name<select value={project.id} onChange={(event) => navigate(`/projects/${event.target.value}`)}>
        {projects.map((item) => <option key={item.id} value={item.id}>{item.projectName}</option>)}
      </select></label>
      <div className="project-owner"><span>Project owner</span><strong>{user.name}</strong></div>
    </div>
    <p className="project-dates">Start date {project.startDate} {project.endDate && <> · End date {project.endDate}</>}</p>
  </>;
}

export default function ProjectDashboard() {
  const { user, search, resource } = useOutletContext();
  const { id } = useParams();
  return <Resource result={resource}>{({ projects, issues, users }) => {
    if (!projects.length) return <section className="workspace-empty">
      <FolderOpen size={32} aria-hidden="true" />
      <h1>No projects available</h1>
      <Link className="workspace-primary" to="/projects/new">Create project</Link>
    </section>;
    const project = id ? projects.find((item) => String(item.id) === id) : projects[0];
    if (!project) return <p role="alert">Project unavailable.</p>;
    return <ProjectIssues project={project} projects={projects} issues={issues} users={users} user={user} search={search} />;
  }}</Resource>;
}
