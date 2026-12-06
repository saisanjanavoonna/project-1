import { useCallback, useState } from "react";
import { Link, useOutletContext, useParams } from "react-router-dom";
import { IssueSelect } from "../components/IssueForm";
import IssueSummary from "../components/IssueSummary";
import Resource from "../components/Resource";
import { statusLabels } from "../services/issueLabels";
import useResource from "../services/useResource";
import { errorMessage, getIssue, getProject, saveIssue } from "../services/workspaceService";

function AssignedIssue({ initialIssue, project, user }) {
  const [issue, setIssue] = useState(initialIssue);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [saved, setSaved] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    const status = Number(new FormData(event.currentTarget).get("status"));
    setBusy(true);
    setSaved(false);
    setError("");
    try {
      const { data } = await saveIssue({ ...issue, status }, issue.id);
      setIssue(data);
      setSaved(true);
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      setBusy(false);
    }
  }

  return <section>
    <nav className="workspace-breadcrumb" aria-label="Breadcrumb">
      <Link to="/assigned">Issue dashboard</Link><span>/</span><span>Issue details</span>
    </nav>
    <form className="workspace-form issue-form" onSubmit={submit}>
      <IssueSummary issue={issue} project={project} assignee={user} statusControl={
        <IssueSelect name="status" label="Status" options={statusLabels} value={issue.status} />
      } />
      <div className="workspace-actions"><button disabled={busy}>{busy ? "Updating…" : "Save updates"}</button></div>
      {error && <p role="alert">{error}</p>}
      {saved && <p role="status">Status updated.</p>}
    </form>
  </section>;
}

export default function AssigneeIssueDetails() {
  const { id } = useParams();
  const { user } = useOutletContext();
  const result = useResource(useCallback(async () => {
    const issue = await getIssue(id);
    if (issue.assignee !== user.userId) return null;
    return { issue, project: await getProject(issue.project) };
  }, [id, user.userId]));

  return <Resource result={result}>{(data) => data
    ? <AssignedIssue key={id} initialIssue={data.issue} project={data.project} user={user} />
    : <p role="alert">This issue is unavailable.</p>}</Resource>;
}
