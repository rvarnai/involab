# ADR 0005: Package the frontend with the Spring Boot application

- Status: Accepted
- Date: 2026-11-17

## Context

Milestone 5 introduces a React + TypeScript frontend and documents that Maven builds it and packages its output into the Spring Boot executable JAR. Vite serves the frontend during development and proxies API requests to Spring Boot. The Milestone 5 report describes the frontend build integration.

Evidence: [Milestone 5 report](../../milestones/MILESTONE5_REPORT.md)

## Decision

Serve the built frontend and API from the same Spring Boot application in the packaged local application. Keep Vite as the separate development server with an API proxy.

## Consequences

- The packaged application has one executable artifact for the frontend and backend.
- Development retains Vite's frontend workflow while using the Spring Boot API.
- Building the application requires the frontend toolchain.
- Running the packaged JAR does not require Node.js or npm.
