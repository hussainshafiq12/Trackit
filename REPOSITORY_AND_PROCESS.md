# Repository and Process Artifact Report
**Project:** Trackit — Track Every Spend  
**Course:** SE423 – Software Construction and Development (Fall 2026)  
**Deliverable Category:** Repository & Process Artifacts (Milestone 3 Final)  
**Authors:** Shafiq Hussain (Reg: 2023643) & Niaz Ali (Reg: 2023573)  
**Instructor:** Dr. Mian Muaz Razaq, GIKI  
**Repository:** [github.com/hussainshafiq12/Trackit](https://github.com/hussainshafiq12/Trackit)  

---

## 1. GitFlow Branching Strategy

The Trackit engineering team enforced a strict **GitFlow branching model** throughout Milestone 2 to maintain code stability, prevent merge anomalies, and isolate experimental features:

```
[main] ─────────────────────●─────────────────────────────● (Release Tags: v0.2.0-m2 -> v1.0.0-m3)
                            ▲                             ▲
                            │ (PR #6 M2)                  │ (PR #10 M3 Final Release)
[develop] ───●──●──●──●──●──┴──●──────●──────●──────●─────● (Integrated Baseline)
             ▲  ▲  ▲  ▲  ▲     ▲      ▲      ▲      ▲
             │  │  │  │  │     │      │      │      │
[M2 PRs] ────┴──┴──┴──┴──┘     │      │      │      │
[M3 PRs] ──────────────────────┴[PR7]─┴[PR8]─┴[PR9]─┴[Docs]
```

* **`main` Branch:** Protected production branch containing stable, tagged release milestones (`v0.1.0-m1`, `v0.2.0-m2`, `v1.0.0-m3`). Direct commits to `main` are strictly forbidden.
* **`develop` Branch:** Primary integration branch where verified features are aggregated following successful peer review and automated CI build validation.
* **`feature/*` Branches:** Short-lived branches dedicated to individual modules or capabilities, preserving full incremental TDD/refactoring commit trails without squash-merging (`feature/m3-ci-concurrency`, `feature/m3-tdd-core-tests`, `feature/m3-solid-refactoring`).

---

## 2. Commit Conventions & Discipline

Every commit follows the **Conventional Commits** specification (`<type>(<scope>): <subject>`), ensuring an attributable and semantically traceable history:

* `feat(<module>):` Introduction of a new functional capability or design pattern.
* `fix(<module>):` Correction of a defect or edge-case failure.
* `test(<module>):` Introduction or modification of automated unit/integration tests.
* `refactor(<module>):` Code structural reorganization without altering observable behavior.
* `docs(<module>):` Documentation updates, markdown reports, or architectural diagrams.

---

## 3. Milestone 2 Pull Request Lifecycle Summary

All cross-module integrations during Milestone 2 were executed via formal, peer-reviewed Pull Requests:

| PR # | Title / Scope | Author | Reviewer | Commits | Status | Merge Target |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| **#1** | Core Architecture, Command Pattern, Report Factory | Shafiq | Niaz Ali | 15 | **Merged** | `develop` |
| **#2** | Backend Logic, Split Strategies, Settlement Optimizer | Niaz Ali | Shafiq | 12 | **Merged** | `develop` |
| **#3** | Advanced Financial Analytics, Budget Alerts | Shafiq | Niaz Ali | 9 | **Merged** | `develop` |
| **#4** | Min-Cash-Flow Optimization, Path Traversal Security | Niaz Ali | Shafiq | 8 | **Merged** | `develop` |
| **#5** | Multi-Criteria Search, HTML Export, Filter Dialog | Shafiq | Niaz Ali | 12 | **Merged** | `develop` |
| **#6** | Milestone 2 Baseline Release (`v0.2.0-m2`) | Shafiq | Niaz Ali | Merge | **Merged** | `main` |

### Milestone 3 Pull Request Lifecycle Summary

| PR # | Title / Scope | Author | Reviewer | Commits | Status | Merge Target |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| **#7** | CI/CD Pipeline & Concurrency Robustness Verification | Shafiq | Niaz Ali | 9 | **Merged** | `develop` |
| **#8** | Core TDD Test Suite (Commands, Budget, Auth, DAO) & Bug Fix | Niaz Ali | Shafiq | 10 | **Merged** | `develop` |
| **#9** | Code-Smell Remediation & SOLID Refactoring (`Budget`, DI, `ReportFileHelper`) | Niaz Ali | Shafiq | 10 | **Merged** | `develop` |
| **#10** | Final M3 Documentation Sync & `v1.0.0-m3` Release | Shafiq | Niaz Ali | 8 | **Final Release** | `main` |

---

## 4. Peer Review Inspection Logs & Code Fixes

Peer reviews were conducted with substantive technical rigor rather than superficial approvals. Two notable examples evidence genuine defect discovery and remediation:

### Example A: Path Traversal Security Vulnerability Catch (PR #4)
* **Reviewer Finding (Shafiq Hussain):**  
  > *"In `DatabaseManager.exportToFile()`, the filename provided by the user is directly appended to the output folder path. An attacker or malicious path string (`../../etc/`) could write outside the application sandbox."*
* **Remediation Implemented (Niaz Ali):**  
  Refactored path resolution using canonical file checks:
  ```java
  File target = new File(baseDir, sanitizedFileName).getCanonicalFile();
  if (!target.getPath().startsWith(baseDir.getCanonicalPath())) {
      throw new SecurityException("Directory traversal attempt detected.");
  }
  ```
* **Status:** Verified and re-approved prior to merging.

### Example B: Start Date Inclusivity & HTML Entity Sanitization (PR #5)
* **Reviewer Finding (Niaz Ali):**  
  > *"In `ExpenseFilterPredicate`, expenses occurring on the exact start date are rejected because of a strict `isAfter()` comparison. Furthermore, titles containing `<` or `>` in `HtmlReportGenerator` cause layout rendering defects."*
* **Remediation Implemented (Shafiq Hussain):**  
  Updated comparison to include boundary dates (`!expenseDate.isBefore(startDate)`) and introduced character entity replacement (`&amp;`, `&lt;`, `&gt;`). Added 3 new regression tests in `ExpenseFilterPredicateTest.java` and `HtmlReportTest.java`.
* **Status:** Re-tested with 100% pass rate and merged into `develop`.

### Example C: Concurrency Bug & CI Rate-Limit Catch (M3 PR #8 & PR #9)
* **Defect Catch during TDD (`PR #8`):** Writing `ExpenseCommandsTest` uncovered a real runtime formatting defect in `DeleteExpenseCommand.getDescription()` (`"%. 2f"` invalid whitespace specifier), fixed in commit `608cd0d`.
* **CI & Encapsulation Review (`PR #8` & `PR #9`):** Removed redundant `jacoco:report` CLI prefix scan triggering Maven Central `429` rate limits (`9fb8b00`), and updated `BudgetProgressPanel.java` line 40 to consume `budgetStatus.getBudget()` after field encapsulation (`5741631`).

---

## 5. Branch Protection & CI Quality Gates

To protect the integrity of `develop` and `main`, the repository enforces:
1. **Required Peer Review:** All feature merges (`#1–#10`) undergo cross-review between Shafiq Hussain (`hussainshafiq12`) and Niaz Ali (`NiazAli573`).
2. **Automated GitHub Actions Verification (`.github/workflows/ci.yml`):** Executes `mvn -B clean test -Djava.awt.headless=true` (133 tests + JaCoCo artifact publishing) automatically on every push and pull request.
3. **No-Squash `--no-ff` Merge History:** Preserves every atomic TDD, refactoring, and documentation commit alongside author attribution for instructor evaluation.

---

## 6. Milestone 3 Final Release Completion

All Milestone 3 technical goals—GitHub Actions CI/CD, concurrency fault-tolerance tests, 84.0% core JaCoCo coverage across 133 tests, 3 documented before/after code-smell refactorings, and synchronized final documentation—are integrated into `develop` and promoted to `main` via **PR #10 (`v1.0.0-m3`)**.
