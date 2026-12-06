# Milestone 3 SQA Evidence Summary (GQM, Risk Register, CAPA Closure & RTM)
**Project:** Trackit — Track Every Spend  
**Course:** SE431 – Software Quality Assurance × SE423 – Software Construction and Development (Fall 2026)  
**Deliverable Category:** Synchronized Quality Assurance Evidence (Milestone 3 Final)  
**Authors:** Shafiq Hussain (Reg: 2023643) & Niaz Ali (Reg: 2023573)  
**Instructor:** Dr. Mian Muaz Razaq, GIKI  

---

## 1. Goal-Question-Metric (GQM) Measurement Program (Real Project Data)

### **Goal:** Improve code reliability, testability, and release safety of Trackit prior to Milestone 3 final submission (`v1.0.0-m3`).

| Question | Derived Metric | M2 Baseline | M3 Final Measured | Interpretation & Verification Source |
| :--- | :--- | :---: | :---: | :--- |
| **Q1: How thoroughly is core business logic verified by automated tests?** | Core Line & Branch Coverage (`JaCoCo`) | 64.3% Line / 55.5% Branch (`110` tests) | **84.0% Line / 64.6% Branch (`133` tests)** | `+19.7%` line coverage gain after PR #8 & PR #9; all 6 core packages exceed `71%` (`jacoco.csv`). |
| **Q2: How reliable is automated integration across commits & PRs?** | CI Build Pass Rate (`.github/workflows/ci.yml`) | 0 CI runs (local only) | **8 / 9 runs Success (`88.9%`), 100% pass on last 6 consecutive runs** | Initial `429` prefix scan issue in Run `47622929211` fixed in `9fb8b00`; zero failures since fix. |
| **Q3: How effectively are defects caught and resolved before `develop`/`main` merge?** | Peer-Review & TDD Defect Resolution Rate (`CAPA Closure`) | 3 M2 defects caught & closed | **100% (`6 / 6` total M2–M3 defects closed)** | Includes PR #4 traversal, PR #5 date/HTML escaping, PR #8 `DeleteExpenseCommand`, and PR #9 UI/CI fixes. |

---

## 2. Continuous Risk Register (Updated M1 $\rightarrow$ M2 $\rightarrow$ M3)

| Risk ID | Risk Description | Prob. | Impact | Priority | Mitigation Strategy | Owner | M3 Current Status & Evidence | Residual Risk |
| :---: | :--- | :---: | :---: | :---: | :--- | :---: | :--- | :---: |
| **RSK-01** | Concurrent read/write corruption or deadlock in binary `.dat` files | Low | High | High | `ReentrantReadWriteLock` with `finally` unlock, atomic `.tmp` move, & fault-recovery tests | Niaz Ali | **Mitigated & Closed:** Verified by 9 tests in `DatabaseManagerTest` (incl. corrupt stream recovery & serialization error lock-release). | Low |
| **RSK-02** | Swing EDT freeze during large CSV/JSON/HTML/TXT report generation | Low | Medium | Medium | Dedicated `ASYNC_REPORT_POOL` via `CompletableFuture` + error guards | Shafiq Hussain | **Mitigated & Closed:** Verified by `AsyncReportTest` (7 tests) & `AsyncReportBenchmarkTest` (2 tests). | Low |
| **RSK-03** | Untested business logic hiding runtime format/calculation defects | Low | High | High | Red-Green-Refactor TDD test suite targeting all 0% core classes + JaCoCo reporting | Niaz Ali / Shafiq | **Mitigated & Closed:** Caught & fixed `"%. 2f"` crash in `DeleteExpenseCommand` (`608cd0d`); boosted core line coverage to `84.0%`. | Low |
| **RSK-04** | Path traversal or malformed HTML injection via user filenames/descriptions | Low | High | High | `validateStorageKey()` rejecting `..`/`/`/`\` and HTML entity escaping (`&amp;`, `&lt;`, `&gt;`) | Niaz Ali / Shafiq | **Mitigated & Closed:** Verified in `DatabaseManagerTest` and `HtmlReportTest`. | Low |
| **RSK-05** | Build environment drift or flaky CI pipelines on Linux runners | Low | Medium | Medium | GitHub Actions JDK 17 workflow with headless Swing & direct Maven `test` lifecycle | Shafiq Hussain | **Mitigated & Closed:** Removed redundant prefix scan (`9fb8b00`); last 6 CI runs on GitHub passed 100%. | Low |

---

## 3. Audit & CAPA Closure Log (M2 $\rightarrow$ M3)

| Finding ID | Source Activity | Summary of Finding | Corrective & Preventive Action (CAPA) | Commit / PR Proof | Final Status |
| :---: | :--- | :--- | :--- | :---: | :---: |
| **CAPA-01** | PR #4 Code Review | Empty keys crashed `dataExists`/`deleteData` in `DatabaseManager` | Added null/whitespace guards + `testNullAndEmptyKeyHandling` | `dc5476b` (PR #4) | **Closed** |
| **CAPA-02** | PR #5 Code Review | Exclusive start date filter & unescaped HTML special chars | Fixed `!date.isBefore(startDate)` & HTML entity escaping | `1ee672d` (PR #5) | **Closed** |
| **CAPA-03** | M3 TDD Suite (`PR #8`) | `DeleteExpenseCommand.getDescription()` crashed (`"%. 2f"`) | Removed stray space in format specifier + regression test | `608cd0d` / `613765e` | **Closed** |
| **CAPA-04** | M3 CI Monitoring | `jacoco:report` prefix lookup triggered Maven Central `429` | Relied directly on `pom.xml` bound `jacoco:report` during `test` | `9fb8b00` (PR #8) | **Closed** |
| **CAPA-05** | M3 Static Audit (`PR #9`) | Duplicate month filters, raw exceptions, duplicated report writers | Extracted `filterExpensesForMonth`, `ReportFileHelper`, `ValidationException` | `f488142`..`5741631` (PR #9) | **Closed** |

---

## 4. Final Requirements Traceability Matrix (RTM Summary)

| Req ID | Requirement Summary | Implemented Module & Classes | Verification Test Suite(s) | Status |
| :--- | :--- | :--- | :--- | :---: |
| **REQ-FUN-01** | Record, edit, delete & undo personal expenses | `Expense`, `ExpenseManager`, `UndoManager`, `Add/Edit/DeleteExpenseCommand` | `ExpenseValidationTest`, `UndoManagerTest`, `ExpenseCommandsTest` | **Verified** |
| **REQ-FUN-02** | Group cost splitting (Equal, Percentage, Weighted) & optimization | `GroupController`, `SplitStrategy` family, `SettlementOptimizer` | `Equal/Percentage/WeightedSplitStrategyTest`, `GroupControllerTest`, `SettlementOptimizerTest` | **Verified** |
| **REQ-FUN-03** | Multi-criteria filtering & composite search | `ExpenseSearchCriteria.Builder`, `ExpenseFilterPredicate`, `ModernFilterDialog` | `ExpenseSearchCriteriaTest`, `ExpenseFilterPredicateTest`, `ModernFilterDialogTest` | **Verified** |
| **REQ-FUN-04** | Monthly & category budget alerts (80% / 100%) + recurring rules | `Budget`, `BudgetManager`, `BudgetProgressPanel`, `RecurringExpenseManager` | `BudgetManagerTest`, `BudgetProgressPanelTest`, `RecurringExpenseManagerTest` | **Verified** |
| **REQ-FUN-05** | Multi-format report export (Personal, Group, CSV, JSON, HTML) | `ReportFactory`, `ReportGenerator` implementations, `ReportFileHelper` | `ReportFactoryTest`, `MultiFormatReportTest`, `HtmlReportTest`, `GroupReportGeneratorTest` | **Verified** |
| **REQ-QA-01** | Non-blocking async reporting off Swing EDT | `ReportGenerator.generateAsync()` / `saveToFileAsync()` | `AsyncReportTest`, `AsyncReportBenchmarkTest` | **Verified** |
| **REQ-QA-02** | Structured validation, salted/UTF-8 hashing & security defenses | `TrackitException` tree, `AuthenticationController`, `DatabaseManager` | `AuthenticationControllerTest`, `SecurityPasswordTest`, `DataPersistenceExceptionTest` | **Verified** |
| **REQ-QA-03** | Thread-safe disk persistence (`ReentrantReadWriteLock`) & recovery | `DatabaseManager`, `ExpenseDAO`, `BudgetDAO`, `UserDAO`, `GroupDAO` | `DatabaseManagerTest`, `EntityDAOTest`, `RefactoringRegressionTest` | **Verified** |
