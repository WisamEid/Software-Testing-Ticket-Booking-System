# Software Testing Semester Project - Ticket Booking System

This repository contains the implementation and testing work for the Ticket Booking System semester project in Software Testing (2010031410).

The project covers the required Milestone 1 and Milestone 2 functionality. It uses Java 17, Maven, JUnit 5, Mockito, and JaCoCo, and follows test-driven development practices where applicable.

## Quick Start

### Requirements

- Java Development Kit (JDK) 17 or later
- Apache Maven 3.9 or later
- Git

Verify the installed tools:

    java -version
    mvn -version
    git --version

### Build and Test

Run the complete test suite:

    mvn clean test

The latest verified test run completed successfully with 38 tests, 0 failures, and 0 errors.

### Generate the JaCoCo Coverage Report

Run:

    mvn clean test jacoco:report

The generated HTML report is available at:

    target/site/jacoco/index.html

## Project Structure

- Production code: src/main/java/edu/course/booking/
- Test code: src/test/java/edu/course/booking/
- Documentation and report templates: docs/templates/
- Student guides: docs/guides/
- Helper scripts: scripts/

## System Functionality

### Milestone 1: Ticket Booking

The booking workflow uses constructor-based dependency injection for the following interfaces:

- IPaymentGateway
- INotificationService
- IEventRepository

The booking manager supports:

- Successful booking processing.
- Validation of booking requests before dependency interactions.
- Rejection of bookings for sold-out events.
- Handling unsuccessful payment outcomes.
- Saving bookings and sending confirmation notifications after successful payment.

### Milestone 2: Customer Discounts

The system introduces three customer types:

- NEW
- REGULAR
- PREMIUM

The DiscountCalculator calculates discounts using the following rules:

- Base discount: 5%.
- Newsletter subscription: an additional 2%.
- Regular customer: an additional 3%.
- Premium customer: an additional 5%.
- Loyalty discount: an additional 5% for customers with at least 10 orders in the last year.
- Maximum discount: 15%.

Invalid discount inputs are rejected. A new customer with 10 or more orders is treated as an infeasible input combination.

The final booking amount is calculated using integer arithmetic:

    subtotalInCents = ticketQuantity * pricePerTicketInCents
    discountInCents = subtotalInCents * discountPercentage / 100
    finalAmountInCents = subtotalInCents - discountInCents

Integer division truncates the discount amount to whole cents.

## Testing Strategy

The project uses JUnit 5 and Mockito to verify system behavior and interactions with dependencies.

Testing includes:

- Successful booking scenarios.
- Invalid booking request validation.
- Sold-out event rejection.
- Failed payment outcomes.
- Discount calculation and validation.
- Discount boundary conditions and maximum discount.
- Integer truncation of discount calculations.
- Pair-wise testing of customer type, order count category, and newsletter subscription.

The pair-wise test uses six feasible scenarios to cover the feasible pairs across the three input factors. The infeasible combination of NEW customers with 10 or more orders is excluded.

### Development Workflow

The project uses the following development practices:

1. Review the project specification before implementing requirements.
2. Write a focused test before implementing the corresponding production behavior.
3. Run the test and verify the expected failure (Red).
4. Implement the minimum production code needed to pass the test (Green).
5. Perform meaningful structural improvements without changing behavior (Refactor).
6. Run the test suite after each stage.
7. Commit each verified TDD stage separately.
8. Run mvn clean test before pushing changes.
9. Maintain the team contribution matrix and AI use log throughout development.

Not every regression test represents a complete Red-Green-Refactor cycle. The report identifies the actual commit evidence for the verified TDD cycles.

## Project Scope

The implementation is limited to the requirements of the Ticket Booking System project specification.

The project does not introduce:

- A graphical user interface.
- A database.
- A REST API.
- An authentication system.
- Real external service integrations.

## Repository Note (Milestone 1 -> Milestone 2)

This repository is a clean rebuild used for the Milestone 1 and Milestone 2 submission. It was created to provide a transparent Git history for the implementation and testing work.

The previous Milestone 1 repository is available at:

https://github.com/WisamEid/Software-Testing-Project

The previous repository's Git history has not been altered, copied, or represented as the history of this repository. All commit evidence presented for this submission refers to commits actually created in this repository.

This repository is therefore not a continuation of the previous repository's Git history.

## Important Notes

- Do not commit passwords, access tokens, credentials, private data, or generated build output.
- All group members must make meaningful contributions using their own Git identities and GitHub accounts.
- AI-assisted work must be reviewed, verified, and disclosed in the AI Use Log and the report appendix as required.
- The final submitted commit hash must correspond to the exact repository state being submitted.
- The repository history and contribution evidence must reflect actual work performed by the team.