import { Folder, FolderPlus, ListTodo, LogOut, SquarePlus } from "lucide-react";
import { NavLink } from "react-router-dom";
import Avatar from "./Avatar";

export default function Sidebar({ user, logout, result }) {
  const owner = user.role === "PROJECT_OWNER";
  const stats = result.data;
  return <aside className="workspace-sidebar">
    <div className="workspace-profile">
      <Avatar user={user} />
      <strong>{user.name}</strong>
      <span>{user.email}</span>
    </div>
    <dl className="workspace-stats">
      {owner && <div><dt>Projects created</dt><dd>{stats?.projects.length ?? "—"}</dd></div>}
      <div><dt>{owner ? "Issues created" : "Issues assigned"}</dt><dd>{stats?.issueCount ?? "—"}</dd></div>
    </dl>
    <nav aria-label="Workspace">
      {owner ? <>
        <NavLink to="/projects" end><Folder size={17} /> Project dashboard</NavLink>
        <NavLink to="/projects/new"><FolderPlus size={17} /> Create project</NavLink>
        <NavLink to="/issues/new"><SquarePlus size={17} /> Create issue</NavLink>
      </> : <NavLink to="/assigned"><ListTodo size={17} /> Issue dashboard</NavLink>}
    </nav>
    <button className="workspace-secondary workspace-logout" onClick={logout}>
      <LogOut size={17} aria-hidden="true" /> Sign out
    </button>
  </aside>;
}
