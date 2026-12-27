# AI Usage and Development Notes

This document summarizes how AI assisted with this project during the
development conversation and records the problems encountered and their
resolutions.

## How AI was used in the development workflow

AI acted as a development assistant. It inspected the project structure and
configuration, explained how the Spring Boot backend, React frontend, and
PostgreSQL database are run together, updated documentation and project
configuration, and helped diagnose Git and deployment questions.

The workflow was:

1. Inspect the Gradle, frontend, and Docker Compose setup.
2. Build and start the application locally, then verify its login page responds.
3. Explain customer-sharing options and configure the Git remote workflow.
4. Remove the old product name from project files and update database and
   session identifiers.
5. Update the README and run the available build, test, and configuration
   checks.

AI assistance did not replace developer review. Changes were made in the
working tree, and validation commands were run before reporting them complete.

## AI in the running application

The application itself does not currently use AI. A search of the source and
dependency manifests found no AI provider SDKs, model calls, or AI-specific
features. Candidate management, authentication, and persistence are implemented
with React, Spring Boot, JWT, and PostgreSQL. AI was used as a development aid,
not to process candidate data or make hiring decisions at runtime.

## Problems encountered and resolutions

| Problem | Resolution and current outcome |
| --- | --- |
| Unclear how to run the project as one executable application | Identified the Docker Compose setup, which starts PostgreSQL and the Spring Boot app with the built React frontend. The local login route returned HTTP 200. |
| A local `localhost` address could not be shared with a customer | Clarified that `localhost` is only reachable on the developer's machine. Recommended deploying to a customer-accessible host or providing Docker Compose for customer-managed infrastructure. No public deployment was performed. |
| GitHub had an existing `main`, while the local project was on `master` with separate history | Added the GitHub remote, fetched its history, and integrated it with a separate `import-candidate-app` branch using `--allow-unrelated-histories`. The branch now tracks `origin/import-candidate-app`; no force-push was used. |
| `src refspec main does not match any` appeared when pushing | The local branch was not named `main`. The correct push target is the current branch: `git push -u origin import-candidate-app`. The branch is now present on the remote; a pull request into `main` has not been created. |
| Old product/database naming remained in files | Updated the visible titles, PostgreSQL database name and connection settings, Docker volume name, and browser token key to generic candidate-management names. A project-wide file search found no remaining old-name references. |
| Database rename could affect existing local data | A fresh database was accepted. Compose now uses a new volume; the prior volume was not migrated or deleted. The changed browser token key requires users to sign in again. |
| Running Spring Boot separately required a database password | Added the required `DB_PASSWORD` environment-variable setup to the local-run instructions in the README. |

## Validation completed

- `docker compose config` succeeded.
- `.\gradlew.bat test` succeeded.
- `npm run build` succeeded in the frontend.
- `http://localhost:8080/login` returned HTTP 200 during the local startup check.

## Current follow-up

The `import-candidate-app` branch is pushed and tracks its remote branch. Create a
pull request if the changes should be merged into GitHub's `main` branch. The
latest README update and this document may still need to be committed and pushed.
