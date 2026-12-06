package com.trackit.controller.report;

import com.trackit.model.Group;
import com.trackit.model.SharedExpense;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GroupReportGenerator Unit Tests")
class GroupReportGeneratorTest {

    @Test
    @DisplayName("Should format group summary, member balances (owed/owes/settled), and expense items")
    void testGenerateGroupReportContent() {
        Group group = new Group("Roommates", "Shafiq");
        group.addMember("Niaz");
        group.addMember("Ali");

        SharedExpense dinner = new SharedExpense("FOOD", 120.0, "Group Dinner", LocalDate.of(2026, 5, 10), "Shafiq", "Roommates");
        SharedExpense taxi = new SharedExpense("TRANSPORTATION", 30.0, "   ", LocalDate.of(2026, 5, 11), "Niaz", "Roommates");
        ArrayList<SharedExpense> expenses = new ArrayList<>();
        expenses.add(dinner);
        expenses.add(taxi);

        Map<String, Double> balances = new LinkedHashMap<>();
        balances.put("Shafiq", 40.0);
        balances.put("Niaz", -40.0);
        balances.put("Ali", 0.0);

        GroupReportGenerator generator = new GroupReportGenerator(group, expenses, balances);
        String output = generator.generate();

        assertEquals("GROUP", generator.getReportType());
        assertTrue(output.contains("GROUP EXPENSE REPORT"));
        assertTrue(output.contains("Roommates"));
        assertTrue(output.contains("150.00"));
        assertTrue(output.contains("Is owed"));
        assertTrue(output.contains("Owes"));
        assertTrue(output.contains("Settled"));
        assertTrue(output.contains("Group Dinner"));
        assertTrue(output.contains("Description: N/A"));
    }

    @Test
    @DisplayName("Should save generated group report cleanly to disk and return false on invalid path")
    void testSaveGroupReportToFile() throws Exception {
        Group group = new Group("Trip", "Niaz");
        ArrayList<SharedExpense> expenses = new ArrayList<>();
        Map<String, Double> balances = new LinkedHashMap<>();
        balances.put("Niaz", 0.0);

        GroupReportGenerator generator = new GroupReportGenerator(group, expenses, balances);
        String validPath = "target/group_report_unit_test.txt";
        assertTrue(generator.saveToFile(validPath));

        File out = new File(validPath);
        assertTrue(out.exists());
        String content = Files.readString(out.toPath());
        assertTrue(content.contains("Trip"));
        out.delete();

        assertFalse(generator.saveToFile("target/missing_group_dir/sub/report.txt"));
    }
}
