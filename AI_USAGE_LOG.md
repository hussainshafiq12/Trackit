# Official AI Usage Log
**Project:** Trackit — Track Every Spend  
**Course:** SE423 – Software Construction and Development × SE431 – Software Quality Assurance (Fall 2026)  
**Standard:** Joint Semester Project Guidelines & Rubric (Section 9: Academic Integrity & AI Use)  
**Authors:** Shafiq Hussain (Reg: 2023643) & Niaz Ali (Reg: 2023573)  
**Instructor:** Dr. Mian Muaz Razaq, GIKI  

---

## 1. Compliance Statement & Academic Integrity

In accordance with **Section 9 of the Joint Project Guidelines**, all significant AI-assisted engineering work across Milestones 2 and 3 is disclosed transparently. Assessment is based on the team's complete understanding, verification, and ability to defend every architectural decision, implementation, refactoring, test suite, and quality metric submitted.

Both team members independently verify that no AI-generated code or documentation was adopted without critical manual review, local and CI test execution, and adaptation to Trackit's domain requirements.

---

## 2. Continuous AI Usage Log (Milestones 2 & 3)

| Milestone | Tool Used | Purpose | Relevant Prompt Summary | AI Material Adopted | Modifications Made by Team | Verification Performed by Team |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- |
| **M2** | **Gemini 3.8 Flash** | Coding assistance (pattern scaffolding) | *"Draft structural boilerplate for Command undo/redo stacks and Report Factory exporters in Java 17."* | Initial interface signatures for `Command`, `UndoManager` deque operations, and `ReportFactory`. | Refactored to utilize custom `TrackitException`; bound stack operations to Swing UI action listeners; added rollback isolation. | Verified via `UndoManagerTest.java` and `ReportFactoryTest.java` across 100+ execution assertions. |
| **M2** | **Gemini 3.8 Flash** | Coding assistance (algorithm logic) | *"Suggest greedy settlement debt minimization logic and Java 8 Predicate chaining for expense searches."* | Core greedy cash-flow pairing logic and boolean expression chaining in `ExpenseFilterPredicate`. | Fixed start-date inclusivity boundary bug caught in peer review; added defensive copy wrappers and decimal tolerance checks. | Verified via `Equal/Percentage/WeightedSplitStrategyTest` and `SettlementOptimizerTest.java`. |
| **M2** | **Gemini 3.8 Flash** | Documentation assistance | *"Format SE423 Milestone 2 academic report in LaTeX conforming to GIKI style and rubric requirements."* | Structural LaTeX document skeleton, package configuration, and table layouts matching Milestone 2 sections. | Inserted verified Git commit SHAs, team contribution roles, and custom column widths eliminating overflow. | Compiled cleanly on Overleaf with zero errors and cross-checked against Milestone 2 rubric. |
| **M3** | **Gemini 4 Hydrogen (High)** | CI/CD & concurrency test design | *"Set up GitHub Actions Maven workflow on JDK 17 and add DatabaseManager/async export fault-recovery tests."* | Initial `.github/workflows/ci.yml` template and JUnit 5 `CyclicBarrier` / corrupted stream test scaffolds. | Fixed redundant `jacoco:report` CLI prefix causing Maven Central `429` errors (`9fb8b00`); added `@AfterEach` test key cleanup and `Logger` diagnostics. | Verified green `push` & `pull_request` CI runs (`47624076096`, `47624079186`) and `115/115` local tests passing. |
| **M3** | **Gemini 4 Hydrogen (High)** | TDD core suite & SOLID refactoring | *"Draft unit tests for 0%-covered controllers/commands/DAOs and refactor 3 code smells cleanly."* | Test skeletons for `BudgetManagerTest`, `ExpenseCommandsTest`, `AuthenticationControllerTest`, and `ReportFileHelper` extraction. | Fixed `"%. 2f"` bug caught in `DeleteExpenseCommand` (`608cd0d`); updated `BudgetProgressPanel` line 40 for encapsulated `getBudget()` (`5741631`); extracted real `jacoco.csv` stats. | Verified `133/133` tests green (`mvn clean test`), `84.0%` core JaCoCo coverage, and green CI runs on PR #8 & PR #9. |
| **M3** | **Gemini 4 Hydrogen (High)** | Final verification & M3 docs | *"Synchronize Milestone 3 markdown artifact reports, SQA summary, and live demo guide with exact JaCoCo outputs."* | Structured templates for `REFACTORING_AND_CI_EVIDENCE.md`, `M3_SQA_EVIDENCE_SUMMARY.md`, and `M3_DEMO_AND_QA_GUIDE.md`. | Audited every file path, commit SHA, CI run ID, Surefire count (`133`), and JaCoCo line (`84.0%`) / branch (`64.6%`) table directly against repository outputs. | Executed final `mvn clean test` build and reviewed full `develop` -> `main` diff prior to release PR #10. |

---

## 3. Team Defense Commitment

Shafiq Hussain and Niaz Ali are prepared to individually demonstrate and defend every line of code, test case, and SQA measurement during the Milestone 3 evaluation:
* **Shafiq Hussain (`2023643`):** Modules 1, 2, 4, and 6 (Domain/Filter Builder, Command Undo/Redo, Report Factory & `ReportFileHelper`, Swing GUI & Async Export), CI/CD workflow, Final SQAP/RTM/SCM traceability.
* **Niaz Ali (`2023573`):** Modules 3 and 5 (Split Strategy Family, Min-Cash-Flow Optimizer, `DatabaseManager` Singleton & `ReentrantReadWriteLock`, DAO Persistence), TDD Core Test Expansion & SOLID Refactoring (`PR #8`, `PR #9`), GQM/Risk Register/CAPA closure.
