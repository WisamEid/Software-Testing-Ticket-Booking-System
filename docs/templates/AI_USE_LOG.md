# AI Use Log

This log records material use of ChatGPT during the development and documentation of the Ticket Booking System project.

| Date | Tool | Purpose and prompt summary | Files or sections affected | How the output was checked | Decision |
|---|---|---|---|---|---|
| 2026-12-31 | ChatGPT | Assisted with project planning, interpreting the software testing requirements, designing the booking workflow, and suggesting implementation and test scenarios for successful bookings, invalid requests, sold-out events, and payment failures. | BookingManager.java, BookingRequest.java, BookingResult.java, IPaymentGateway.java, INotificationService.java, IEventRepository.java, BookingManagerTest.java | The team reviewed the suggestions against the project specification and executed Maven tests after implementation changes. The Red, Green, and Refactor changes were checked through actual test results and Git commits. | Modified and verified |
| 2026-12-31 | ChatGPT | Assisted with designing the discount calculation rules, pair-wise test cases, booking discount integration, integer-cent calculation checks, and project documentation. Also provided guidance on Git workflow and submission preparation. | CustomerType.java, DiscountCalculator.java, DiscountCalculatorTest.java, BookingManager.java, BookingRequest.java, BookingManagerTest.java, README.md, TEAM_CONTRIBUTION_MATRIX.md, submission documentation | The team reviewed and modified the suggestions, checked the discount rules and expected values against the specification, and ran `mvn clean test`. The final recorded test run completed with 38 tests, 0 failures, and 0 errors. Git changes were also checked using `git diff --check`. | Modified and verified |

## Student responsibility

For every retained AI-assisted output, the team confirms that it:
- checked the output against the project requirements;
- executed and reviewed affected tests;
- verified expected results independently;
- modified suggestions where necessary;
- can explain, maintain, and modify the submitted work.

AI assistance does not replace the team's responsibility for the correctness, testing, and understanding of the submitted project.