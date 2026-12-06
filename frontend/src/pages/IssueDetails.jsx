import { useCallback } from "react";
import { Link, useOutletContext, useParams } from "react-router-dom";
import IssueForm from "../components/IssueForm";
import Resource from "../components/Resource";
import useResource from "../services/useResource";
import { getAllUsers } from "../services/userService";
import { getIssue, getProjects } from "../services/workspaceService";

export default function IssueDetails() {
  const { id } = useParams();
  const { user } = useOutletContext();
  const result = useResource(useCallback(() => Promise.all([getIssue(id), getProjects(user.userId), getAllUsers()]), [id, user.userId]));
  return <Resource result={result}>{([issue, projects, users]) => {
    const project = projects.find((item) => item.id === issue.project);
    if (!project) return <p role="alert">Issue unavailable.</p>;
    const assignees = users.filter((person) => person.role === "ASSIGNEE");
    return <section>
      <nav className="workspace-breadcrumb" aria-label="Breadcrumb">
        <Link to={`/projects/${project.id}`}>Project dashboard</Link><span>/</span><span>Edit issue</span>
      </nav>
      <h1>Edit issue</h1>
      <IssueForm key={id} issue={issue} projects={projects} assignees={assignees} user={user} />
    </section>;
  }}</Resource>;
}
