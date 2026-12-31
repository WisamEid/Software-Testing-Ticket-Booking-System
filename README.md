# Software Testing Semester Project - Ticket Booking System

This repository contains the implementation and testing work for the Ticket Booking System semester project in Software Testing (2010031410).

The project follows a test-driven development (TDD) workflow and documents the implementation and verification of the required Milestone 1 and Milestone 2 functionality.

## Quick Start

### Requirements

- Java Development Kit (JDK) 17 or later
- Apache Maven 3.9 or later
- Git

Verify the installed tools:

```bash
java -version
mvn -version
git --version
```

### Build and Test

Run the complete test suite:

```bash
mvn clean test
```

The expected result is `BUILD SUCCESS`.

### Generate the JaCoCo Coverage Report

Run:

```bash
mvn clean test jacoco:report
```

The generated HTML report is available at:

```text
target/site/jacoco/index.html
```

## Project Structure

- Production code: `src/main/java/edu/course/booking/`
- Test code: `src/test/java/edu/course/booking/`
- Documentation and report templates: `docs/templates/`
- Student guides: `docs/guides/`
- Helper scripts: `scripts/`

## Development Workflow

The project uses the following development practices:

1. Review the project specification before implementing requirements.
2. Write a focused test before implementing the corresponding production behavior.
3. Run the test and verify the expected failure (Red).
4. Implement the minimum production code needed to pass the test (Green).
5. Perform meaningful structural improvements without changing behavior (Refactor).
6. Run the test suite after each stage.
7. Commit each verified TDD stage separately.
8. Run `mvn clean test` before pushing changes.
9. Maintain the team contribution matrix and AI use log throughout development.

## Project Scope

The implementation is limited to the requirements of the Ticket Booking System project specification.

The project does not introduce a graphical user interface, database, REST API, authentication system, or real external service integrations.

## Repository Note (Milestone 1 -> Milestone 2)

This repository is a clean rebuild for the completed Milestone 1 and Milestone 2 submission. It was created to provide a transparent Git history for the required test-driven development workflow, including genuine Red -> Green -> Refactor commit cycles and the implementation of the Milestone 1 feedback.

The previous Milestone 1 repository is available at:

https://github.com/WisamEid/Software-Testing-Project

The previous repository's Git history has not been altered, copied, or represented as the history of this repository. All commit evidence presented for this submission refers to commits actually created in this clean rebuild.

## Important Notes

- Do not commit passwords, access tokens, credentials, private data, or generated build output.
- All group members must make meaningful contributions using their own Git identities and GitHub accounts.
- AI-assisted work must be reviewed, verified, and disclosed in the AI Use Log and the report appendix as required.
- The final submitted commit hash must correspond to the exact repository state being submitted.
- The repository history and contribution evidence must reflect actual work performed by the team.