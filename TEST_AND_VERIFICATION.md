# Test and Verification Artifact Report
**Project:** Trackit — Track Every Spend  
**Course:** SE423 – Software Construction and Development (Fall 2026)  
**Deliverable Category:** Test & Verification Artifacts (Milestone 3 Final)  
**Authors:** Shafiq Hussain (Reg: 2023643) & Niaz Ali (Reg: 2023573)  
**Instructor:** Dr. Mian Muaz Razaq, GIKI  

---

## 1. Executive Summary & Final Test Results

Trackit was developed and hardened following strict **Test-Driven Development (TDD)** across Milestone 2 and Milestone 3. All domain validation, cost-splitting strategies, transactional commands, budgets, authentication, recurring schedules, concurrency locks, and multi-format report exporters are verified through automated JUnit 5 tests on both local Maven and GitHub Actions CI.

### Final Test Execution Status (`develop` / `main` Baseline)
* **Test Framework:** JUnit 5 (Jupiter Engine 5.10.2) + JaCoCo 0.8.11
* **Total Automated Tests:** **133** across **29 Test Classes**
* **Failures:** **0** | **Errors:** **0** | **Skipped:** **0**
* **Execution Pass Rate:** **100%**
* **Execution Time:** ~3.12 seconds (`mvn clean test -Djava.awt.headless=true`)

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S   E X E C U T I O N   S U M M A R Y
[INFO] -------------------------------------------------------
[INFO] Results:
[INFO] 
[INFO] Tests run: 133, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

---

## 2. Testing Pyramid Distribution (133 Automated Tests)

```
                            /\
                           /  \
                          / 18 \   ◄── Concurrency, Async & Fault-Recovery Tests
                         /------\      (DatabaseManagerTest [9], AsyncReportTest [7], Benchmark [2])
                        /   34   \  ◄── Subsystem, Controller & DAO Integration Tests
                       /----------\     (EntityDAO, GroupController, Budget, Recurring, Commands, DI)
                      /     81     \ ◄── Domain Unit Tests (Models, Auth, Split Strategies,
                     /--------------\    Report Exporters, Criteria Filters, Refactoring/UI Checks)
                    /________________\
```

### 1. Domain Unit Tests (81 Tests)
* **Models & Exceptions (`28 tests`):** `ExpenseValidationTest` (7), `RecurringExpenseTest` (6), `ExpenseSearchCriteriaTest` (6), `ReceiptTest` (5), `SecurityPasswordTest` (3), `DataPersistenceExceptionTest` (1).
* **Split Strategy Family (`20 tests`):** `EqualSplitStrategyTest` (7), `WeightedSplitStrategyTest` (7), `PercentageSplitStrategyTest` (6).
* **Report Exporters (`14 tests`):** `MultiFormatReportTest` (5), `ReportFactoryTest` (4), `HtmlReportTest` (3), `GroupReportGeneratorTest` (2).
* **Criteria Filtering, Auth & View Logic (`19 tests`):** `ExpenseFilterPredicateTest` (6), `ChartsDashboardPanelTest` (4), `AuthenticationControllerTest` (3), `BudgetProgressPanelTest` (3), `ModernFilterDialogTest` (3).

### 2. Integration, Controller & DAO Tests (34 Tests)
* **Commands & Undo/Redo (`7 tests`):** `UndoManagerTest` (4), `ExpenseCommandsTest` (3 — `Add`, `Edit`, `DeleteExpenseCommand`).
* **Controllers, Budget, Recurring & DI (`23 tests`):** `GroupControllerTest` (7), `SettlementOptimizerTest` (7), `BudgetManagerTest` (4), `RefactoringRegressionTest` (3), `RecurringExpenseManagerTest` (2).
* **Entity Persistence (`4 tests`):** `EntityDAOTest` (4).

### 3. Concurrency, Async & Fault-Recovery Tests (18 Tests)
* **`DatabaseManagerTest` (`9 tests`):** Singleton concurrency across 16 threads, 15-thread R/W stress test, shared-key contention, **corrupted disk stream recovery (`testCorruptedDiskStreamRecoveryWithoutLockLeak`)**, **writeLock cleanup under serialization error (`testWriteLockReleasedAfterSerializationFailure`)**, and **16-thread `CyclicBarrier` isolation stress test (`testBarrierSynchronizedReadWriteContention`)**.
* **`AsyncReportTest` & `AsyncReportBenchmarkTest` (`9 tests`):** Off-EDT `CompletableFuture` execution benchmarks and graceful failure handling for null/invalid export paths.

---

## 3. Actual Measured JaCoCo Code Coverage Matrix

Measured directly from **`target/site/jacoco/jacoco.csv`** (`pom.xml` excludes Swing UI classes under `com.trackit.view/**` and `Main.java` to report pure business-logic coverage):

| Package Name | Measured Classes | Line Coverage | Lines Covered / Total | Branch Coverage | Branches Covered / Total |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `com.trackit.dao` | 6 | **93.2%** | 247 / 265 | **61.1%** | 110 / 180 |
| `com.trackit.controller.report` | 8 | **89.4%** | 311 / 348 | **62.3%** | 81 / 130 |
| `com.trackit.controller` | 11 | **86.2%** | 436 / 506 | **70.6%** | 202 / 286 |
| `com.trackit.controller.strategy` | 3 | **78.1%** | 75 / 96 | **62.5%** | 45 / 72 |
| `com.trackit.exception` | 4 | **75.0%** | 12 / 16 | **100.0%** | 0 / 0 |
| `com.trackit.model` | 10 | **71.4%** | 267 / 374 | **61.4%** | 124 / 202 |
| **Core Business-Logic Total** | **42** | **84.0%** | **1,348 / 1,605** | **64.6%** | **562 / 870** |

*Milestone 3 Requirement Check:* Exceeds the course minimum threshold ($\ge 60\%$ core business logic coverage) by **+24.0 percentage points** (`84.0%` line coverage, measured from actual JaCoCo tool output).

---

## 4. Verifiable TDD & Defect-Fix Commit Trail

1. **Milestone 2 Budget Threshold TDD Trail:**
   * `07e4956` (**RED**) — `test(budget): add failing headless tests for budget threshold warnings`
   * `4f6c3ab` (**GREEN**) — `feat(budget): implement budget calculation and visual variance warnings`
   * `090f33d` (**REFACTOR**) — `refactor(view): decouple dashboard tabs and extract progress bar listener logic`
2. **Milestone 3 Core Coverage & Bug Remediation (`PR #8` & `PR #9`):**
   * `608cd0d` — Fixed `"%. 2f"` invalid whitespace bug inside `DeleteExpenseCommand.getDescription()`, verified by `ExpenseCommandsTest` (`613765e`).
   * `5a25594`, `413c1b1`, `0bf0510`, `c101600`, `caac326` — Closed all remaining 0%-covered business classes (`BudgetManager`, `AuthenticationController`, `RecurringExpenseManager`, `RecurringExpenseDAO`, `GroupReportGenerator`, `DataPersistenceException`).
   * `f2000fa` — Added `RefactoringRegressionTest` verifying DI constructors, `BudgetStatus` defensive encapsulation, `calculateAverage()`, and `ReportFileHelper`.

---

## 5. Commands for Running Tests & Viewing JaCoCo Reports

```bash
# Compile, run all 133 JUnit 5 tests, and generate JaCoCo report automatically
mvn -B clean test -Djava.awt.headless=true

# View interactive HTML coverage report:
open target/site/jacoco/index.html     # macOS
xdg-open target/site/jacoco/index.html # Linux
start target/site/jacoco/index.html    # Windows
```
