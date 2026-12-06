import { useCallback } from "react";
import { Link, useOutletContext } from "react-router-dom";
import IssueForm from "../components/IssueForm";
import Resource from "../components/Resource";
import useResource from "../services/useResource";
import { getAllUsers } from "../services/userService";
import { getProjects } from "../services/workspaceService";

export default function CreateIssue() {
  const { user } = useOutletContext();
  const result = useResource(useCallback(() => Promise.all([getProjects(user.userId), getAllUsers()]), [user.userId]));
  return <section>
    <h1>Create issue</h1>
    <Resource result={result}>{([projects, users]) => projects.length
      ? <IssueForm user={user} projects={projects} assignees={users.filter((person) => person.role === "ASSIGNEE")} />
      : <p><Link to="/projects/new">Create a project</Link> before adding an issue.</p>}</Resource>
  </section>;
}
