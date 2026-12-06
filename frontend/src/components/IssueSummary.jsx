import StatusBadge from "./StatusBadge";
import { priorityLabels, typeLabels } from "../services/issueLabels";

export default function IssueSummary({ issue, project, assignee, statusControl }) {
  const fields = [
    ["Project", project?.projectName],
    ["Assignee", assignee?.name || "Unassigned"],
    ["Status", <StatusBadge status={issue.status} />],
    ["Priority", priorityLabels[issue.priority]],
    ["Type", typeLabels[issue.type]],
    ["Sprint", issue.sprint],
    ["Story points", issue.storyPoint],
    ["Tags", issue.tags],
    ["Created", issue.createdOn],
    ["Last updated", issue.lastUpdated]
  ];

  return <>
    <h1 className="issue-detail-title">{issue.summary}</h1>
    <div className="workspace-grid issue-detail-intro">
      <div><h2>Description</h2><p>{issue.description || "No description provided."}</p></div>
      {statusControl}
    </div>
    <h2>Details</h2>
    <dl className="workspace-details">
      {fields.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value ?? "—"}</dd></div>)}
    </dl>
  </>;
}
