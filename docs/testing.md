# Testing

## Backend

From `backend/`:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
./mvnw test      # unit tests, no Docker
./mvnw verify    # unit tests plus *IT against Testcontainers MySQL
```

Checkstyle runs on `validate` (`backend/checkstyle.xml`). JaCoCo writes
`backend/target/site/jacoco` and fails the build if line coverage on
`plan.solver`, `notification.impact`, and `TemplateAlertCopyWriter` is
below 95%. That gate is unit-test coverage of the pure rules, not of
every Spring controller. Controllers are covered by the `*IT` classes.
Tests never call live Overpass or Nominatim.

Colima socket variables: [configuration.md](configuration.md).

## Frontend

From `frontend/`:

```bash
npm test         # Vitest + Testing Library
npm run lint     # oxlint
```

Stay typeahead is covered by `staySuggestions` / `originStore` unit tests and
`OriginPicker` (pick a stay, change it, Enter does not submit Build trip).
Hotel lookup against live Nominatim is not part of the suite.

There is no Playwright suite in this repo (P1 already has a Playwright
main-path; oxlint here is the accepted lint, same as the teacher allowed
Playwright in place of Cypress).

## CI

GitHub Actions (`.github/workflows/ci.yml`) runs `./mvnw -B verify` and
`npm ci && npm test && npm run lint`.

The root `Jenkinsfile` is the local-Jenkins path: `./mvnw test`, the same
frontend commands, then `docker build`. It does not run Testcontainers
(`verify`) so a laptop agent without Colima still completes.
