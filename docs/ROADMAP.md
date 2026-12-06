# Roadmap and project status

This roadmap reflects repository evidence at the time of inspection. Completed milestones are supported by their reports and current source. No active milestone plan or `.github/workflows/` directory was found. Candidate work is not a commitment or delivery schedule.

## Completed

- **Milestones 1–6:** documented as complete in [milestone reports](milestones/README.md).
- Local Spring Boot API and React + TypeScript frontend, with Vite development proxy.
- Shared Java calculation path for preview and PDF generation.
- German A4 PDF rendering through Thymeleaf and OpenHTMLtoPDF with bundled Noto Sans fonts.
- External validated local business configuration; synthetic values in tests and tracked examples.
- Maven lifecycle integration for frontend build/tests and executable JAR packaging.
- InvoLab project identity, footer build metadata, Maven-managed Node/npm, and documentation structure.
- Frontend and backend automated tests.

## Work in progress

No active implementation milestone is identified in the repository. Milestone 6 records the current identity, footer metadata, and documentation work as complete.

## Candidate improvements (not committed)

- Decide whether to add a GitHub Actions workflow for the existing build and test commands.
- Maintain and expand the forward-looking ADR record as significant architectural decisions arise.
- Review documentation periodically against future implementation changes.

These items are candidates for maintainer discussion only. There are no recorded priorities, owners, or target dates.

## Out of scope in the current project

The current requirements exclude:

- Database-backed persistence or invoice history.
- Authentication, user management, or multi-user access.
- Cloud hosting, remote operation, or an automated deployment/release pipeline.
- Production/commercial use of the application without a separate security, privacy, operational, and legal review.

Changing these boundaries requires an explicit requirements and architecture update; they are not implied roadmap commitments.
