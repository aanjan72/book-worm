# OpenAPI generation

The Springdoc dependencies and API annotations expose the specification from a running backend. Start the backend with a reachable PostgreSQL database, then export the actual contract from the repository root:

```powershell
.\scripts\export-openapi.ps1
```

This writes `docs/api/openapi.json` from `http://localhost:8080/api-docs`. To use another running instance:

```powershell
.\scripts\export-openapi.ps1 -ApiDocsUrl "http://localhost:8080/api-docs" -OutputPath "docs/api/openapi.json"
```

Review the exported document against `05-API-DESIGN.md` before committing it. The export is intentionally generated from the current application annotations, rather than a separately maintained hand-written contract. Swagger UI is available at `/swagger-ui.html`.
