# Milestone 1: Spring Boot PDF Generation Proof of Concept

## Objective and Scope

Build a minimal Java 25/Spring Boot Maven application that renders a simple German invoice-like HTML page with Thymeleaf and converts it to a downloadable A4 portrait PDF with OpenHTMLtoPDF. Bundle Noto Sans regular and bold font files locally. Bind the server to `127.0.0.1` and verify the endpoint with automated tests.

This milestone is a renderer proof of concept only. It does not implement React, business invoice calculations, configuration for real company details, the final invoice template, persistence, authentication, or Docker. The agreed business rules in `../REQUIREMENTS.md` remain unchanged.

## Proposed Implementation

1. **Create a standard Maven project.** Add a Java 25 compiler target and a Spring Boot parent/plugin version that explicitly supports Java 25. The implementation uses Spring Boot 4.1.2 and package `com.invoicegenerator`.
2. **Add only required dependencies.** Use Spring Boot Web, Spring Boot Thymeleaf, OpenHTMLtoPDF’s PDFBox renderer, and Spring Boot Test. Add no database, frontend, or unrelated infrastructure dependencies.
3. **Create the application and local server setting.** Add the `@SpringBootApplication` entry point and configure `server.address=127.0.0.1`.
4. **Add the proof document.** Create a Thymeleaf page with A4 portrait print CSS, local Noto Sans regular/bold fonts, the heading `Rechnung`, and clearly labeled sample invoice number/date. Keep the CSS within OpenHTMLtoPDF’s supported subset and use no remote resources.
5. **Add PDF generation and endpoint.** A small service renders the Thymeleaf template and converts it to PDF bytes. A REST endpoint returns those bytes with `application/pdf` and an attachment filename such as `invoice-poc.pdf`.
6. **Add automated verification.** Test that the Spring context starts and use a real local HTTP test server on a random port to request the endpoint. Assert HTTP 200, PDF media type, a non-empty body, and parseable PDF content with one A4 portrait page and the expected sample text.
7. **Document developer commands.** Update `../../README.md` with JDK 25 and Maven prerequisites, `mvn test`, `mvn spring-boot:run`, `mvn package`, and a local `curl` download example.
8. **Run the requested checks after implementation.** Run the complete Maven test suite and package build with Java 25; report exact results and any compatibility issue.

## Suggested Minimal Structure

```text
pom.xml
src/main/java/com/invoicegenerator/
  InvoiceGeneratorApplication.java
  pdf/PdfProofController.java
  pdf/PdfProofService.java
src/main/resources/
  application.yml
  templates/invoice-proof.html
  fonts/NotoSans-Regular.ttf
  fonts/NotoSans-Bold.ttf
  fonts/OFL.txt
src/test/java/com/invoicegenerator/pdf/
  PdfProofEndpointTest.java
README.md
```

Keep rendering in one focused service; avoid introducing an invoice domain model or calculation layer in this milestone.

## Dependency and Compatibility Risks

- **Spring Boot and Java 25:** Spring Boot 4.1.2's official system requirements include Java 25 (the supported range is Java 17 through 27) and Maven 3.6.3 or later. The project compiled, tested, and packaged with Java 25. [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html)
- **OpenHTMLtoPDF and Java 25:** the project describes itself as requiring Java 8 or later but lists OpenJDK 8, 11, and 17 early access as tested versions. Its documentation does not establish Java 25 test coverage. The integration tests and packaged-JAR endpoint check succeeded on Java 25, which validates this proof of concept with the pinned library version. [OpenHTMLtoPDF README](https://github.com/danfickle/openhtmltopdf)
- **HTML/CSS support:** OpenHTMLtoPDF is not a browser and does not run JavaScript or support all modern layout features. Keep the proof page deliberately simple and confirm A4 sizing, font embedding, and text output from the generated PDF.
- **Local fonts and licensing:** bundle regular and bold Noto Sans font files as resources, register them explicitly with the renderer, and retain the font license/attribution alongside the assets.

## Completion Status

The user approved this plan and Milestone 1 is implemented. Verification on Java 25 completed successfully:

- `mvn test`: 2 tests, 0 failures, 0 errors, 0 skipped.
- `mvn package`: success; executable JAR created.
- Packaged-JAR endpoint check: HTTP 200 and valid A4 portrait PDF; regular and bold Noto Sans are embedded; German umlauts, `ß`, and `€` extract correctly.

PDFBox is included as a runtime dependency because OpenHTMLtoPDF's PDFBox renderer requires it when the packaged application runs. React and business invoice behavior remain out of scope for this milestone.
