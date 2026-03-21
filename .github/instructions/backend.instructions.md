---
applyTo: "src/main/java/**/*.java,src/main/resources/application.properties,pom.xml"
---

When editing backend or Maven files in this repository:

- Keep REST interface definitions, implementations, model classes, and utility classes separated by responsibility.
- Preserve Quarkus REST and OpenAPI conventions already used in the project.
- If API structure or serialization behavior changes, keep tests and OpenAPI documentation aligned in the same change.
- Avoid introducing environment-specific configuration values directly into source code or default properties.
