# AI Usage and Development Notes

This document summarizes how AI assisted with this project during the
development sessions and records the problems encountered and their resolutions.
It was refreshed by reviewing the local development-session history, including
the setup, implementation, Docker, authentication, UI, data-volume, editing,
performance, and Git phases.

## Session history and scope

The session history for this workspace contains 15 earlier project sessions
before this documentation review, plus the current session. The sessions cover
both implementation work and follow-up debugging. A separate React Reset
practice conversation outside this project directory was intentionally excluded
because it did not change the Candidate project.

The project history shows AI assistance across:

- Creating the initial Spring Boot structure and fixing Gradle startup.
- Defining the candidate CRUD requirements and adding a React frontend.
- Connecting Spring Data JPA to PostgreSQL and adding Docker Compose.
- Splitting React code into pages and API modules.
- Implementing JWT login/register/logout and server-side session validation.
- Adding Docker single-port delivery with the React build served by Spring.
- Building the candidate table, modals, search UI, pagination, and loading states.
- Seeding and testing one million dummy candidates.
- Optimizing the large-list experience and partial candidate updates.
- Adding candidate fields and a field-extension workflow.
- Renaming the product, preparing Git remotes, and updating documentation.

## How AI was used in the development workflow

AI acted as a development assistant. It inspected the project structure and
configuration, explained how the Spring Boot backend, React frontend, and
PostgreSQL database are run together, updated documentation and project
configuration, and helped diagnose Git and deployment questions.

AI assistance did not replace developer review. Changes were made in the
working tree, and validation commands were run before reporting them complete.

## Development chronology

### 1. Spring Boot and candidate CRUD

The first sessions established the Gradle project, corrected the Spring
application entry point, and introduced the `CandidateController`. Candidate
requirements were expanded from ID and name fields to create, view, update, and
delete operations. PostgreSQL/JPA support was added with a repository layer,
and a Dockerfile and Compose configuration were introduced for repeatable setup.

### 2. React structure and authentication

The React frontend was initialized under `Candidate/frontend` and the UI was
separated from `App.jsx` into pages and API modules. Login/register routes,
candidate add/edit/detail modals, protected navigation, and sign-out behavior
were implemented. JWT authentication was added with controller/service/repository
layers, and every protected API request was changed to validate both the token
and an active server-side session.

### 3. Deployment and session behavior

AI helped determine that `localhost` was machine-local and diagnose Docker,
Compose, database, and 502-style startup problems. Spring was configured to
serve the built React application on the same port, with frontend route
forwarding for `/login`, `/register`, `/dashboard`, and `/candidates`. The
Docker setup was made the default full-stack run path. Session validation was
tested so removing or expiring the browser session key resulted in sign-out and
protected API calls could no longer perform edits or deletes.

### 4. Large candidate data and UI refinement

The project received a million-candidate seed script and pagination support.
The candidate list was refined into a compact table with:

- Candidate ID, candidate name, status, email, location, phone, and actions.
- A collapsible multi-column search interface.
- A details popup instead of an expanded inline row.
- A loading state while large result sets are fetched.
- Page controls with an ellipsis pattern rather than an oversized page selector.
- Editable candidate fields that update only changed columns.
- `PATCH` support that leaves omitted fields unchanged and allows explicit
  nullable-field updates.

The seed script and field-extension workflow were kept separate from normal
runtime configuration. The project also added a dedicated field/column design
skill that requires design approval before implementation.

### 5. Candidate fields and Git readiness

The data model was extended beyond first name and last name to fields including
email, phone, location, status, title, experience, salary, resume URL, and
notes. Database scripts and JPA entities were updated to match. Sessions then
focused on removing the old RecruitCRM naming, checking for remaining
references, preparing branches, updating the README, and adding this history
document for Git publication.

## AI in the running application

The application itself does not currently use AI. A search of the source and
dependency manifests found no AI provider SDKs, model calls, or AI-specific
features. Candidate management, authentication, and persistence are implemented
with React, Spring Boot, JWT, and PostgreSQL. AI was used as a development aid,
not to process candidate data or make hiring decisions at runtime.

## Problems encountered and resolutions

| Problem | Resolution and current outcome |
| --- | --- |
| `bootRun` was missing or the Spring Gradle setup was incomplete | Added the Spring Boot and dependency-management plugins, selected a Java-compatible Spring Boot version, restored `ProjApplication`, and verified the Gradle boot task. |
| Docker Desktop or PostgreSQL configuration was not available | Diagnosed Docker daemon, Compose configuration, and database-startup issues. Documented the required database password and the PostgreSQL connection variables. |
| Unclear how to run the project as one executable application | Identified the Docker Compose setup, which starts PostgreSQL and the Spring Boot app with the built React frontend. The local login route returned HTTP 200. |
| A local `localhost` address could not be shared with a customer | Clarified that `localhost` is only reachable on the developer's machine. Recommended deploying to a customer-accessible host or providing Docker Compose for customer-managed infrastructure. No public deployment was performed. |
| React routes were not visible or behaved incorrectly | Moved route and page logic out of `App.jsx`, added `/login`, `/register`, `/dashboard`, and `/candidates` handling, and provided an SPA forward configuration for Spring. |
| React and Spring Boot required separate development ports | Kept Vite and Spring for separate-development hot reload, and added a Docker multi-stage build that serves the React bundle and REST API together on port 8080. |
| Docker rebuilds did not appear to update the UI | Explained and tested the multi-stage frontend build and Docker cache behavior. A no-cache rebuild was documented as the appropriate way to force a fresh UI bundle. |
| GitHub had an existing `main`, while the local project was on `master` with separate history | Added the GitHub remote, fetched its history, and integrated it with a separate `import-candidate-app` branch using `--allow-unrelated-histories`. The branch now tracks `origin/import-candidate-app`; no force-push was used. |
| `src refspec main does not match any` appeared when pushing | The local branch was not named `main`. The correct push target is the current branch: `git push -u origin import-candidate-app`. The branch is now present on the remote; a pull request into `main` has not been created. |
| Old product/database naming remained in files | Updated the visible titles, PostgreSQL database name and connection settings, Docker volume name, and browser token key to generic candidate-management names. A project-wide file search found no remaining old-name references. |
| Database rename could affect existing local data | A fresh database was accepted. Compose now uses a new volume; the prior volume was not migrated or deleted. The changed browser token key requires users to sign in again. |
| Running Spring Boot separately required a database password | Added the required `DB_PASSWORD` environment-variable setup to the local-run instructions in the README. |

## Validation completed

- `docker compose config` succeeded.
- `.\gradlew.bat test` succeeded.
- `npm run build` succeeded in the frontend.
- Frontend lint/build validation was run during the UI iterations.
- Authentication, JWT, session-cache, security, and candidate-controller tests
  were added or exercised for login, logout, protected requests, and candidate operations.
- The Docker application was rebuilt and checked with PostgreSQL and the React UI
  on port 8080.
- The login route and seeded candidate UI were checked through the live app.
- A million-candidate seed script was used to exercise table loading and pagination.
- Git file searches were used to check removal of old product naming.
- `http://localhost:8080/login` returned HTTP 200 during the local startup check.

## Current follow-up

The `import-candidate-app` branch is pushed and tracks its remote branch. Create a
pull request if the changes should be merged into GitHub's `main` branch. The
latest README update and this document may still need to be committed and
pushed. The session store is a separate source of development history; it does
not itself change application behavior or deployment configuration.
