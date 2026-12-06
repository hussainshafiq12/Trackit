# Refactoring, Concurrency Robustness & CI Evidence Report
**Project:** Trackit — Track Every Spend  
**Course:** SE423 – Software Construction and Development (Fall 2026)  
**Deliverable Category:** Code-Smell Remediation, Concurrency & CI Proof (Milestone 3)  
**Authors:** Shafiq Hussain (Reg: 2023643) & Niaz Ali (Reg: 2023573)  
**Instructor:** Dr. Mian Muaz Razaq, GIKI  

---

## 1. Code-Smell Remediation (Before / After Evidence)

All three structural code smells below were identified, refactored across Milestone 3 (`PR #9`), and verified with zero regressions across the full 133-test JUnit 5 suite.

### Code Smell #1: Duplicated Month-Filter Predicate & Exposed Mutable Status Fields (`BudgetManager.java`, `BudgetProgressPanel.java`)
* **Problem (Before):**
  * `BudgetManager.calculateMonthlySpending()` and `BudgetManager.calculateCategorySpending()` duplicated identical `LocalDate.now()` month/year extraction and stream `.filter(...)` predicates.
  * `BudgetStatus` and `CategoryBudgetStatus` exposed `public final` fields directly (including the raw `categorySpending` map), allowing external callers to bypass encapsulation or mutate status maps.
* **Before Snippet:**
  ```java
  public double calculateMonthlySpending(String username, ArrayList<Expense> expenses) {
      LocalDate now = LocalDate.now();
      int currentMonth = now.getMonthValue();
      int currentYear = now.getYear();
      return expenses.stream()
          .filter(e -> e.getDate().getMonthValue() == currentMonth && e.getDate().getYear() == currentYear)
          .mapToDouble(Expense::getAmount).sum();
  }
  public static class BudgetStatus {
      public final Budget budget;
      public final double totalSpent;
      public final Map<String, Double> categorySpending;
  ```
* **After Fix (Commits `f488142`, `d09fa3e`, `5741631`):**
  * Extracted shared null-safe `filterExpensesForMonth(List<Expense>, YearMonth)` helper reused by both calculation methods (DRY + deterministic testing).
  * Converted `BudgetStatus` and `CategoryBudgetStatus` fields to `private final` behind accessor getters, returning `Collections.unmodifiableMap(...)` from `getCategorySpending()` and `getCategoryStatuses()`, and updated `BudgetProgressPanel.java` accordingly.
* **After Snippet:**
  ```java
  public List<Expense> filterExpensesForMonth(List<Expense> expenses, YearMonth targetMonth) {
      if (expenses == null || targetMonth == null) return Collections.emptyList();
      return expenses.stream()
          .filter(e -> e != null && e.getDate() != null
              && e.getDate().getMonthValue() == targetMonth.getMonthValue()
              && e.getDate().getYear() == targetMonth.getYear())
          .collect(Collectors.toList());
  }
  ```

---

### Code Smell #2: Hard-Coded DAO Coupling (DIP Violation) & Redundant Disk Read (`ExpenseManager.java`, `BudgetManager.java`, `AuthenticationController.java`)
* **Problem (Before):**
  * Business controllers hardcoded `new ExpenseDAO()`, `new BudgetDAO()`, and `new UserDAO()` inside zero-argument constructors, preventing isolated mock/test-double injection (violating Dependency Inversion).
  * `ExpenseManager.calculateAverage(String username)` loaded `getAllExpenses(username)` twice sequentially—once into a local `ArrayList`, then a second time via `calculateTotal(username)`.
* **After Fix (Commits `87c1458`, `0209f14`, `bc978b0`):**
  * Added Dependency Injection constructors `ExpenseManager(ExpenseDAO)`, `BudgetManager(BudgetDAO)`, and `AuthenticationController(UserDAO)` with `Objects.requireNonNull(...)` guards, delegating cleanly from default zero-arg constructors (`this(new ...DAO())`).
  * Rewrote `ExpenseManager.calculateAverage()` to compute the sum directly from its single loaded expense list.

---

### Code Smell #3: Duplicated Report File-I/O + `System.err` & Generic Exceptions (`AuthenticationController.java`, 5 `ReportGenerator` Implementations)
* **Problem (Before):**
  * All five report generators (`PersonalReportGenerator`, `GroupReportGenerator`, `CsvReportGenerator`, `JsonReportGenerator`, `HtmlReportGenerator`) duplicated `BufferedWriter` try-catch blocks with raw `System.err.println(...)` output.
  * `AuthenticationController.registerUser()` and `hashPassword()` threw generic `IllegalArgumentException` and `RuntimeException` rather than Trackit's domain exception hierarchy (`ValidationException`, `TrackitException`).
* **After Fix (Commits `bc978b0`, `bdd047e`, `42e9ae6`):**
  * Extracted shared utility [`ReportFileHelper.writeUtf8File(...)`](src/main/java/com/trackit/controller/report/ReportFileHelper.java) with explicit `StandardCharsets.UTF_8` encoding and structured `java.util.logging.Logger` diagnostics across all five report generators.
  * Migrated `AuthenticationController` checks to `ValidationException`, enforced `StandardCharsets.UTF_8` in SHA-256 hashing, and wrapped crypto algorithm errors in `TrackitException`.

---

## 2. Concurrency & Fault-Tolerance Verification (`PR #7`)

1. **Corrupted Stream Recovery (`DatabaseManagerTest.testCorruptedDiskStreamRecoveryWithoutLockLeak`):**
   * Writes malformed binary bytes to an isolated temporary `.dat` file, clears in-memory cache, calls `loadData(...)`, verifies graceful `null` fallback without crashing, and confirms subsequent `readLock`/`writeLock` operations remain unblocked.
2. **WriteLock Cleanup on Persistence Failure (`DatabaseManagerTest.testWriteLockReleasedAfterSerializationFailure`):**
   * Verifies `DataPersistenceException` inside `saveData()` unlocks `writeLock` cleanly in the `finally` block so background threads on an `ExecutorService` can read and write immediately with zero deadlock.
3. **Async Worker Failure Handling (`AsyncReportTest.testAsyncSaveInvalidPathHandlesFailureGracefully`, `testAsyncSaveNullOrBlankPathReturnsFalse`):**
   * Verifies `CompletableFuture<Boolean>` resolves cleanly to `false` on unwritable/null paths while keeping `ASYNC_REPORT_POOL` healthy for subsequent exports.
4. **High-Contention Barrier Test (`DatabaseManagerTest.testBarrierSynchronizedReadWriteContention`):**
   * Synchronizes 16 threads (8 writers + 8 readers) behind a `CyclicBarrier`, confirming zero lost updates, zero race anomalies, and bounded execution time.

---

## 3. GitHub Actions CI/CD Pipeline Evidence

The automated workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs `mvn -B clean test -Djava.awt.headless=true` on JDK 17 (`temurin`, `ubuntu-latest`) on every `push` and `pull_request` to `develop`, `main`, and `feature/**`, uploading both Surefire XML reports and JaCoCo coverage bundles.

| CI Run ID | Trigger Event | Branch / PR | Outcome | Scope Verified |
| :--- | :--- | :--- | :---: | :--- |
| **`47621113206`** | `push` | `feature/m3-ci-concurrency` | **Success** | Initial CI pipeline + 115 tests |
| **`47621207143`** | `pull_request` | PR #7 (`feature/m3-ci-concurrency`) | **Success** | Concurrency & fault recovery checks |
| **`47624076096`** | `push` | `feature/m3-tdd-core-tests` | **Success** | 130 tests + CI prefix fix (`9fb8b00`) |
| **`47624079186`** | `pull_request` | PR #8 (`feature/m3-tdd-core-tests`) | **Success** | Core TDD suite + JaCoCo 83.2% |
| **`47624270430`** | `push` | `develop` (post PR #8 merge) | **Success** | Integrated `develop` baseline |
| **`47625130989`** | `push` | `feature/m3-solid-refactoring` | **Success** | 133 tests + 3 refactored code smells |
| **`47625164011`** | `pull_request` | PR #9 (`feature/m3-solid-refactoring`) | **Success** | DI + `ReportFileHelper` regression |
| **`47626170635`** | `push` | `develop` (post PR #9 merge) | **Success** | Full Milestone 3 code baseline |
