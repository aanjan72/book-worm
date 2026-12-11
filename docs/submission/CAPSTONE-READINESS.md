# Capstone readiness

The instruction deck asks for an implemented Book Worm backend, PostgreSQL, OpenAPI, an Agentic IDE workflow, ICA-generated test cases, local readiness (cloud deployment is optional), a personal GitHub PR with manager access, and a recorded walkthrough. AWS Kiro is explicitly accepted in place of IBM Bob. This checklist distinguishes files present in this folder from work that requires a live run or the learner's accounts.

| Requirement | Current state | Evidence or next action |
|---|---|---|
| Requirements, domain model, data model, API design | Present | `docs/requirements`, `docs/domain-model`, `docs/database`, `docs/api` |
| React storefront | Implemented in source | `frontend/src/pages`; includes home, catalog, book details, cart, checkout, payment, orders and wishlist |
| Spring Boot REST backend | Implemented in source | `backend/src/main/java/com/bookworm` |
| PostgreSQL and seed data | Implemented in source | Seven Flyway migrations under `backend/src/main/resources/db/migration` |
| OpenAPI | Runtime generation configured | Start backend and export `/api-docs` using `scripts/export-openapi.ps1`; inspect the resulting spec before sharing |
| Docker local stack | Configured | `docker compose up --build`; must be run on a machine with Docker to confirm runtime readiness |
| GitHub Actions | Added | `.github/workflows/ci.yml`; first hosted run still needs to be observed |
| ICA-generated test cases | Pending | Use `docs/testing/ICA-TEST-GENERATION-PROMPT.md` in ICA Agent, review its output, then add/run the accepted tests |
| Full journey and API verification | Pending | Follow `docs/testing/07-TEST-STRATEGY.md` against a running PostgreSQL stack and record results |
| Kiro development evidence | Learner action | Preserve actual specs, prompts, generated diffs, review notes and fixes from the Kiro session; do not claim activities that were not performed |
| Personal GitHub repository and PR | Pending | Initialize/use your personal remote, push a feature branch, open a PR and grant your manager access |
| Video and manager review | Pending | Use `docs/submission/MANAGER-REVIEW-VIDEO.md`, record it, submit it in Your Learning |
| Mark activity complete / claim T40 | Pending | Complete after the project and required video submission are ready |
| Cloud deployment | Optional | Only pursue if an AWS environment is available; local readiness is the stated baseline |

## Known implementation caveat

Book details now fetch review pages from the review API. Payment is explicitly simulated and does not charge a card. Before presenting the build as ready, run the complete local journey, inspect migration and seeded account behavior, run generated ICA tests, and resolve any runtime issues discovered. The working tree was not originally a Git checkout, so no remote, commit history, PR, or manager access exists yet.
