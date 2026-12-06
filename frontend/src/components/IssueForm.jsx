import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { priorityLabels, statusLabels, typeLabels } from "../services/issueLabels";
import { deleteIssue, errorMessage, saveIssue } from "../services/workspaceService";

export function IssueSelect({ name, label, options, value }) {
  return <label>{label}<select name={name} aria-label={label} required defaultValue={value || ""}>
    <option value="" disabled>Select {label.toLowerCase()}</option>
    {Object.entries(options).map(([code, text]) => <option key={code} value={code}>{text}</option>)}
  </select></label>;
}

export default function IssueForm({ issue, user, projects, assignees }) {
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
    const summary = fields.get("summary").trim();
    if (!summary) {
      setError("Enter a summary.");
      return;
    }

    const payload = {
      summary,
      description: fields.get("description").trim() || null,
      project: Number(fields.get("project")),
      assignee: Number(fields.get("assignee")) || null,
      type: Number(fields.get("type")),
      priority: Number(fields.get("priority")),
      status: Number(fields.get("status")),
      createdBy: issue?.createdBy || user.userId,
      sprint: fields.get("sprint").trim() || null,
      storyPoint: fields.get("storyPoint") === "" ? null : Number(fields.get("storyPoint")),
      tags: fields.get("tags").trim() || null
    };

    run(() => saveIssue(payload, issue?.id), ({ data }) => `/projects/${data.project}`);
  }

  return <form className="workspace-form issue-form" onSubmit={submit} onReset={() => setError("")}>
    <div className="workspace-grid">
      <label>Summary<input name="summary" required maxLength={255} defaultValue={issue?.summary} /></label>
      <IssueSelect name="type" label="Type" options={typeLabels} value={issue?.type} />
      <IssueSelect name="project" label="Project"
        options={Object.fromEntries(projects.map((project) => [project.id, project.projectName]))}
        value={issue?.project ?? (projects.length === 1 ? projects[0].id : undefined)} />
      <IssueSelect name="priority" label="Priority" options={priorityLabels} value={issue?.priority} />
      <label className="workspace-span">Description<textarea name="description" defaultValue={issue?.description} /></label>
      <label>Assignee<select name="assignee" defaultValue={issue?.assignee || ""}>
        <option value="">Unassigned</option>
        {assignees.map((person) => <option key={person.userId} value={person.userId}>{person.name} ({person.email})</option>)}
      </select></label>
      <label>Tags<input name="tags" maxLength={255} defaultValue={issue?.tags} /></label>
      <label>Sprint<input name="sprint" maxLength={255} defaultValue={issue?.sprint} /></label>
      <label>Story points<input name="storyPoint" type="number" min="0" max="2147483647" defaultValue={issue?.storyPoint} /></label>
      <IssueSelect name="status" label="Status" options={statusLabels} value={issue?.status || 1} />
    </div>
    {error && <p role="alert">{error}</p>}
    <div className="workspace-actions">
      <button disabled={busy}>{busy ? "Saving…" : issue ? "Save changes" : "Create issue"}</button>
      <button className="workspace-secondary" type="reset" disabled={busy}>Reset</button>
      {issue && <button className="workspace-secondary" type="button" disabled={busy} onClick={() => {
        if (window.confirm("Delete this issue?")) run(() => deleteIssue(issue.id), () => `/projects/${issue.project}`);
      }}>Delete issue</button>}
    </div>
  </form>;
}
