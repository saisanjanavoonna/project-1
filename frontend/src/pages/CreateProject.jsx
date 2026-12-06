import { useCallback, useState } from "react";
import { useNavigate, useOutletContext, useParams } from "react-router-dom";
import Resource from "../components/Resource";
import useResource from "../services/useResource";
import { deleteProject, errorMessage, getProjects, saveProject } from "../services/workspaceService";

function ProjectForm({ user, project }) {
  const navigate = useNavigate();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function run(action, path) {
    if (busy) return;
    setBusy(true);
    setError("");
    try {
      const response = await action();
      navigate(path(response));
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      setBusy(false);
    }
  }

  function submit(event) {
    event.preventDefault();
    const fields = new FormData(event.currentTarget);
    const projectName = fields.get("projectName").trim();
    const startDate = fields.get("startDate");
    const endDate = fields.get("endDate") || null;
    if (!projectName || (endDate && endDate < startDate)) {
      setError("Enter a project name and an end date on or after the start date.");
      return;
    }
    run(() => saveProject({ projectName, startDate, endDate, projectOwner: user.userId }, project?.id),
      ({ data }) => `/projects/${data.id}`);
  }

  return <section>
    <h1>{project ? "Edit project" : "New project"}</h1>
    <form onSubmit={submit} className="workspace-form">
      <label>Project name<input name="projectName" required maxLength={255} defaultValue={project?.projectName} /></label>
      <label>Start date<input name="startDate" type="date" required defaultValue={project?.startDate} /></label>
      <label>End date<input name="endDate" type="date" defaultValue={project?.endDate} /></label>
      {error && <p role="alert">{error}</p>}
      <div className="workspace-actions">
        <button disabled={busy}>{busy ? "Saving…" : "Save project"}</button>
        {project && <button disabled={busy} type="button" onClick={() => {
          if (window.confirm("Delete this project?")) run(() => deleteProject(project.id), () => "/projects");
        }}>Delete project</button>}
      </div>
    </form>
  </section>;
}

export default function CreateProject() {
  const { user } = useOutletContext();
  const { id } = useParams();
  const result = useResource(useCallback(() => id ? getProjects(user.userId) : Promise.resolve([]), [id, user.userId]));
  return <Resource result={result}>{(projects) => {
    const project = projects.find((item) => String(item.id) === id);
    return id && !project ? <p role="alert">Project unavailable.</p>
      : <ProjectForm key={id || "new"} user={user} project={project} />;
  }}</Resource>;
}
