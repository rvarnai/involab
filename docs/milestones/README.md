# Milestones

Milestone plans and reports document the project's staged implementation. Reports are historical records: environment versions, file lists, test counts, and verification outcomes refer to the time each milestone was completed, not necessarily to the current checkout.

References in older documents to a “production build” describe frontend build mode or packaged output, not readiness for production or commercial use.

The Milestone 5 plan/report describe the Maven frontend integration as it existed at that milestone. Milestone 6 replaces its system-`npm` invocation with Maven-managed Node.js/npm; the root README and architecture document describe the current setup.

Milestone 7 adds GitHub Actions, SonarCloud, GHCR, and Render deployment configuration and is recorded as complete. Its report distinguishes local checks from hosted behavior and avoids claiming checks that were not run in the recorded environment.

| Milestone | Plan | Report | Recorded status |
| --- | --- | --- | --- |
| 1 — Spring Boot PDF proof of concept | [Plan](MILESTONE1_PLAN.md) | [Report](MILESTONE1_REPORT.md) | Complete |
| 2 — Calculation engine | [Plan](MILESTONE2_PLAN.md) | [Report](MILESTONE2_REPORT.md) | Complete |
| 3 — External configuration | [Plan](MILESTONE3_PLAN.md) | [Report](MILESTONE3_REPORT.md) | Complete |
| 4 — Invoice PDF generation | [Plan](MILESTONE4_PLAN.md) | [Report](MILESTONE4_REPORT.md) | Complete |
| 5 — React frontend | [Plan](MILESTONE5_PLAN.md) | [Report](MILESTONE5_REPORT.md) | Complete |
| 6 — InvoLab identity, footer metadata, build portability, and documentation | [Plan](MILESTONE6_PLAN.md) | [Report](MILESTONE6_REPORT.md) | Complete |
| 7 — GitHub Actions CI/CD and synthetic Render demo | [Plan](MILESTONE7_PLAN.md) | [Report](MILESTONE7_REPORT.md) | Complete |

See the [roadmap](../ROADMAP.md) for current project status and remaining verification.

## Future report template

Use [REPORT_TEMPLATE.md](REPORT_TEMPLATE.md) for future milestone completion reports. Preserve the original meaning of older reports; do not retroactively rewrite their results to match today's repository.
