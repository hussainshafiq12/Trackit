package com.trackit.controller;

import com.trackit.dao.BudgetDAO;
import com.trackit.model.Budget;
import com.trackit.model.Expense;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BudgetManager Calculations & Alert Threshold Tests")
class BudgetManagerTest {

    private static final String TEST_USER = "budget_unit_user";
    private BudgetManager budgetManager;
    private BudgetDAO budgetDAO;

    @BeforeEach
    void setUp() {
        budgetDAO = new BudgetDAO();
        budgetDAO.deleteBudget(TEST_USER);
        budgetManager = new BudgetManager();
    }

    @AfterEach
    void tearDown() {
        budgetDAO.deleteBudget(TEST_USER);
    }

    @Test
    @DisplayName("Should return default zero budget if missing and persist updated budget")
    void testGetAndSaveBudget() {
        Budget initial = budgetManager.getBudget(TEST_USER);
        assertNotNull(initial);
        assertEquals(0.0, initial.getMonthlyBudget(), 0.001);

        Budget configured = new Budget(TEST_USER, 1200.0);
        configured.setCategoryBudget("FOOD", 400.0);
        budgetManager.saveBudget(configured);

        Budget reloaded = budgetManager.getBudget(TEST_USER);
        assertEquals(1200.0, reloaded.getMonthlyBudget(), 0.001);
        assertEquals(400.0, reloaded.getCategoryBudget("FOOD"), 0.001);
    }

    @Test
    @DisplayName("Should calculate monthly and category totals only for current month expenses")
    void testMonthlyAndCategorySpending() {
        LocalDate now = LocalDate.now();
        LocalDate previousMonth = now.minusMonths(1);

        ArrayList<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense("FOOD", 150.0, "Groceries", now, TEST_USER));
        expenses.add(new Expense("FOOD", 50.0, "Dinner", now, TEST_USER));
        expenses.add(new Expense("TRANSPORTATION", 80.0, "Metro Pass", now, TEST_USER));
        expenses.add(new Expense("FOOD", 500.0, "Old Month Bill", previousMonth, TEST_USER));

        double monthlyTotal = budgetManager.calculateMonthlySpending(TEST_USER, expenses);
        assertEquals(280.0, monthlyTotal, 0.001);

        Map<String, Double> byCategory = budgetManager.calculateCategorySpending(TEST_USER, expenses);
        assertEquals(200.0, byCategory.get("FOOD"), 0.001);
        assertEquals(80.0, byCategory.get("TRANSPORTATION"), 0.001);
    }

    @Test
    @DisplayName("Should classify SAFE, WARNING (80%), and EXCEEDED (100%) across monthly and category statuses")
    void testBudgetAndCategoryAlertThresholds() {
        Budget budget = new Budget(TEST_USER, 1000.0);
        budget.setCategoryBudget("FOOD", 100.0);
        budget.setCategoryBudget("TRAVEL", 200.0);
        budget.setCategoryBudget("UTILITIES", 100.0);
        budgetManager.saveBudget(budget);

        LocalDate now = LocalDate.now();
        ArrayList<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense("FOOD", 110.0, "Restaurant", now, TEST_USER));       // 110% -> EXCEEDED
        expenses.add(new Expense("TRAVEL", 170.0, "Train Ticket", now, TEST_USER));   // 85%  -> WARNING
        expenses.add(new Expense("UTILITIES", 570.0, "Annual Utility", now, TEST_USER)); // 570% -> total = 850 (85% WARNING)

        BudgetManager.BudgetStatus status = budgetManager.getBudgetStatus(TEST_USER, expenses);
        assertEquals(850.0, status.getTotalSpent(), 0.001);
        assertEquals(85.0, status.getPercentage(), 0.001);
        assertEquals("WARNING", status.getAlertLevel());

        Map<String, BudgetManager.CategoryBudgetStatus> catStatuses = status.getCategoryStatuses();
        assertEquals("EXCEEDED", catStatuses.get("FOOD").getAlertLevel());
        assertEquals("WARNING", catStatuses.get("TRAVEL").getAlertLevel());
        assertEquals(110.0, catStatuses.get("FOOD").getPercentage(), 0.001);
    }

    @Test
    @DisplayName("Should handle zero monthly budget safely without division by zero")
    void testZeroBudgetEdgeCase() {
        Budget zeroBudget = new Budget(TEST_USER, 0.0);
        budgetManager.saveBudget(zeroBudget);

        ArrayList<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense("FOOD", 50.0, "Lunch", LocalDate.now(), TEST_USER));

        BudgetManager.BudgetStatus status = budgetManager.getBudgetStatus(TEST_USER, expenses);
        assertEquals(0.0, status.getPercentage(), 0.001);
        assertEquals("SAFE", status.getAlertLevel());
    }
}
