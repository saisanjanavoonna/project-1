import { useCallback, useState } from "react";
import { BrowserRouter, Navigate, Outlet, Route, Routes, useLocation } from "react-router-dom";
import Header from "./components/Header";
import Sidebar from "./components/Sidebar";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import ProjectDashboard from "./pages/ProjectDashboard";
import CreateProject from "./pages/CreateProject";
import CreateIssue from "./pages/CreateIssue";
import IssueDetails from "./pages/IssueDetails";
import AssigneeDashboard from "./pages/AssigneeDashboard";
import AssigneeIssueDetails from "./pages/AssigneeIssueDetails";
import useResource from "./services/useResource";
import { getAllUsers } from "./services/userService";
import { getIssues, getProjects } from "./services/workspaceService";
import "./styles/workspace.css";

const sessionKey = "issuetrack-user";
const home = (user) => user.role === "PROJECT_OWNER" ? "/projects" : "/assigned";

function readSession() {
  try {
    const user = JSON.parse(sessionStorage.getItem(sessionKey));
    return user?.userId && ["PROJECT_OWNER", "ASSIGNEE"].includes(user.role) ? user : null;
  } catch {
    return null;
  }
}

function Workspace({ user, logout, role }) {
  const { pathname } = useLocation();
  if (!user) return <Navigate to="/" replace />;
  if (user.role !== role) return <Navigate to={home(user)} replace />;

  return <WorkspaceScreen key={pathname} pathname={pathname} user={user} logout={logout} />;
}

function WorkspaceScreen({ pathname, user, logout }) {
  const [search, setSearch] = useState("");
  const owner = user.role === "PROJECT_OWNER";
  const [section, segment, action] = pathname.split("/").filter(Boolean);
  const searchable = section === "assigned" ? !segment : section === "projects" && segment !== "new" && !action;
  const resource = useResource(useCallback(async () => {
    const [projects, issues, users] = await Promise.all([
      getProjects(owner ? user.userId : undefined),
      getIssues(owner ? "owner" : "assignee", user.userId),
      owner && searchable ? getAllUsers() : Promise.resolve([user])
    ]);
    return {
      projects, issues, users,
      issueCount: owner ? issues.filter((issue) => issue.createdBy === user.userId).length : issues.length
    };
  }, [owner, searchable, user]));

  return <div className="workspace">
    <Sidebar user={user} logout={logout} result={resource} />
    <div className="workspace-content">
      <Header searchable={searchable} search={search} onSearch={setSearch} />
      <main className="workspace-main">
        <Outlet context={{ user, search, resource }} />
      </main>
    </div>
  </div>;
}

export default function App() {
  const [user, setUser] = useState(readSession);

  function login(account) {
    sessionStorage.setItem(sessionKey, JSON.stringify(account));
    setUser(account);
  }

  function logout() {
    sessionStorage.removeItem(sessionKey);
    setUser(null);
  }

  return <BrowserRouter><Routes>
    <Route path="/" element={user ? <Navigate to={home(user)} replace /> : <Login onLogin={login} />} />
    <Route path="/signup" element={<Signup />} />
    <Route element={<Workspace user={user} logout={logout} role="PROJECT_OWNER" />}>
      <Route path="/projects" element={<ProjectDashboard />} />
      <Route path="/projects/:id" element={<ProjectDashboard />} />
      <Route path="/projects/new" element={<CreateProject />} />
      <Route path="/projects/:id/edit" element={<CreateProject />} />
      <Route path="/issues/new" element={<CreateIssue />} />
      <Route path="/issues/:id" element={<IssueDetails />} />
    </Route>
    <Route element={<Workspace user={user} logout={logout} role="ASSIGNEE" />}>
      <Route path="/assigned" element={<AssigneeDashboard />} />
      <Route path="/assigned/:id" element={<AssigneeIssueDetails />} />
    </Route>
    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes></BrowserRouter>;
}

