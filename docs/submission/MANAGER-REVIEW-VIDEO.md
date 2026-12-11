# Manager review walkthrough outline

Target length: 5–8 minutes. Use this as a cue sheet and show only actions that you personally ran. The capstone asks for the development process, so include the Kiro work and review decisions alongside the finished interface.

## 1. Purpose and stack (30 seconds)

“I built Book Worm, a bookstore e-commerce capstone, using AWS Kiro as the Agentic IDE. The UI is React, the REST backend is Java 21 and Spring Boot, and PostgreSQL/Flyway handle persistence. Payments are simulated.”

Show the project root and the stack in the README.

## 2. Spec-driven process (60–90 seconds)

Show the requirements, domain model, database design and API design in `docs/`. In Kiro, show the actual spec/prompt and relevant steering/context files from your session. Explain one specific generated change, what you reviewed, and what you corrected. If you used hooks or MCP integrations, show the actual configuration and result; do not imply they were used if they were not.

## 3. Application journey (2–3 minutes)

With the local stack already running, demonstrate:

1. Browse a category, search and open a book; point out formats, estimated delivery, reviews and related reads.
2. Add a format to the cart and change the quantity or apply a coupon.
3. Select or enter a delivery address and proceed through a simulated payment.
4. Show the confirmation and order history/detail; demonstrate cancellation only with a disposable test account/order.
5. If time permits, show wishlist, shipment tracking and recommendations.

Avoid showing real payment or personal data. Use a demonstration account and disposable sample data.

## 4. Backend and API (60 seconds)

Show Swagger UI and a representative endpoint. Explain that PostgreSQL schema and demo data are applied by Flyway. Identify the simulated payment boundary and show a test or request/response you actually executed.

## 5. AI-assisted testing and review (45–60 seconds)

Show the reviewed ICA-generated scenarios and one example of a test you accepted or changed. Summarize the actual test/build result. If ICA output or test runs are still pending, state that plainly and do not present them as completed.

## 6. Repository and close (30 seconds)

Show the personal GitHub repository, feature branch, CI result and PR after you have created them. State which checks passed and any known limitations. Submit this recording through the Manager Review activity in Your Learning.

## Before recording

- Start from a clean app state and confirm the whole demo path works.
- Close unrelated tabs and hide tokens, passwords, personal details and browser autofill.
- Keep the repository and manager permission steps visible only after the remote/PR are real.
- Mention any incomplete ICA, CI or deployment work clearly.
