package com.trackit.controller;

import com.trackit.dao.DatabaseManager;
import com.trackit.model.Expense;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Command Execution & Undo Unit Tests")
class ExpenseCommandsTest {

    private static final String TEST_USER = "cmd_unit_user";
    private ExpenseManager expenseManager;

    @BeforeEach
    void setUp() {
        expenseManager = new ExpenseManager();
        expenseManager.clearAllExpenses(TEST_USER);
    }

    @AfterEach
    void tearDown() {
        expenseManager.clearAllExpenses(TEST_USER);
        DatabaseManager.getInstance().deleteData("expenses_" + TEST_USER);
    }

    @Test
    @DisplayName("AddExpenseCommand should persist expense on execute, remove on undo, and format description")
    void testAddExpenseCommandExecuteUndoAndDescription() {
        Expense coffee = new Expense("FOOD", 14.50, "Espresso & Pastry", LocalDate.now(), TEST_USER);
        AddExpenseCommand command = new AddExpenseCommand(expenseManager, TEST_USER, coffee);

        command.execute();
        ArrayList<Expense> afterAdd = expenseManager.getAllExpenses(TEST_USER);
        assertEquals(1, afterAdd.size());
        assertEquals(14.50, afterAdd.get(0).getAmount(), 0.001);
        assertTrue(command.getDescription().contains("Add expense: FOOD"));
        assertTrue(command.getDescription().contains("$14.50"));

        command.undo();
        assertTrue(expenseManager.getAllExpenses(TEST_USER).isEmpty(), "Undo must remove added expense");
    }
}
