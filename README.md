# IssueTrack – Project & Issue Management System

IssueTrack lets project owners organize projects and assign issues. Assignees use a separate workspace to view assigned issues and update status.

## Architecture

```mermaid
flowchart LR
    UI[React and Axios] --> Gateway[API Gateway :8080]
    Gateway --> Users[UserService :8081]
    Gateway --> Projects[ProjectService :8082]
    Gateway --> Issues[IssueService :8083]
    Discovery[Eureka :8761] -. discovery .- Gateway
    Discovery -. registration .- Users
    Discovery -. registration .- Projects
    Discovery -. registration .- Issues
    Issues -->|OpenFeign| Users
    Issues -->|OpenFeign| Projects
    Projects -->|OpenFeign| Users
    Users --> U[(user_db)]
    Projects --> P[(project_db)]
    Issues --> I[(issue_db)]
```

The backend targets Java 17 and uses Maven, Spring Boot, Spring Cloud Gateway MVC, Eureka, OpenFeign, Spring Data JPA, Bean Validation and Springdoc. The frontend uses React, Vite, React Router, Axios, Lucide and CSS. Its `pages` directory contains the forms and dashboards, `components` contains shared workspace UI and `services` holds gateway requests.

Each domain service owns a MySQL schema. Users, projects and issues use generated integer primary keys. Emails are unique and passwords are stored as BCrypt hashes. Project ownership and issue relationships use numeric IDs validated through OpenFeign. The user and project APIs also expose issue queries through OpenFeign. Project deletion currently removes the project row. Confirm the required handling of associated issues before deleting a populated project.

## Run locally

1. Install JDK 17, Maven or the provided Maven wrappers, MySQL 8, and Node.js 24 with npm. Use MySQL Workbench for schema inspection and Postman for API checks.
2. Start MySQL on port 3306. Create `user_db`, `project_db` and `issue_db` and grant your application account access to each schema. The services' existing Hibernate update setting initializes tables. Set `ITS_DB_USERNAME` and `ITS_DB_PASSWORD` in each database-backed service's environment.
3. In separate terminals, run `mvn spring-boot:run` inside `EurekaServer`, then inside `UserService`, `ProjectService` and `IssueService`, then inside `ApiGateway`. Open the Eureka dashboard at `http://localhost:8761` and wait for the three domain services and gateway to register. Each client publishes `/actuator/health` on its own port. During startup, a request can return 503 until the client registry refreshes.
4. In `frontend`, run `npm ci` and `npm run dev`. Open `http://localhost:5173`. Set `VITE_API_URL` if the gateway is elsewhere and set the gateway's `ITS_FRONTEND_ORIGIN` to the exact frontend origin if it differs from the default.
5. Open `http://localhost:8080/swagger-ui.html` and select the service. Each domain service also hosts `/swagger-ui.html` and `/v3/api-docs` on its port.

## Gateway API

| Resource | Endpoints |
| --- | --- |
| Users | `POST /api/v1/users`, `POST /api/v1/users/login`, `GET /api/v1/users`, `GET /api/v1/users/{id}`, `GET /api/v1/users/{id}/issues`, `GET /api/v1/users/username/{username}/issues` |
| Projects | `GET/POST /api/v1/projects`, `GET/PUT/DELETE /api/v1/projects/{id}`, `GET /api/v1/projects/owner/{id}`, `GET /api/v1/projects/{id}/issues`, `GET /api/v1/projects/projectName/{name}/issues`, `GET /api/v1/projects/{id}/insights` |
| Issues | `GET/POST /api/v1/issues`, `GET/PUT/DELETE /api/v1/issues/{id}`, `GET /api/v1/issues/project/{id}`, `GET /api/v1/issues/assignee/{id}`, `GET /api/v1/issues/owner/{id}` |

| Field | Codes |
| --- | --- |
| Status | 1 To-Do, 2 Development, 3 Testing, 4 Completed |
| Priority | 1 Low, 2 Medium, 3 High |
| Type | 1 Bug, 2 Task, 3 Story |

Existing MySQL enum names are preserved. A legacy Critical priority or Epic type reads as an unspecified value in the API. Use a documented value when editing those records. Confirm the original assignment's physical column format before migrating an existing database.

## Postman and browser checks

Set the Postman base URL to `http://localhost:8080` and use JSON request bodies.

1. Register a `PROJECT_OWNER` and an `ASSIGNEE` with distinct email addresses. Expect 201 and a user ID in each response. Duplicate email returns 409. Login with email, password and role returns 200 for valid credentials and 401 for an incorrect password.
2. Create a project with `projectName`, `startDate`, optional `endDate` and the owner ID in `projectOwner`. Expect 201. Look it up by ID and owner and update its name with PUT. Expect 200. An end date before the start date returns 400.
3. Create an issue with `summary`, `project`, `createdBy`, `assignee`, `type`, `status` and `priority`. Use the IDs from the earlier requests and the codes above. Expect 201. Retrieve it by ID, project and assignee. Update it with PUT and confirm the returned status. Delete it and expect 204, then repeat the GET and expect 404.
4. Check an unknown project or user ID and expect 404. Stop a domain service in a test environment, allow discovery to refresh, and check the gateway and a dependent Feign call for 503.
5. Repeat registration, login, project and issue creation in the browser. Sign in as the assignee, confirm only assigned issues appear, and update a status. Sign out and confirm workspace URLs redirect to login.
6. Run `mvn package` in each backend directory. Run `npm run lint` and `npm run build` in `frontend`.

## Assignment audit

The source audit used the supplied assignment summary. The separate original assignment, ERD and workflow were absent from this copy.

| Milestone | Baseline classification | Evidence and remaining work |
| --- | --- | --- |
| 1. Users | PARTIALLY COMPLETED | Registration, login, safe DTOs, listing and lookup existed. Confirm password and profile rules and whether user update or deletion is required. |
| 2. Projects | PARTIALLY COMPLETED | CRUD, date validation and owner references existed. Project deletion behavior with linked issues and the exact required fields need confirmation. |
| 3. Issues | IMPLEMENTED BUT INCORRECT | Creation, update and lookups existed. Added DELETE and corrected the documented codes. Confirm transition rules, creator permissions and physical database mappings. |
| 4. Eureka | PARTIALLY COMPLETED | Server and four clients are configured. Added Actuator health reporting to the four clients and set the health URL in Eureka registration metadata. |
| 5. OpenFeign | PARTIALLY COMPLETED | Clients and missing-resource or unavailable-service handling exist. Startup and failure behavior require live checks. |
| 6. HTTP and OpenAPI | PARTIALLY COMPLETED | Controllers use ResponseEntity and Swagger is configured. Check the live documentation and response contract for each route. |
| 7. Gateway and React | PARTIALLY COMPLETED | Gateway routes and signup existed. Added CORS, API-backed login and the owner and assignee workspace routes. Role checks currently run in React. The backend does not issue or enforce a session or token. Confirm the assignment's authentication mechanism before adding server-side authorization. |
| 8. Build and GitHub | PARTIALLY COMPLETED | Ignore rules and this README are present. All five modules were packaged and tested on the local stack. |


## Verification results

- All five backend modules were built and run locally.
- The Postman collection ran with Newman against Java 17 and an isolated MySQL 8 instance. All 20 requests and 21 assertions passed. Separate API checks covered the CORS preflight, four UP Eureka registrations with advertised Actuator health URLs, and both user-to-issue and project-to-issue Feign lookups. An isolated gateway without a registered downstream returned HTTP 503.
- Frontend lint and the production build passed. Headless Chrome verified registration and duplicate handling, valid and invalid login, owner and assignee routing, creation and assignment, and status persistence after reload.
- Remaining acceptance work includes rules that depend on the original assignment and server-side authorization.

## Implementation notes

- `IssueService` now exposes deletion and documents the numeric issue contract. Existing MySQL enum names still support loading older records.
- `ApiGateway` accepts browser requests from the configured frontend origin and maps missing downstream instances to HTTP 503.
- `frontend/src/pages/Login.jsx` uses the existing login endpoint. The workspace pages, shared components, and `frontend/src/services` load and update gateway data.
- The three database-backed `application.properties` files read credentials from the environment. The project keeps the already configured Spring Boot and Spring Cloud versions.

The existing login response contains a user ID and role. React stores it in tab-scoped session storage and uses it to select the workspace. A client-provided ID or role cannot establish backend identity. Obtain the original authentication and workflow requirements before treating the role checks as API security.

### Baseline findings by feature

| Area | Baseline classification | Finding |
| --- | --- | --- |
| Architecture and framework | COMPLETED | Five independent Maven projects, separate React app, Java 17 target and configured Spring Cloud versions. |
| Signup UI | PARTIALLY COMPLETED | Registration already called the backend and waited for confirmation. Backend and frontend profile validation differed. |
| Login UI | IMPLEMENTED BUT INCORRECT | Submission displayed a success message without calling UserService. |
| Workspace UI | NOT IMPLEMENTED | Dashboard, creation and detail files and the shared workspace components were empty. |
| User API | PARTIALLY COMPLETED | BCrypt, required field checks and user DTOs existed. Confirm optional user administration and exact field rules against the original. |
| Project API | PARTIALLY COMPLETED | Owner validation, dates, CRUD and owner filtering existed. Associated-issue deletion rules were absent. |
| Issue API | IMPLEMENTED BUT INCORRECT | Controller omitted DELETE. Status, priority and type differed from the supplied mappings. |
| Role enforcement | NOT IMPLEMENTED | Login checked credentials and role. APIs accepted record IDs without authenticating the caller. |
| Discovery and Feign | PARTIALLY COMPLETED | Application names, Eureka URL and Feign interfaces were present. Registry startup timing and health reporting needed verification. |
| HTTP and documentation | PARTIALLY COMPLETED | ResponseEntity, exception advice and aggregated Swagger were configured. Some error cases and issue codes lacked accurate documentation. |
| Browser gateway access | NOT IMPLEMENTED | No cross-origin configuration was present. |
| Credentials | IMPLEMENTED BUT INCORRECT | Database credential values were embedded in the three service configurations. |
| Application tests | PARTIALLY COMPLETED | Context startup tests existed. Workflow, mapping and failure-path coverage was missing. |
| Repository handoff | PARTIALLY COMPLETED | Ignore patterns existed. The root README, Git checkout and remote were absent. |

The remaining implementation order depends on the original document. Confirm the field and workflow rules first, then implement API authentication and authorization and enforce project and issue relationship rules. Re-run the integration and browser checks after implementing the remaining requirements.

### Source changes and expected checks

| File or directory | Change | How to check it |
| --- | --- | --- |
| `IssueService/src/main/java/com/deloitte/its/issueservice/controller/IssueController.java` | Connects the existing delete operation to the REST API. | Run the Postman deletion requests. Expect 204 on deletion and 404 on lookup. |
| `IssueService/src/main/java/com/deloitte/its/issueservice/model` and `dto/IssueRequest.java` | Defines the documented numeric issue codes and exposes their labels in OpenAPI. | Create an issue with codes 1, 3 and 2. Expect the same status, priority and type in the response. Check the Issue Service Swagger request schema. |
| `ApiGateway/src/main/java/com/deloitte/its/apigateway` | Adds CORS and translates unavailable upstream routing failures to HTTP 503. | Open the app from the configured frontend origin. With no registered issue instance, GET the gateway issue collection and expect 503. |
| `frontend/src/App.jsx`, `pages`, `components` and `services` | Connects login and workspace forms to the gateway and keeps owner and assignee screens distinct. | Sign in with each role. Expect the owner to see owned projects and the assignee to see assigned issues. Reload after a status change to verify persistence. |
| Client `pom.xml` and `src/main/resources/application.properties` | Adds application health reporting and replaces embedded database credentials with environment configuration for the domain services. | Check that Eureka lists all four clients as UP and that each advertised health URL reports UP. |
