# GitHub Copilot Instructions

Follow these repository instructions when working in this project.

## General guidance

- Keep changes focused and consistent with the current Quarkus REST + OpenAPI sample application.
- Write new or updated repository instructions, comments, and documentation in English.
- Avoid local absolute paths, machine-specific assumptions, and committed secrets.
- Preserve consistency between REST resources, generated OpenAPI output, and documented API behavior.
- Prefer small, reviewable changes over broad refactors.

## Project context

- Main application code lives under `src/main/java/io/github/yuokada/sample/api/`.
- Runtime configuration is primarily defined in `src/main/resources/application.properties`.
- The OpenAPI contract used by the repository lives in `openapi-definition/openapi.yaml`.
- Build and test behavior are managed with Maven Wrapper and `pom.xml`.

## Validation

- Prefer `./mvnw test` for behavior changes.
- Prefer `./mvnw package` when packaging or generated OpenAPI behavior may be affected.
- Clearly distinguish between checks you ran and checks you did not run.
