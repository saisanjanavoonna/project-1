import { CheckCheck, CodeXml, FlaskConical, ListTodo } from "lucide-react";
import { statusLabels } from "../services/issueLabels";
import IssueCard from "./IssueCard";

const columns = [[1, ListTodo], [2, CodeXml], [3, FlaskConical], [4, CheckCheck]];

export default function IssueBoard({ issues, path, search, projectsById, usersById }) {
  const query = search.trim().toLowerCase();
  const matching = issues.filter((issue) => [issue.summary, issue.description]
    .some((value) => value?.toLowerCase().includes(query)));

  return <>
    {query && !matching.length && <p className="workspace-notice" role="status">No issues match your search.</p>}
    <div className="issue-board" aria-label="Issue board">
      {columns.map(([code, Icon]) => {
        const items = matching.filter((issue) => Number(issue.status) === code);
        return <section className={`issue-column status-${code}`} key={code} aria-label={statusLabels[code]}>
          <h2><Icon size={16} aria-hidden="true" /> {statusLabels[code]} <span>{items.length}</span></h2>
          {items.length ? <ul>{items.map((issue) => <IssueCard key={issue.id} issue={issue} path={path}
            assignee={usersById.get(issue.assignee)} project={projectsById?.get(issue.project)?.projectName} />)}</ul>
            : <p className="issue-column-empty">No issues</p>}
        </section>;
      })}
    </div>
  </>;
}
