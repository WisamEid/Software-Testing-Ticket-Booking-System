# Software Testing Semester Project Report

## Cover Information

**Course:** Software Testing (2010031410)

**Project:** Ticket Booking System

**Milestones:** 1 and 2

**Group Number:** N/A (No group number assigned)

**Team Members:**

1. Wisam Imad Eid - 2435922 - GitHub: WisamEid
2. Mohammad Bassam Ghanayem - 2431523 - GitHub: moh2006ghanayem
3. Bilal Najeh Harb - 2434077 - GitHub: Belal-harb

**Repository URL:**

https://github.com/WisamEid/Software-Testing-Ticket-Booking-System

**Final Commit Hash:** To be recorded after the final report and submission documentation are committed.

---

## 1. System and Test Scope

### 1.1 System Overview

The Ticket Booking System is a Java-based application designed to demonstrate software testing principles through a small booking workflow. The system validates booking requests, checks event availability, calculates customer discounts, processes payments through an injected payment gateway, saves successful bookings, and sends booking confirmations through an injected notification service.

The implementation separates the booking workflow from its external dependencies using interfaces. This structure allows the main booking logic to be tested independently with controlled test doubles.

### 1.2 Implemented Scope

The implemented functionality includes:

- Validation of booking requests, including customer and event identifiers, ticket quantity, and ticket price.
- Rejection of bookings for sold-out events.
- Payment processing and handling of unsuccessful payment outcomes.
- Saving successful bookings and sending confirmation notifications.
- Customer discount calculation based on customer type, newsletter subscription, and the number of orders during the previous year.
- Integration of the calculated discount into the final payment amount.
- Unit testing using JUnit 5 and Mockito.
- Pair-wise testing of feasible discount input combinations.

### 1.3 Testing Scope and Exclusions

The project focuses on unit-level verification of the booking and discount logic. JUnit 5 is used to execute tests, while Mockito is used to isolate the booking workflow from its injected dependencies.

The project intentionally excludes graphical user interfaces, databases, REST APIs, authentication, external service integrations, deployment, and containerization. Performance, security, and mutation testing are also outside the implemented scope.

### 1.4 Repository History Note

The repository used for this submission is a clean rebuild and is not a continuation of the previous Milestone 1 repository history. The official project specification calls for using one GitHub repository across both milestones. Therefore, using a separate repository is a deviation from that repository-continuity requirement.

The previous Milestone 1 repository remains unchanged:

https://github.com/WisamEid/Software-Testing-Project

All commit references presented in this report refer to actual commits in the repository identified above. The report distinguishes the completed Red-Green-Refactor cycles from regression-testing work that did not have a separate Green commit.

---

## 2. Milestone 1: Design and Testability

### 2.1 Design Overview

The booking workflow is organized around the `BookingManager` class, which coordinates request validation, event availability checking, payment processing, booking persistence, and confirmation notification.

The design defines separate interfaces for the main dependencies:

- `IPaymentGateway` handles payment processing.
- `INotificationService` sends booking confirmation notifications.
- `IEventRepository` checks event availability and saves bookings.

The booking request and result are represented by the `BookingRequest` and `BookingResult` records. In Milestone 2, the design was extended with the `CustomerType` enumeration and the `DiscountCalculator` class to support customer-based discount calculation.

### 2.2 Constructor Dependency Injection

`BookingManager` receives its required dependencies through its constructor rather than creating concrete dependency objects internally. This is an example of constructor dependency injection.

The class provides a constructor that accepts the three main dependency interfaces and an additional constructor that accepts a `DiscountCalculator`.

This design improves testability because unit tests can provide Mockito mocks for the payment gateway, notification service, and event repository. The tests can then control dependency responses and verify interactions without requiring real external services.

For example, a successful booking test can configure the repository mock to report that an event is available and configure the payment gateway mock to return a transaction identifier. The test can then verify that the booking is saved and a confirmation is sent with the expected transaction identifier.

For invalid booking requests, the tests verify that no interactions occur with the injected dependencies. This confirms that validation takes place before the booking workflow attempts external operations.

### 2.3 Testability Benefits

The dependency-injection design provides the following testing benefits:

- **Isolation:** The booking workflow can be tested independently of actual payment, notification, and repository implementations.
- **Controllability:** Mockito allows tests to define dependency responses for successful and unsuccessful scenarios.
- **Observability:** Verification of mock interactions makes it possible to check whether operations occurred as expected and whether unwanted operations were avoided.
- **Maintainability:** Separating dependency contracts from workflow logic makes it easier to replace implementations without changing the main coordination logic.

The design therefore supports focused unit testing of both successful and failure paths in the booking workflow.

---

## 3. Milestone 1: TDD Evidence

Two complete Red-Green-Refactor cycles were recorded for the successful booking workflow and invalid booking request validation. Each cycle is supported by actual Git commits and test execution evidence.

### 3.1 Behavior 1: Successful Booking Workflow

**Red Phase**

Commit: `7872c3778e27423da9ca5a2313c088fce09529f2`

A test was introduced to verify the successful booking scenario. The test specified the expected workflow, including checking event availability, processing payment, saving the booking, sending a confirmation, and returning a successful result. The test failed because the required workflow had not yet been implemented.

**Green Phase**

Commit: `5b966a8c484b74bf7ffea9ac22fa95bc65b02975`

The minimum production implementation was added to make the successful booking test pass. The implementation coordinated the injected dependencies and returned the payment transaction identifier in the booking result.

**Refactor Phase**

Commit: `735339428475352f5a3a3fa5a72862c5bf71581f`

The implementation was refactored by extracting booking calculation and payment validation responsibilities. The existing tests remained successful, confirming that the structural changes preserved the expected behavior.

### 3.2 Behavior 2: Invalid Booking Request Validation

**Red Phase**

Commit: `290b9aaebc9fa5f7b6f232baac86ff03149a7a8c`

Tests were introduced for invalid booking requests, including missing or blank identifiers, invalid ticket quantities, and non-positive ticket prices. The tests verified that invalid requests must be rejected before any dependency interaction. They initially failed because the required validation behavior was not implemented.

**Green Phase**

Commit: `e91b7c0ecb613675db1b3418f410d9cdae54aa79`

Request validation was implemented before the booking workflow accessed its dependencies. The implementation made the invalid-request tests pass and prevented payment, repository, and notification interactions for invalid requests.

**Refactor Phase**

Commit: `ce3f6093cf40fc2e387063b5ce2fb7c541083664`

Validation responsibilities were reorganized into helper methods to improve readability and maintainability. The test suite remained successful after refactoring.

### 3.3 Additional Regression Testing

The sold-out event behavior and failed payment behavior were also covered by regression tests.

For sold-out events, the regression test was recorded in commit `a98af99090ef650e7d7ce212797da33cd4519613`. A subsequent refactoring commit, `0ee9574ef04ddaf9d028b8d06459b62160ad7828`, extracted the event availability check.

A separate Green commit was not created for this behavior because the sold-out condition was already present in the implementation. Restoring the existing behavior did not produce a new production-code change.

Failed payment outcomes were covered by regression tests in commit `2f7a903ca0ee8f3a9a9c6884f610dc2b94b068b6`. These tests covered null, empty, and blank payment gateway results. This work was regression testing of existing failure-handling behavior rather than a separate complete Red-Green-Refactor cycle.

The report therefore identifies two complete TDD cycles and does not present the additional regression tests as complete TDD cycles.

---

## 4. Limitation of Mocking

Mock-based unit testing verifies the behavior of the booking workflow against configured test doubles. However, it cannot establish that actual payment gateway, notification service, or repository implementations will work correctly in a real environment.

For example, a mocked payment gateway can return a transaction identifier as expected, but this does not verify real payment processing, network communication, or the correctness of an external provider's response. Integration testing with actual implementations would be required to verify those aspects, but external service integration is outside this project's scope.

---

## 5. Milestone 2: Input Space Model

The discount calculation feature accepts three main input characteristics: customer type, number of orders during the previous year, and newsletter subscription status.

### 5.1 Characteristics and Blocks

**Characteristic C1: Customer Type**

| Block | Input Values | Classification |
|---|---|---|
| C1-B1 | NEW | Valid |
| C1-B2 | REGULAR | Valid |
| C1-B3 | PREMIUM | Valid |
| C1-B4 | null | Invalid |

The three defined customer types are distinct valid enumeration values. A null customer type is invalid.

**Characteristic C2: Total Orders in the Previous Year**

| Block | Input Values | Classification |
|---|---|---|
| C2-B1 | Negative integers (less than 0) | Invalid |
| C2-B2 | 0 to 9 | Valid |
| C2-B3 | 10 or more | Valid, subject to customer-type constraint |

The loyalty threshold is 10 orders. Customers with at least 10 orders receive the loyalty bonus, subject to the feasibility constraint described in Section 6.

**Characteristic C3: Newsletter Subscription**

| Block | Input Values | Classification |
|---|---|---|
| C3-B1 | false | Valid |
| C3-B2 | true | Valid |

The Boolean values false and true cover the complete input domain for newsletter subscription.

### 5.2 Completeness and Disjointness

The blocks for each characteristic are disjoint because an input value cannot belong to more than one block within the same characteristic.

The blocks are complete because they cover all possible values in each characteristic domain:

- C1 covers the three valid customer types and null.
- C2 covers negative values, values from 0 to 9, and values greater than or equal to 10.
- C3 covers both possible Boolean values.

The valid discount input space is further restricted by the infeasible combination described in Section 6.

---

## 6. Constraints and Infeasible Combinations

### 6.1 Discount Rules

The discount percentage is calculated using the following rules:

- Base discount: 5%.
- Newsletter subscription bonus: 2% when the customer is subscribed.
- Customer type bonus:
  - NEW: 0%.
  - REGULAR: 3%.
  - PREMIUM: 5%.
- Loyalty bonus: 5% when the customer has at least 10 orders during the previous year.
- Maximum discount: 15%.

The final discount is capped at 15%, even if the sum of the individual bonuses exceeds this limit.

### 6.2 Input Constraints

The following conditions are invalid:

- A null customer type.
- A negative number of orders during the previous year.
- A NEW customer with 10 or more orders during the previous year.

The last condition represents an infeasible combination because a customer classified as NEW cannot satisfy the loyalty condition of having at least 10 previous orders.

### 6.3 Feasible Combination Count

The three customer types, two order categories, and two newsletter values produce 12 combinations before constraints are applied.

The two combinations involving NEW customers with at least 10 orders are infeasible, one for each newsletter value.

Therefore:

- Total combinations before constraints: 12.
- Infeasible combinations: 2.
- Feasible combinations: 10.

Invalid null and negative inputs are handled separately by focused tests.

### 6.4 Discount and Payment Calculation

The discount is applied to the booking subtotal in cents.

The calculation is:

`subtotalInCents = ticketQuantity * pricePerTicketInCents`

`discountInCents = subtotalInCents * discountPercentage / 100`

`finalAmountInCents = subtotalInCents - discountInCents`

Integer arithmetic is used for the discount amount. Any fractional cent resulting from the division is discarded.

For example, when the subtotal is 505 cents and the discount is 7%:

`discountInCents = 505 * 7 / 100 = 35`

`finalAmountInCents = 505 - 35 = 470`

The final amount is passed to the payment gateway.

### 6.5 Booking Workflow Validation

The `BookingManager` validates the request before checking event availability or processing payment.

The validation includes:

- Non-null request.
- Non-null and non-blank customer identifier.
- Non-null and non-blank event identifier.
- Ticket quantity between 1 and 5 inclusive.
- Positive ticket price.
- Valid discount input values.

Invalid discount inputs are rejected before interactions with the payment gateway, notification service, or event repository.

After validation, the workflow checks event availability, calculates the final amount, processes payment, saves the booking after successful payment, and sends the confirmation notification.

The discount calculation is invoked during validation and again when calculating the final payment amount. Both invocations use the same request values and the same discount rules.

---

## 7. Pair-Wise Test Set

Pair-wise testing was used to select a compact set of feasible input combinations for the three discount characteristics.

The selected test rows use representative values for the order-count categories:

- 0 represents the 0-9 order category.
- 9 represents the upper boundary of the 0-9 category.
- 10 represents the 10-or-more category.

### 7.1 Selected Pair-Wise Rows

| Test | Customer Type | Orders in Previous Year | Newsletter | Expected Discount |
|---|---|---:|---|---:|
| PW1 | NEW | 0 | false | 5% |
| PW2 | NEW | 9 | true | 7% |
| PW3 | REGULAR | 0 | true | 10% |
| PW4 | REGULAR | 10 | false | 13% |
| PW5 | PREMIUM | 9 | false | 10% |
| PW6 | PREMIUM | 10 | true | 15% |

### 7.2 Pair Coverage

The six selected rows cover all feasible pairs across the three characteristic pairs.

**C1 x C2: Customer Type and Order Category**

The following five feasible pairs are covered:

- NEW with 0-9 orders.
- REGULAR with 0-9 orders.
- REGULAR with 10 or more orders.
- PREMIUM with 0-9 orders.
- PREMIUM with 10 or more orders.

NEW with 10 or more orders is excluded because it is infeasible.

**C1 x C3: Customer Type and Newsletter Subscription**

All six combinations are covered:

- NEW with false.
- NEW with true.
- REGULAR with false.
- REGULAR with true.
- PREMIUM with false.
- PREMIUM with true.

**C2 x C3: Order Category and Newsletter Subscription**

All four combinations are covered:

- 0-9 orders with false.
- 0-9 orders with true.
- 10 or more orders with false.
- 10 or more orders with true.

Therefore, all 15 feasible value pairs across the three characteristic pairs are represented in the selected six rows.

The six-row set provides pair-wise coverage while avoiding the two infeasible combinations. Additional focused tests are used for invalid values, boundaries, and specific discount rules.

### 7.3 Focused Discount Tests

In addition to the pair-wise parameterized test, focused tests verify:

- Null customer type rejection.
- Negative order-count rejection, including -1 and -5.
- Infeasible NEW customer combinations with 10 and 11 orders.
- The order-count boundary values around the loyalty threshold, including 9 and 10.
- The maximum discount cap of 15%.

These tests complement pair-wise coverage by checking important individual boundaries and invalid conditions.

### 7.4 Test Execution Results

The recorded final Maven test execution completed successfully with the following results:

| Test Class | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| BookingManagerTest | 20 | 0 | 0 | 0 |
| DiscountCalculatorTest | 14 | 0 | 0 | 0 |
| EvenNumberCheckerTest | 4 | 0 | 0 | 0 |
| **Total** | **38** | **0** | **0** | **0** |

The test execution used:

`mvn clean test`

The recorded result was `BUILD SUCCESS`.

The four tests in `EvenNumberCheckerTest` belong to the starter example package and are included in the overall Maven test count.

### 7.5 JaCoCo Coverage Results

JaCoCo was used to measure code coverage. The following results are calculated from the classes in the `edu.course.booking` package only.

| Coverage Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 331 | 340 | 97.35% |
| Lines | 77 | 79 | 97.47% |
| Branches | 53 | 53 | 100% |
| Methods | 20 | 21 | 95.24% |

The `EvenNumberChecker` class in the separate `edu.course.example` package is excluded from these package-specific percentages.

The coverage results indicate that most instructions and lines in the booking package were executed during testing, and all recorded branches were covered.

Coverage does not prove that the application is free of defects. It measures which parts of the code were executed by the tests and does not establish correctness for every possible input or external integration.

---

## 8. Limitation of Pair-Wise Testing

Pair-wise testing ensures that every feasible pair of characteristic values appears in at least one selected test case. However, it does not guarantee that every possible interaction among all three characteristics is tested.

A defect that depends on a specific three-way interaction may remain undetected even when all pairs are covered. Pair-wise testing also does not replace boundary-value analysis or invalid-input testing.

For this reason, the project combines the six-row pair-wise test set with focused tests for invalid inputs, loyalty boundaries, infeasible combinations, and the maximum discount cap.

---

## 9. Team Contribution Matrix

The following table summarizes the recorded contributions based on the current repository history.

| Student Name and ID | Main Responsibilities | Key Files or Report Sections | Representative Commit Hashes | Contribution Confirmation |
|---|---|---|---|---|
| Wisam Imad Eid (2435922) | Initial project setup, booking domain contracts, dependency interfaces, successful booking workflow, and invalid request validation using TDD. | BookingRequest.java, BookingResult.java, IPaymentGateway.java, INotificationService.java, IEventRepository.java, BookingManager.java, BookingManagerTest.java | e7ce02b1a23dec39b2f1dd1a18b9ce0c7bd15db8; 735339428475352f5a3a3fa5a72862c5bf71581f; ce3f6093cf40fc2e387063b5ce2fb7c541083664 | Pending team confirmation |
| Mohammad Bassam Ghanayem (2431523) | Sold-out event regression testing and refactoring, failed payment outcome testing, and verification of booking failure behavior. | BookingManager.java, BookingManagerTest.java | a98af99090ef650e7d7ce212797da33cd4519613; 0ee9574ef04ddaf9d028b8d06459b62160ad7828; 2f7a903ca0ee8f3a9a9c6884f610dc2b94b068b6 | Pending team confirmation |
| Bilal Najeh Harb (2434077) | Customer discount implementation, pair-wise discount testing, booking workflow discount integration, and Milestone 2 README documentation. | CustomerType.java, DiscountCalculator.java, DiscountCalculatorTest.java, BookingRequest.java, BookingManager.java, BookingManagerTest.java, README.md | 3bcbc1855bd2d11f4e3f1e09121c011266a11d71; 789b7f860c83907292d210cdd16d222cb244e90b | Pending team confirmation |

### 9.1 Contribution Notes

- Commit hashes refer to actual commits in the current repository.
- Contributions are described according to the recorded implementation and commit history.
- Each team member must review and confirm the accuracy of their contribution.
- Contribution confirmation must remain pending until the team has reviewed the matrix.
- All team members should be able to explain and maintain the work attributed to them.

---

## Appendix A: AI Use Log

This appendix records material use of ChatGPT during the development and documentation of the Ticket Booking System project.

| Date | Tool | Purpose and Prompt Summary | Files or Sections Affected | How the Output Was Checked | Decision |
|---|---|---|---|---|---|
| 2026-12-31 | ChatGPT | Assisted with project planning, interpreting the software testing requirements, designing the booking workflow, and suggesting implementation and test scenarios for successful bookings, invalid requests, sold-out events, and payment failures. | BookingManager.java, BookingRequest.java, BookingResult.java, IPaymentGateway.java, INotificationService.java, IEventRepository.java, BookingManagerTest.java | The team reviewed the suggestions against the project specification and executed Maven tests after implementation changes. The Red, Green, and Refactor changes were checked through actual test results and Git commits. | Modified and verified |
| 2026-12-31 | ChatGPT | Assisted with designing the discount calculation rules, pair-wise test cases, booking discount integration, integer-cent calculation checks, and project documentation. Also provided guidance on Git workflow and submission preparation. | CustomerType.java, DiscountCalculator.java, DiscountCalculatorTest.java, BookingManager.java, BookingRequest.java, BookingManagerTest.java, README.md, TEAM_CONTRIBUTION_MATRIX.md, submission documentation | The team reviewed and modified the suggestions, checked the discount rules and expected values against the specification, and ran `mvn clean test`. The final recorded test run completed with 38 tests, 0 failures, and 0 errors. Git changes were also checked using `git diff --check`. | Modified and verified |

### Student Responsibility

For every retained AI-assisted output, the team confirms that it:

- Checked the output against the project requirements.
- Executed and reviewed affected tests.
- Verified expected results independently.
- Modified suggestions where necessary.
- Can explain, maintain, and modify the submitted work.

AI assistance does not replace the team's responsibility for the correctness, testing, and understanding of the submitted work.