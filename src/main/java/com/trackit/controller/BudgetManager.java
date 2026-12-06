package com.trackit.controller;

import com.trackit.dao.BudgetDAO;
import com.trackit.model.Budget;
import com.trackit.model.Expense;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * BudgetManager - Controller for budget management
 * Handles budget CRUD operations and spending calculations
 */
public class BudgetManager {
    private final BudgetDAO budgetDAO;
    
    public BudgetManager() {
        this(new BudgetDAO());
    }

    /**
     * Dependency-injection constructor supporting testable DAO substitution (DIP).
     */
    public BudgetManager(BudgetDAO budgetDAO) {
        this.budgetDAO = Objects.requireNonNull(budgetDAO, "budgetDAO must not be null");
    }
    
    /**
     * Get budget for user (creates default if not exists)
     */
    public Budget getBudget(String username) {
        Budget budget = budgetDAO.loadBudget(username);
        if (budget == null) {
            budget = new Budget(username, 0); // No budget set initially
        }
        return budget;
    }
    
    /**
     * Save or update budget
     */
    public void saveBudget(Budget budget) {
        budgetDAO.saveBudget(budget);
    }
    
    /**
     * Filter expenses belonging to the specified calendar month.
     */
    public List<Expense> filterExpensesForMonth(List<Expense> expenses, YearMonth targetMonth) {
        if (expenses == null || targetMonth == null) {
            return Collections.emptyList();
        }
        return expenses.stream()
                .filter(e -> e != null && e.getDate() != null
                        && e.getDate().getMonthValue() == targetMonth.getMonthValue()
                        && e.getDate().getYear() == targetMonth.getYear())
                .collect(Collectors.toList());
    }

    /**
     * Calculate current month's spending
     */
    public double calculateMonthlySpending(String username, ArrayList<Expense> expenses) {
        return filterExpensesForMonth(expenses, YearMonth.now()).stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }
    
    /**
     * Calculate category-wise spending for current month
     */
    public Map<String, Double> calculateCategorySpending(String username, ArrayList<Expense> expenses) {
        Map<String, Double> categoryTotals = new HashMap<>();
        for (Expense e : filterExpensesForMonth(expenses, YearMonth.now())) {
            String category = e.getCategory();
            categoryTotals.put(category, categoryTotals.getOrDefault(category, 0.0) + e.getAmount());
        }
        return categoryTotals;
    }
    
    /**
     * Get budget status with alert level
     */
    public BudgetStatus getBudgetStatus(String username, ArrayList<Expense> expenses) {
        Budget budget = getBudget(username);
        double spent = calculateMonthlySpending(username, expenses);
        Map<String, Double> categorySpending = calculateCategorySpending(username, expenses);
        
        return new BudgetStatus(budget, spent, categorySpending);
    }
    
    /**
     * Inner class to hold encapsulated budget status information
     */
    public static class BudgetStatus {
        private final Budget budget;
        private final double totalSpent;
        private final Map<String, Double> categorySpending;
        private final double percentage;
        private final String alertLevel;
        
        public BudgetStatus(Budget budget, double totalSpent, Map<String, Double> categorySpending) {
            this.budget = budget;
            this.totalSpent = totalSpent;
            this.categorySpending = categorySpending != null
                    ? new HashMap<>(categorySpending)
                    : new HashMap<>();
            this.percentage = Budget.calculatePercentage(totalSpent, budget.getMonthlyBudget());
            this.alertLevel = Budget.getAlertLevel(percentage);
        }

        public Budget getBudget() {
            return budget;
        }

        public double getTotalSpent() {
            return totalSpent;
        }

        public Map<String, Double> getCategorySpending() {
            return Collections.unmodifiableMap(categorySpending);
        }

        public double getPercentage() {
            return percentage;
        }

        public String getAlertLevel() {
            return alertLevel;
        }
        
        public Map<String, CategoryBudgetStatus> getCategoryStatuses() {
            Map<String, CategoryBudgetStatus> statuses = new HashMap<>();
            
            for (Map.Entry<String, Double> entry : budget.getCategoryBudgets().entrySet()) {
                String category = entry.getKey();
                double categoryBudget = entry.getValue();
                double spent = categorySpending.getOrDefault(category, 0.0);
                
                statuses.put(category, new CategoryBudgetStatus(
                    category, categoryBudget, spent
                ));
            }
            
            return Collections.unmodifiableMap(statuses);
        }
    }
    
    /**
     * Encapsulated category budget status
     */
    public static class CategoryBudgetStatus {
        private final String category;
        private final double budget;
        private final double spent;
        private final double percentage;
        private final String alertLevel;
        
        public CategoryBudgetStatus(String category, double budget, double spent) {
            this.category = category;
            this.budget = budget;
            this.spent = spent;
            this.percentage = Budget.calculatePercentage(spent, budget);
            this.alertLevel = Budget.getAlertLevel(percentage);
        }

        public String getCategory() {
            return category;
        }

        public double getBudget() {
            return budget;
        }

        public double getSpent() {
            return spent;
        }

        public double getPercentage() {
            return percentage;
        }

        public String getAlertLevel() {
            return alertLevel;
        }
    }
}
