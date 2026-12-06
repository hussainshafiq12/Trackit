package com.trackit.controller;

import com.trackit.controller.report.ReportFileHelper;
import com.trackit.dao.BudgetDAO;
import com.trackit.dao.DatabaseManager;
import com.trackit.dao.ExpenseDAO;
import com.trackit.dao.UserDAO;
import com.trackit.model.Budget;
import com.trackit.model.Expense;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SOLID Refactoring & Dependency Injection Regression Tests")
class RefactoringRegressionTest {

    private static final String TEST_USER = "refactor_di_user";

    @AfterEach
    void tearDown() {
        new ExpenseDAO().clearAllExpenses(TEST_USER);
        new BudgetDAO().deleteBudget(TEST_USER);
        DatabaseManager.getInstance().deleteData("expenses_" + TEST_USER);
    }

    @Test
    @DisplayName("Controllers should reject null DAOs in DI constructors and work cleanly when injected")
    void testDependencyInjectionConstructors() {
        assertThrows(NullPointerException.class, () -> new ExpenseManager(null));
        assertThrows(NullPointerException.class, () -> new BudgetManager(null));
        assertThrows(NullPointerException.class, () -> new AuthenticationController(null));

        ExpenseManager em = new ExpenseManager(new ExpenseDAO());
        BudgetManager bm = new BudgetManager(new BudgetDAO());
        AuthenticationController ac = new AuthenticationController(new UserDAO());

        em.addExpense(TEST_USER, new Expense("FOOD", 30.0, "Lunch", LocalDate.now(), TEST_USER));
        em.addExpense(TEST_USER, new Expense("FOOD", 70.0, "Dinner", LocalDate.now(), TEST_USER));
        assertEquals(50.0, em.calculateAverage(TEST_USER), 0.001);

        bm.saveBudget(new Budget(TEST_USER, 500.0));
        assertEquals(500.0, bm.getBudget(TEST_USER).getMonthlyBudget(), 0.001);
        assertFalse(ac.userExists("nonexistent_di_user"));
    }

    @Test
    @DisplayName("BudgetManager.filterExpensesForMonth and BudgetStatus defensive map should protect invariants")
    void testBudgetMonthFilterAndDefensiveEncapsulation() {
        BudgetManager bm = new BudgetManager();
        assertTrue(bm.filterExpensesForMonth(null, YearMonth.now()).isEmpty());
        assertTrue(bm.filterExpensesForMonth(new ArrayList<>(), null).isEmpty());

        List<Expense> mixed = new ArrayList<>();
        LocalDate target = LocalDate.of(2026, 4, 15);
        mixed.add(new Expense("FOOD", 25.0, "April", target, TEST_USER));
        mixed.add(new Expense("FOOD", 80.0, "March", target.minusMonths(1), TEST_USER));

        List<Expense> filtered = bm.filterExpensesForMonth(mixed, YearMonth.of(2026, 4));
        assertEquals(1, filtered.size());
        assertEquals(25.0, filtered.get(0).getAmount(), 0.001);

        BudgetManager.BudgetStatus status = bm.getBudgetStatus(TEST_USER, new ArrayList<>(mixed));
        assertThrows(UnsupportedOperationException.class,
                () -> status.getCategorySpending().put("HACK", 999.0));
    }

    @Test
    @DisplayName("ReportFileHelper should write UTF-8 files cleanly and return false for invalid paths")
    void testReportFileHelperUtility() throws Exception {
        Logger log = Logger.getLogger(RefactoringRegressionTest.class.getName());
        assertFalse(ReportFileHelper.writeUtf8File(null, "data", log, "Test Report"));
        assertFalse(ReportFileHelper.writeUtf8File("   ", "data", log, "Test Report"));
        assertFalse(ReportFileHelper.writeUtf8File("target/nonexistent_helper_dir/out.txt", "data", log, "Test Report"));

        String path = "target/report_file_helper_test.txt";
        assertTrue(ReportFileHelper.writeUtf8File(path, "UTF-8 Content ✓", log, "Test Report"));
        File f = new File(path);
        assertTrue(f.exists());
        assertEquals("UTF-8 Content ✓", Files.readString(f.toPath()));
        f.delete();
    }
}
