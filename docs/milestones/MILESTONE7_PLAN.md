# Milestone 7: GitHub Actions CI/CD and Synthetic Render Demo

## Objective and Context

Add hosted verification and a tagged delivery workflow while preserving InvoLab's local-first behavior. CI must run the same Maven-managed frontend and backend checks as local builds, publish release containers, and deploy only a synthetic-data demo. The application remains unauthenticated and is not approved for real business or banking data in a remote environment.

## Scope

- Run Maven verification on pushes and pull requests targeting `main`; run SonarCloud analysis when repository secrets are available, skipping fork pull requests.
- Add Maven JaCoCo coverage output and SonarCloud project metadata.
- Automate manual release preparation, tagged Docker image publication to GHCR, GitHub Release creation, Render deploy-hook invocation, and next-development-version preparation.
- Make next-version preparation safe to rerun and serialize concurrent release workflow runs.
- Configure the container to load `application-local.yml` from Render's `/etc/secrets/` directory without copying the file into the image.
- Keep local binding on `127.0.0.1` by default while supporting a Render-provided host and port.
- Document GitHub secrets, Render configuration, synthetic-only remote use, and current verification limits.

## Out of Scope

- Authentication, authorization, real business/banking data in a public deployment, or production readiness.
- Changing GitHub's behavior for PR workflows created with `GITHUB_TOKEN`; generated PRs are verified in the creating workflow during this milestone.
- Claiming SonarCloud or Render succeeded before a hosted run confirms maintainer-side setup.

## Implementation and Verification

The implementation adds or updates `.github` workflows, Dependabot, Maven/Sonar configuration, Docker runtime configuration, and project documentation. Local checks should include `./mvnw --batch-mode --no-transfer-progress clean verify`, workflow syntax/whitespace checks, and Docker image validation where Docker is available.

Hosted verification is separate: the SonarCloud project and `SONAR_TOKEN`, GitHub Actions PR-creation setting, GHCR package permissions, Render image service, `RENDER_DEPLOY_HOOK_URL`, synthetic Render secret file, host binding, and assigned port must be configured outside the repository and confirmed by actual workflow/deployment runs.

## Completion Status

The milestone is complete. `MILESTONE7_REPORT.md` records implementation and verification details; no real configuration is used remotely.
