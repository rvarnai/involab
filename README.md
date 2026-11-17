# Invoice Generator PDF Proof of Concept

This milestone is a local technical proof of concept for rendering a small German invoice-like document to PDF. It uses Java 25, Spring Boot, Thymeleaf, and OpenHTMLtoPDF. It does not implement the final invoice or business calculations.

## Prerequisites

- JDK 25
- Maven 3.6.3 or newer

Check the active Java and Maven installations with:

```bash
java -version
mvn -version
```

## Build and Run

Run the automated tests:

```bash
mvn test
```

Start the local application:

```bash
mvn spring-boot:run
```

Spring Boot listens only on `127.0.0.1:8080`. In another terminal, download the proof PDF:

```bash
curl --fail --output invoice-poc.pdf http://127.0.0.1:8080/api/proof/invoice.pdf
```

Create the executable Spring Boot JAR:

```bash
mvn package
```

The application uses fonts bundled as classpath resources, so PDF generation does not depend on system-installed fonts or internet access. The Noto Sans font files are distributed under the SIL Open Font License 1.1; see [OFL.txt](src/main/resources/fonts/OFL.txt) for attribution and license text.
