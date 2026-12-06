# Trackit — Track Every Spend

### Offline-First Desktop Financial Management & Shared Expense Suite

**Course:** SE423 – Software Construction and Development × SE431 – Software Quality Assurance (Fall 2026)  
**Institution:** Ghulam Ishaq Khan Institute of Engineering Sciences and Technology (GIKI)  
**Instructor:** Dr. Mian Muaz Razaq  
**Repository:** [github.com/hussainshafiq12/Trackit](https://github.com/hussainshafiq12/Trackit)  
**Release:** **Milestone 3 (`v1.0.0-m3`)** — Integrated System, TDD, SOLID Refactoring, Modern FinTech UI & CI/CD Verification

---

## 1. What Trackit Is

**Trackit** is a cross-platform Java 17 desktop financial management application built with Swing and a zero-dependency standard-library runtime. It lets individuals and groups record daily expenses, attach receipt images, split shared bills fairly, enforce monthly and category budgets with threshold alerts, schedule recurring payments, visualize spending trends, and export reports asynchronously without requiring an internet connection or external database server.

The codebase follows an acyclic **4-tier layered architecture** designed for strict separation of concerns, high unit-testability, thread-safe local persistence, and clean FinTech usability.

---

## 2. Features & Functional Breakdown

### 1. User Accounts & Local Authentication
* **Offline Sign-Up & Sign-In** (`LoginView`, `SignupView`, `AuthenticationController`): Create local user profiles stored cleanly on disk.
* **Security & Validation**: Passwords are hashed with UTF-8 salted SHA-256 (`User`, `SecurityPasswordTest`), empty/duplicate inputs are blocked with structured validation messages, and Enter-key submission triggers sign-in directly.

### 2. Personal Expense Tracking & Transactional Undo
* **Dashboard & Ledger Views** (`ModernMainDashboard`, `PersonalPanel`): Live KPI cards for **Total Expenses**, **This Month**, **This Week**, and **Transactions**, paired with a flat, pill-badged transaction table.
* **Add, Edit & Delete Expenses** (`AddExpenseForm`, `ExpenseManager`): Record expenses with category, amount, description, date, and optional receipt image attachment (`ReceiptViewerDialog`).
* **Command Undo Stack** (`UndoManager`, `AddExpenseCommand`, `EditExpenseCommand`, `DeleteExpenseCommand`): Every create/update/delete action is pushed onto an undo history stack so mistakes can be rolled back cleanly in one click.

### 3. Quick & Multi-Criteria Filtering
* **Toolbar Filters**: Instant filtering by **Category** and **Time Period** (`All Time`, `This Month`, `This Week`, `Today`), plus one-click reset and amount sorting (`PersonalPanel`).
* **Advanced Multi-Criteria Search** (`ModernFilterDialog`, `ExpenseSearchCriteria.Builder`, `ExpenseFilterPredicate`): Filter across inclusive start/end dates (`YYYY-MM-DD`), specific categories, minimum/maximum dollar bounds, and description keywords simultaneously.

### 4. Budgets & Automated Threshold Alerts
* **Overall & Category Budgets** (`BudgetSettingsDialog`, `BudgetManager`): Configure a monthly total spending cap and per-category spending limits.
* **Real-Time Progress Tracking** (`BudgetProgressPanel`): Visual progress indicators automatically evaluate spending percentages against three alert states:
  * **Normal (`< 80%`)**: Safe Emerald indicator.
  * **Warning (`80% – 99.9%`)**: Amber threshold warning.
  * **Exceeded (`>= 100%`)**: Red over-budget breach alert.

### 5. Recurring Expense Scheduling
* **Automated Due Generation** (`RecurringExpenseManager`, `RecurringExpense`): Mark recurring expenses (`DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`); on dashboard startup, due occurrences are generated automatically and persisted without manual re-entry.

### 6. Visual Analytics & Summary Insights
* **4-Panel Analytics View** (`ChartsDashboardPanel`): Custom anti-aliased `Graphics2D` data visualizations for:
  1. **Category Distribution** (proportional pie chart with percentage legend)
  2. **Top 5 Categories** (ranked horizontal bar chart)
  3. **Monthly Spending Trend** (line chart across months)
  4. **Quick Summary** (Total, Average Transaction, Highest Expense, and Transaction Count)

### 7. Group Cost Splitting & Debt Optimization
* **Flexible Split Strategies** (`GroupPanel`, `SplitExpenseDialog`, `SplitDetailsDialog`, `SplitStrategy`): Partition shared group expenses using three interchangeable strategies:
  * **Equal Split** (`EqualSplitStrategy`)
  * **Percentage Split** (`PercentageSplitStrategy`)
  * **Weighted / Share Split** (`WeightedSplitStrategy`)
* **Minimum Cash-Flow Settlement** (`SettlementOptimizer`, `SettlementDialog`): Computes the minimal set of peer-to-peer transfers required to settle all group balances cleanly.

### 8. Asynchronous Multi-Format Report Export
* **Non-Blocking Export Engine** (`ReportFactory`, `ReportGenerator`, `ReportFileHelper`): Generates and writes reports on background worker threads via `CompletableFuture.supplyAsync()` while keeping the Swing UI responsive and reporting completion via `SwingUtilities.invokeLater()`.
* **Supported Formats**:
  * **TXT** (`PersonalReportGenerator`, `GroupReportGenerator`)
  * **CSV** (`CsvReportGenerator`)
  * **JSON** (`JsonReportGenerator`)
  * **HTML** (`HtmlReportGenerator`, including HTML entity escaping for untrusted text fields)

### 9. Modern FinTech UI & Vector Iconography
* **Unified Theme System** (`UITheme`, `IconFactory`): Warm Alabaster canvas (`#F6F8FA`), Deep Obsidian sidebar (`#111827`) with active view indicator bar, Rich Emerald (`#059669`) primary actions, flat borderless table headers, category/type pill renderers, and crisp anti-aliased `Graphics2D` stroke icons across all dialogs and panels (no broken OS emoji glyphs).

---

## 3. Architecture & Design Patterns

```
+--------------------------------------------------------------------------+
|                     1. PRESENTATION TIER (Swing GUI)                     |
| ModernMainDashboard | PersonalPanel | ChartsDashboardPanel | IconFactory |
| UITheme | BudgetProgressPanel | ModernFilterDialog | AddExpenseForm      |
+--------------------------------------------------------------------------+
                                     | (Dispatches via Facade)
                                     v
+--------------------------------------------------------------------------+
|                  2. CONTROLLER & ORCHESTRATION TIER                      |
| ExpenseManager (Facade) | UndoManager (Command) | ReportFactory (Factory)  |
| GroupController | SettlementOptimizer | ExpenseFilterPredicate           |
+--------------------------------------------------------------------------+
                                     | (Applies Domain Invariants)
                                     v
+--------------------------------------------------------------------------+
|                        3. DOMAIN MODEL TIER                              |
| Expense (Immutable) | Budget | User | ExpenseCategory | Receipt          |
| ExpenseSearchCriteria (Builder) | SplitStrategy Family | SplitDetail     |
+--------------------------------------------------------------------------+
                                     | (Guarded by ReentrantReadWriteLock)
                                     v
+--------------------------------------------------------------------------+
|                     4. FILE PERSISTENCE & DAO TIER                       |
| DatabaseManager (Singleton) | ExpenseDAO | BudgetDAO | UserDAO | GroupDAO|
+--------------------------------------------------------------------------+
```

| Pattern | Category | Implementation & Purpose |
| :--- | :--- | :--- |
| **Singleton** | Creational | `DatabaseManager` serializes/deserializes `.dat` storage safely with double-checked locking, `volatile` reference, path-traversal guards, and `ReentrantReadWriteLock`. |
| **Factory Method** | Creational | `ReportFactory` instantiates `PersonalReportGenerator`, `GroupReportGenerator`, `CsvReportGenerator`, `JsonReportGenerator`, and `HtmlReportGenerator`. |
| **Builder** | Creational | `ExpenseSearchCriteria.Builder` constructs immutable filter criteria cleanly with fluent chaining and default bounds. |
| **Facade** | Structural | `ExpenseManager` and `GroupController` decouple the Swing GUI from DAO storage, locking, and validation details. |
| **Strategy** | Behavioral | `SplitStrategy` supports runtime switching across `EqualSplitStrategy`, `PercentageSplitStrategy`, and `WeightedSplitStrategy`. |
| **Command** | Behavioral | `Command` & `UndoManager` encapsulate `AddExpenseCommand`, `EditExpenseCommand`, and `DeleteExpenseCommand` for transactional Undo/Redo. |

### Concurrency & Thread-Safety Strategy
* **Background Export Pool:** `ReportGenerator.generateAsync()` and `saveToFileAsync()` run disk I/O off the Swing Event Dispatch Thread using `CompletableFuture.supplyAsync()`, with structured `java.util.logging.Logger` error reporting.
* **Lock-Guarded Storage:** `DatabaseManager` isolates reads and writes with `ReentrantReadWriteLock` (`readLock()` for concurrent readers, exclusive `writeLock()` released in `finally` blocks, atomic `.tmp` swap writes, and corruption recovery).

---

## 4. How to Build, Test, and Run

### Prerequisites
* **Java Development Kit (JDK):** Version **17** or higher (`java -version`)
* **Apache Maven:** Version **3.8** or higher (`mvn -version`)
* **Desktop Environment:** macOS, Windows, or Linux with GUI support (tests run headlessly without a display)

### Step 1: Clone the Repository
```bash
git clone https://github.com/hussainshafiq12/Trackit.git
cd Trackit
```

### Step 2: Compile the Application
```bash
mvn clean compile
```

### Step 3: Launch the Trackit Desktop Application
Run directly from the compiled classes (works offline with zero extra Maven plugins):
```bash
java -cp target/classes com.trackit.Main
```

*(Alternatively, if Maven Central plugin resolution is available, you can compile and run in one step via `mvn compile exec:java -Dexec.mainClass="com.trackit.Main"`.)*

### Quick App Walkthrough Once Launched
1. **Create Account / Sign In:** Click **Don't have an account? Create one** on the login dialog to register a local user profile, then sign in.
2. **Add an Expense:** Click **+ Add Expense**, fill in Category, Amount, Description, and optionally attach a receipt image or mark it recurring.
3. **Filter & Undo:** Use the category/period dropdowns or **More Filters** for multi-criteria search; select a row to **Edit** or **Delete**, or click **Undo** to revert changes.
4. **Explore Sidebar Views:** Switch seamlessly between **Dashboard**, **My Expenses** (includes inline Budget Tracker), **Analytics**, **Budgets**, **Recurring**, and **Export Report** (`.txt`, `.csv`, `.json`, `.html`).

### Step 4: Run the Automated Test Suite & Generate Coverage Report
```bash
mvn -B clean test -Djava.awt.headless=true
```
* **Expected Outcome:** `Tests run: 133, Failures: 0, Errors: 0, Skipped: 0` across **29 test classes**.
* **Coverage Report:** JaCoCo writes HTML and CSV reports to `target/site/jacoco/index.html` and `target/site/jacoco/jacoco.csv`.

---

## 5. Project Structure & Team Ownership

```text
Trackit/
├── .github/workflows/ci.yml        # GitHub Actions headless CI build + JaCoCo artifacts
├── pom.xml                         # Maven configuration (JDK 17, JUnit 5.10.2, JaCoCo 0.8.11)
├── src/
│   ├── main/java/com/trackit/
│   │   ├── Main.java               # Swing EDT entry point
│   │   ├── controller/             # ExpenseManager, BudgetManager, UndoManager, commands, strategies, reports
│   │   ├── dao/                    # DatabaseManager + typed DAO classes
│   │   ├── exception/              # TrackitException hierarchy
│   │   ├── model/                  # Expense, Budget, User, ExpenseSearchCriteria, SplitDetail, Receipt
│   │   └── view/                   # ModernMainDashboard, UITheme, IconFactory, panels, dialogs
│   └── test/java/com/trackit/      # 29 JUnit 5 test classes (133 unit, concurrency, TDD & UI helper tests)
└── *.md                            # Milestone 3 engineering & SQA evidence documents
```

| Team Member | Reg No. | Role & Module Ownership |
| :--- | :---: | :--- |
| **Shafiq Hussain** | `2023643` | Lead Developer / Integrator — Presentation Tier (`UITheme`, `IconFactory`, `ModernMainDashboard`), Undo Engine, Search Builder/Predicate, Async `ReportFactory`, CI/CD |
| **Niaz Ali** | `2023573` | Co-Developer / Reviewer — Domain Models, Group Splitting (`SplitStrategy`), `SettlementOptimizer`, Thread-Safe Persistence (`DatabaseManager` / DAOs), TDD Expansion & Refactoring |

---

## 6. Automated Verification & Milestone 3 Documentation

* **Total Automated Tests:** **133** JUnit 5 Tests across **29** Test Classes (`100%` pass rate)
* **Core Business-Logic Line Coverage (42 measured classes):** **84.0%** (`1,348 / 1,605` lines)
* **Core Business-Logic Branch Coverage:** **64.6%** (`562 / 870` branches)

| Document | Contents |
| :--- | :--- |
| **[CODEBASE_AND_BUILD.md](./CODEBASE_AND_BUILD.md)** | Full 4-tier architecture, 63-class inventory, and build/security details |
| **[TEST_AND_VERIFICATION.md](./TEST_AND_VERIFICATION.md)** | Testing pyramid (133 tests), `jacoco.csv` coverage breakdown, and TDD bug-fix trail |
| **[REFACTORING_AND_CI_EVIDENCE.md](./REFACTORING_AND_CI_EVIDENCE.md)** | Before/after refactoring proofs, fault-recovery tests, and GitHub CI run logs |
| **[REPOSITORY_AND_PROCESS.md](./REPOSITORY_AND_PROCESS.md)** | GitFlow workflow, PR #1–#10 audit trail, and peer-review gate evidence |
| **[M3_SQA_EVIDENCE_SUMMARY.md](./M3_SQA_EVIDENCE_SUMMARY.md)** | SE431 GQM metrics, M1–M3 Risk Register, CAPA closure matrix, and RTM |
| **[M3_DEMO_AND_QA_GUIDE.md](./M3_DEMO_AND_QA_GUIDE.md)** | Live demo runbook and module-by-module Q&A preparation guide |
| **[AI_USAGE_LOG.md](./AI_USAGE_LOG.md)** | Continuous Academic Integrity & AI usage disclosure (Milestones 2 & 3) |
