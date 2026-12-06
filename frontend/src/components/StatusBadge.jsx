import { statusLabels } from "../services/issueLabels";

export default function StatusBadge({ status }) {
  return <span className="workspace-status">{statusLabels[status] || "Unknown status"}</span>;
}
