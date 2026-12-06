package com.trackit.controller;

import com.trackit.dao.DatabaseManager;
import com.trackit.model.Expense;
import com.trackit.model.RecurringExpense;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RecurringExpenseManager & RecurringExpenseDAO Unit Tests")
class RecurringExpenseManagerTest {

    private static final String TEST_USER = "recurring_unit_user";
    private ExpenseManager expenseManager;
    private RecurringExpenseManager recurringManager;

    @BeforeEach
    void setUp() {
        expenseManager = new ExpenseManager();
        expenseManager.clearAllExpenses(TEST_USER);
        DatabaseManager.getInstance().deleteData("recurring_" + TEST_USER);
        recurringManager = new RecurringExpenseManager(expenseManager);
    }

    @AfterEach
    void tearDown() {
        expenseManager.clearAllExpenses(TEST_USER);
        DatabaseManager.getInstance().deleteData("expenses_" + TEST_USER);
        DatabaseManager.getInstance().deleteData("recurring_" + TEST_USER);
    }

    @Test
    @DisplayName("Should add, update, toggle active state, and delete recurring expenses via DAO")
    void testCrudAndToggleRecurringExpense() {
        RecurringExpense gym = new RecurringExpense(
                TEST_USER, "HEALTH", 40.0, "Gym Membership",
                RecurringExpense.RecurrenceType.MONTHLY, 0, LocalDate.now());
        recurringManager.addRecurringExpense(gym);

        ArrayList<RecurringExpense> loaded = recurringManager.getRecurringExpenses(TEST_USER);
        assertEquals(1, loaded.size());
        assertTrue(loaded.get(0).isActive());

        gym.setAmount(45.0);
        recurringManager.updateRecurringExpense(gym);
        assertEquals(45.0, recurringManager.getRecurringExpenses(TEST_USER).get(0).getAmount(), 0.001);

        recurringManager.toggleRecurringExpense(TEST_USER, gym.getId());
        assertFalse(recurringManager.getRecurringExpenses(TEST_USER).get(0).isActive());

        recurringManager.deleteRecurringExpense(TEST_USER, gym.getId());
        assertTrue(recurringManager.getRecurringExpenses(TEST_USER).isEmpty());
    }

    @Test
    @DisplayName("Should generate missed occurrences for due active rules and skip inactive rules")
    void testProcessDueRecurringExpenses() {
        LocalDate tenDaysAgo = LocalDate.now().minusDays(10);
        RecurringExpense dueWeekly = new RecurringExpense(
                TEST_USER, "UTILITIES", 25.0, "Weekly Parking",
                RecurringExpense.RecurrenceType.WEEKLY, 0, tenDaysAgo);
        RecurringExpense paused = new RecurringExpense(
                TEST_USER, "ENTERTAINMENT", 15.0, "Paused Sub",
                RecurringExpense.RecurrenceType.WEEKLY, 0, tenDaysAgo);
        paused.setActive(false);

        recurringManager.addRecurringExpense(dueWeekly);
        recurringManager.addRecurringExpense(paused);

        int generatedCount = recurringManager.processDueRecurringExpenses(TEST_USER);
        assertEquals(1, generatedCount, "Only active due recurring rule should generate an occurrence");

        ArrayList<Expense> expenses = expenseManager.getAllExpenses(TEST_USER);
        assertEquals(1, expenses.size());
        assertEquals(25.0, expenses.get(0).getAmount(), 0.001);
        assertEquals("Weekly Parking", expenses.get(0).getDescription());
    }
}
