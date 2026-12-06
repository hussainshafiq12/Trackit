# Milestone 3 Live Demo & Individual Q&A Defense Guide
**Project:** Trackit — Track Every Spend  
**Course:** SE423 – Software Construction and Development × SE431 – Software Quality Assurance (Fall 2026)  
**Team Members:** Shafiq Hussain (`2023643`) & Niaz Ali (`2023573`)  

---

## 1. Live Demo Runbook (Terminal Commands)

Execute these commands in order from the `Trackit/` repository root during the Milestone 3 evaluation:

### Step 1: Run Full Automated Test Suite & Generate JaCoCo Report
```bash
mvn clean test -Djava.awt.headless=true
```
*Expected Result:* `Tests run: 133, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS` in ~3–4 seconds).

### Step 2: Open Live JaCoCo Coverage Report in Browser
```bash
open target/site/jacoco/index.html
```
*Highlight:* Core business-logic coverage is **84.0% lines (`1,348/1,605`)** and **64.6% branches (`562/870`)**.

### Step 3: Launch Desktop GUI Application
```bash
mvn compile exec:java -Dexec.mainClass="com.trackit.Main"
```
*Live Feature Walkthrough Checklist:*
1. Register/Sign in via `SignupView` / `LoginView` (`AuthenticationController`).
2. Add, edit, and undo/redo a personal expense (`Command` + `UndoManager`).
3. Configure monthly & category budget thresholds and observe live `WARNING` (80%) / `EXCEEDED` (100%) visual bars (`BudgetProgressPanel`).
4. Open `ModernFilterDialog` to filter by date range, category, amount bounds, and keyword (`ExpenseSearchCriteria.Builder`).
5. Create a group expense using `Equal`, `Percentage`, or `Weighted` splits and run `SettlementOptimizer` (Min-Cash-Flow).
6. Export reports asynchronously to **CSV, JSON, and HTML** (`ReportFactory` + `CompletableFuture`).

---

## 2. Individual Q&A Defense Talking Points

### **Shafiq Hussain (`2023643`) — Lead Developer / Integrator**
* **Owned Construction Modules (1, 2, 4, 6):**
  * **Command Pattern (`UndoManager`, `Add/Edit/DeleteExpenseCommand`):** Explain stack reversal semantics and the M3 `"%. 2f"` defect fix (`608cd0d`).
  * **Builder & Filter Predicate (`ExpenseSearchCriteria.Builder`, `ExpenseFilterPredicate`):** Explain immutability of built queries and boundary-inclusive date checks (`!date.isBefore(startDate)`).
  * **Factory & Async Export (`ReportFactory`, `ReportGenerator`, `ReportFileHelper`):** Explain why `ReportFileHelper.writeUtf8File()` eliminated duplicated `FileWriter` / `System.err` code across 5 generators and how `ASYNC_REPORT_POOL` isolates I/O off the Swing EDT.
  * **CI/CD & Integration:** Explain `.github/workflows/ci.yml` JDK 17 workflow, `9fb8b00` rate-limit fix, and `--no-ff` GitFlow merge discipline.
* **Owned SE431 SQA Deliverables:** Final IEEE 730 SQAP assembly, RTM end-to-end verification, SCM/CI quality-gate mapping, and final coverage report (`TEST_AND_VERIFICATION.md`).

### **Niaz Ali (`2023573`) — Co-Developer / Persistence & Quality Measurement Lead**
* **Owned Construction Modules (3, 5):**
  * **Strategy & Min-Cash-Flow (`SplitStrategy`, `GroupController`, `SettlementOptimizer`):** Explain OCP/LSP interchangeability across `Equal`, `Percentage`, and `WeightedSplitStrategy`, and greedy maximum-creditor/maximum-debtor pairing.
  * **Singleton & Concurrency Locking (`DatabaseManager`, `ReentrantReadWriteLock`):** Explain double-checked locking with `volatile`, `readLock`/`writeLock` semantics, atomic `.tmp` replacement, `finally` unlock guarantees, and M3 fault-recovery tests (corrupt stream + unserializable error + 16-thread `CyclicBarrier`).
  * **TDD & SOLID Refactoring (`PR #8` & `PR #9`):** Explain adding tests for 0%-covered core modules, extracting `filterExpensesForMonth()` + encapsulating `BudgetStatus`, adding DAO constructor DI (`ExpenseManager`, `BudgetManager`, `AuthenticationController`), and eliminating redundant disk reloads in `calculateAverage()`.
* **Owned SE431 SQA Deliverables:** GQM Measurement Program (real M2 $\rightarrow$ M3 coverage & CI pass data), continuous Risk Register (`RSK-01`..`RSK-05`), and CAPA Closure audit (`CAPA-01`..`CAPA-05`).
