# Trackit — Track Every Spend
### Desktop Financial Management & Shared Expense Suite
**Course:** SE423 – Software Construction and Development × SE431 – Software Quality Assurance (Fall 2026)  
**Institution:** Ghulam Ishaq Khan Institute of Engineering Sciences and Technology (GIKI)  
**Instructor:** Dr. Mian Muaz Razaq  
**Repository:** [github.com/hussainshafiq12/Trackit](https://github.com/hussainshafiq12/Trackit)  
**Current Release:** **Milestone 3 (`v1.0.0-m3`)** — Integrated System, TDD, SOLID Refactoring, CI & SQA Verification

---

## 👥 Project Team & Technical Ownership

| Team Member | Registration No. | Role & Module Ownership | Key Subsystems & Deliverables |
| :--- | :---: | :--- | :--- |
| **Shafiq Hussain** | **2023643** | Lead Developer / Integrator (Modules 1, 2, 4, 6) | Presentation Tier (Swing GUI), Command Undo/Redo Engine, Multi-Criteria Builder & Filter Predicate, Report Factory (CSV/JSON/HTML), Asynchronous Concurrency |
| **Niaz Ali** | **2023573** | Co-Developer / Reviewer (Modules 3, 5) | Domain Models, Group Expense Partitioning, Split Strategy Family (Equal, Percentage, Weighted), Settlement Optimizer (Min-Cash-Flow), Thread-Safe Persistence (RWLock) |

---

## 🚀 Quick Start: Build & Execution

### Prerequisites
* **Java Development Kit (JDK):** Version 17 or higher
* **Apache Maven:** Version 3.8 or higher
* **Operating System:** Cross-platform (macOS, Linux, Windows)

### 1. Build and Compile the Application
```bash
mvn clean compile
```

### 2. Execute Automated Test Suite (133 JUnit 5 Tests)
```bash
mvn -B clean test -Djava.awt.headless=true
```
*Expected Result: `Tests run: 133, Failures: 0, Errors: 0, Skipped: 0` (100% pass rate in ~3–4 seconds).*

### 3. Launch the Desktop Application (Swing GUI)
```bash
mvn compile exec:java -Dexec.mainClass="com.trackit.Main"
```
*Tip: On first launch, use the default seeded credentials or click **Sign Up** to create a local offline profile.*

---

## 🏛️ Architecture & System Design Highlights

Trackit is engineered as an offline-first, event-driven desktop container structured into a clean **4-tier layered architecture**:

```
+--------------------------------------------------------------------------+
|                     1. PRESENTATION TIER (Swing GUI)                     |
| ModernMainDashboard | ChartsDashboardPanel | BudgetProgressPanel | Dialogs |
+--------------------------------------------------------------------------+
                                     │ (Dispatches via Facade)
                                     ▼
+--------------------------------------------------------------------------+
|                  2. CONTROLLER & ORCHESTRATION TIER                      |
| ExpenseManager (Facade) | UndoManager (Command) | ReportFactory (Factory)  |
| GroupController | SettlementOptimizer | ExpenseFilterPredicate           |
+--------------------------------------------------------------------------+
                                     │ (Applies Domain Logic)
                                     ▼
+--------------------------------------------------------------------------+
|                        3. DOMAIN MODEL TIER                              |
| Expense (Immutable) | Budget | User | Category | ExpenseSearchCriteria   |
| SplitDetail | SplitStrategy Family (Equal, Percentage, Weighted)         |
+--------------------------------------------------------------------------+
                                     │ (Guarded by ReentrantReadWriteLock)
                                     ▼
+--------------------------------------------------------------------------+
|                     4. FILE PERSISTENCE & DAO TIER                       |
| DatabaseManager (Singleton) | ExpenseDAO | BudgetDAO | UserDAO | GroupDAO|
+--------------------------------------------------------------------------+
```

### 🛠️ Design Patterns Implemented
1. **Singleton Pattern (Creational):** `DatabaseManager` coordinates file binary serialization with double-checked locking and `volatile` instance memory semantics.
2. **Factory Method Pattern (Creational):** `ReportFactory` dynamically produces concrete exporters (`CsvReportGenerator`, `JsonReportGenerator`, `HtmlReportGenerator`).
3. **Builder Pattern (Creational):** `ExpenseSearchCriteria.Builder` constructs immutable, multi-criteria filter objects fluently without telescoping constructor antipatterns.
4. **Facade Pattern (Structural):** `ExpenseManager` and `GroupController` expose unified high-level interfaces, shielding GUI components from DAO serialization and validation mechanics.
5. **Strategy Pattern (Behavioral):** `SplitStrategy` defines interchangeable cost-splitting algorithms (`EqualSplitStrategy`, `PercentageSplitStrategy`, `WeightedSplitStrategy`).
6. **Command Pattern (Behavioral):** `UndoManager` maintains execution and rollback stacks of `Command` objects (`AddExpenseCommand`, `DeleteExpenseCommand`, `EditExpenseCommand`) providing transactional Undo/Redo.

### ⚡ Concurrency & Thread-Safety Strategy
* **Frontend Non-Blocking Responsiveness:** Heavy reporting disk writes and formatting tasks run asynchronously on worker threads via `CompletableFuture.supplyAsync()`, notifying the Swing Event Dispatch Thread (EDT) via `SwingUtilities.invokeLater()` and logging export anomalies safely via `java.util.logging.Logger`.
* **Backend Isolation:** `DatabaseManager` employs explicit `ReentrantReadWriteLock`: multiple readers acquire concurrent `readLock()` without blocking; mutations acquire exclusive `writeLock()` with guaranteed cleanup in `finally` blocks to eliminate race conditions and deadlocks.

### 🔄 Continuous Integration (GitHub Actions)
* **Automated Workflow (`.github/workflows/ci.yml`):** Automatically executes `mvn -B clean test -Djava.awt.headless=true` (running all tests and `pom.xml`-bound JaCoCo reporting) on every `push` and `pull_request` targeting `develop`, `main`, and `feature/**` branches.
* **Published Artifacts:** Uploads Surefire JUnit XML reports and JaCoCo coverage bundles (`target/site/jacoco/`) on every pipeline run.

---

## 📊 Automated Verification & Actual JaCoCo Coverage

* **Total Automated Tests:** **133** JUnit 5 Tests across **29 Test Classes**
* **Pass Rate:** **100%** (0 Failures, 0 Errors, 0 Skipped)
* **Core Business-Logic Line Coverage (42 measured classes):** **84.0%** (`1,348 / 1,605` lines)
* **Core Business-Logic Branch Coverage:** **64.6%** (`562 / 870` branches)

| Package Name | Measured Classes | Line Coverage | Lines Covered / Total | Branch Coverage |
| :--- | :---: | :---: | :---: | :---: |
| `com.trackit.dao` | 6 | **93.2%** | 247 / 265 | **61.1%** |
| `com.trackit.controller.report` | 8 | **89.4%** | 311 / 348 | **62.3%** |
| `com.trackit.controller` | 11 | **86.2%** | 436 / 506 | **70.6%** |
| `com.trackit.controller.strategy` | 3 | **78.1%** | 75 / 96 | **62.5%** |
| `com.trackit.exception` | 4 | **75.0%** | 12 / 16 | **100.0%** |
| `com.trackit.model` | 10 | **71.4%** | 267 / 374 | **61.4%** |
| **Core Business-Logic Average** | **42** | **84.0%** | **1,348 / 1,605** | **64.6%** |

---

## 📑 Milestone 3 Artifact Documentation Index

For complete evaluation and audit evidence, refer directly to the synchronized markdown artifacts in this repository:

| Artifact Document | Summary & Rubric Coverage |
| :--- | :--- |
| **[CODEBASE_AND_BUILD.md](./CODEBASE_AND_BUILD.md)** | 4-tier architecture breakdown, complete inventory (62 production classes), `ReportFileHelper` / DI details, and build/security defenses. |
| **[TEST_AND_VERIFICATION.md](./TEST_AND_VERIFICATION.md)** | Testing pyramid (133 tests), exact `jacoco.csv` metrics (84.0% line / 64.6% branch), and TDD bug-fix commit trail (`608cd0d`). |
| **[REFACTORING_AND_CI_EVIDENCE.md](./REFACTORING_AND_CI_EVIDENCE.md)** | Before/after evidence of 3 refactored code smells (`BudgetManager`, DAO DI + `calculateAverage()`, `ReportFileHelper`), fault-recovery proofs, and GitHub CI runs. |
| **[REPOSITORY_AND_PROCESS.md](./REPOSITORY_AND_PROCESS.md)** | GitFlow workflow, PR #1–#10 lifecycle trace between Shafiq & Niaz, peer-review fixes, and CI quality gates. |
| **[M3_SQA_EVIDENCE_SUMMARY.md](./M3_SQA_EVIDENCE_SUMMARY.md)** | SE431 GQM metrics with real project data, M1–M3 updated Risk Register, CAPA closure matrix, and RTM traceability. |
| **[M3_DEMO_AND_QA_GUIDE.md](./M3_DEMO_AND_QA_GUIDE.md)** | Live demo runbook and module-by-module Q&A defense talking points for Shafiq Hussain & Niaz Ali. |
| **[AI_USAGE_LOG.md](./AI_USAGE_LOG.md)** | Continuous AI Usage Log covering Milestones 2 & 3 (Section 9 Academic Integrity compliance). |

---

## 🔒 Academic Integrity & Defense Commitment
All source code, test cases, and architectural designs committed to this repository were developed, reviewed, and verified by Shafiq Hussain and Niaz Ali. Both team members have independently defended and verified all design patterns, concurrency locks, and algorithmic implementations.
