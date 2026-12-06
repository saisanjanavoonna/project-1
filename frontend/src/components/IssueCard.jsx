import { Link } from "react-router-dom";
import Avatar from "./Avatar";
import { priorityLabels } from "../services/issueLabels";

export default function IssueCard({ issue, path, project, assignee }) {
  return <li>
    <Link className="issue-card" to={`${path}/${issue.id}`}>
      <div className="issue-card-meta">
        <span>#{issue.id}</span>
        {issue.createdOn && <time dateTime={issue.createdOn}>{issue.createdOn}</time>}
      </div>
      <strong>{issue.summary}</strong>
      {project && <span className="issue-card-project">{project}</span>}
      {issue.description && <p>{issue.description}</p>}
      <div className="issue-card-footer">
        <span className="issue-card-assignee">{assignee && <Avatar key={assignee.userId} user={assignee} />}
          {assignee?.name || "Unassigned"}</span>
        <span className={`issue-priority priority-${issue.priority}`}>{priorityLabels[issue.priority] || "Unknown"}</span>
      </div>
    </Link>
  </li>;
}
