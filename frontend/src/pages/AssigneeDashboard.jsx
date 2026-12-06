import { useOutletContext } from "react-router-dom";
import IssueBoard from "../components/IssueBoard";
import Resource from "../components/Resource";

export default function AssigneeDashboard() {
  const { user, search, resource } = useOutletContext();
  return <section>
    <h1>Assigned issues</h1>
    <Resource result={resource}>{({ issues, projects }) => <IssueBoard issues={issues}
      path="/assigned" search={search} usersById={new Map([[user.userId, user]])}
      projectsById={new Map(projects.map((project) => [project.id, project]))} />}</Resource>
  </section>;
}
