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
npm test -- --coverage   # Vitest; `src/api` + `src/auth` (not type-only files); 95% lines
npm run lint     # oxlint
```

Stay typeahead is covered by `staySuggestions` / `originStore` unit tests and
`OriginPicker` (pick a named hotel, change it, Enter does not submit Build trip).
Those city helpers are not in the coverage gate. `GET /api/stays` in tests
returns the seeded hotel list with Nominatim off.

There is no Playwright suite in this repo (P1 already has a Playwright
main-path; oxlint here is the accepted lint, same as the teacher allowed
Playwright in place of Cypress).

## CI

GitHub Actions (`.github/workflows/ci.yml`) runs `./mvnw -B verify`,
`npm ci && npm test -- --coverage && npm run lint && npm run build`, then builds both
images. A push to `main` publishes them to GHCR.

The root `Jenkinsfile` is the local-Jenkins path: `./mvnw test`, frontend
`npm test -- --coverage`, lint, `npm run build`, then `docker build` for the
API and the nginx UI. It does not run Testcontainers (`verify`) and does
not publish to GHCR.
