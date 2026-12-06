import api from "./api";

const projects = "/api/v1/projects";
const issues = "/api/v1/issues";

export const getProjects = (owner) => api.get(owner ? `${projects}/owner/${owner}` : projects).then(({ data }) => data);
export const getProject = (id) => api.get(`${projects}/${id}`).then(({ data }) => data);
export const saveProject = (project, id) => id ? api.put(`${projects}/${id}`, project) : api.post(projects, project);
export const deleteProject = (id) => api.delete(`${projects}/${id}`);
export const getIssues = (scope, id) => api.get(`${issues}/${scope}/${id}`).then(({ data }) => data);
export const getIssue = (id) => api.get(`${issues}/${id}`).then(({ data }) => data);
export const saveIssue = (issue, id) => id ? api.put(`${issues}/${id}`, issue) : api.post(issues, issue);
export const deleteIssue = (id) => api.delete(`${issues}/${id}`);

export function errorMessage(error) {
  const message = error.response?.data?.message;
  return message || (error.response ? "The request could not be completed." : "Unable to reach the API gateway.");
}
