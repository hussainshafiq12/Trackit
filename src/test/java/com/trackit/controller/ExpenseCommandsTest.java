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

    @Test
    @DisplayName("EditExpenseCommand should update existing expense on execute and restore original on undo")
    void testEditExpenseCommandExecuteUndoAndDescription() {
        Expense original = new Expense("FOOD", 20.00, "Lunch", LocalDate.now(), TEST_USER);
        Expense updated = new Expense("TRANSPORTATION", 35.75, "Taxi Ride", LocalDate.now(), TEST_USER);
        expenseManager.addExpense(TEST_USER, original);

        EditExpenseCommand command = new EditExpenseCommand(expenseManager, TEST_USER, original, updated);
        command.execute();

        ArrayList<Expense> afterEdit = expenseManager.getAllExpenses(TEST_USER);
        assertEquals(1, afterEdit.size());
        assertEquals("TRANSPORTATION", afterEdit.get(0).getCategory());
        assertEquals(35.75, afterEdit.get(0).getAmount(), 0.001);
        assertEquals("Edit expense: FOOD -> TRANSPORTATION", command.getDescription());

        command.undo();
        ArrayList<Expense> afterUndo = expenseManager.getAllExpenses(TEST_USER);
        assertEquals(1, afterUndo.size());
        assertEquals("FOOD", afterUndo.get(0).getCategory());
        assertEquals(20.00, afterUndo.get(0).getAmount(), 0.001);
    }

    @Test
    @DisplayName("DeleteExpenseCommand should delete expense, restore on undo, and format description safely")
    void testDeleteExpenseCommandExecuteUndoAndDescription() {
        Expense target = new Expense("UTILITIES", 45.00, "Internet Bill", LocalDate.now(), TEST_USER);
        expenseManager.addExpense(TEST_USER, target);

        DeleteExpenseCommand command = new DeleteExpenseCommand(expenseManager, TEST_USER, target);
        assertEquals("Delete expense: UTILITIES - $45.00", command.getDescription());

        command.execute();
        assertTrue(expenseManager.getAllExpenses(TEST_USER).isEmpty(), "Execute must delete expense");

        command.undo();
        ArrayList<Expense> restored = expenseManager.getAllExpenses(TEST_USER);
        assertEquals(1, restored.size());
        assertEquals("Internet Bill", restored.get(0).getDescription());
        assertEquals(45.00, restored.get(0).getAmount(), 0.001);
    }
}
