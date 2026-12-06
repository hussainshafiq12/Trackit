package com.trackit.view;

import com.trackit.controller.*;
import com.trackit.controller.report.*;
import com.trackit.model.Expense;
import com.trackit.model.ExpenseCategory;
import com.trackit.model.ExpenseSearchCriteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * Modern Professional Dashboard for Trackit
 * Focuses on core expense tracking functionality
 */
public class ModernMainDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    // Controllers
    private ExpenseManager expenseManager;
    private UndoManager undoManager;
    private RecurringExpenseManager recurringExpenseManager;
    private BudgetManager budgetManager;
    private String currentUser;

    // UI Components
    private DefaultTableModel tableModel;
    private JTable expenseTable;
    private JComboBox<String> filterCategoryBox;
    private JComboBox<String> filterPeriodBox;
    private JLabel totalExpenseLabel, monthlyExpenseLabel, weeklyExpenseLabel, countLabel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private final Map<String, UITheme.ModernButton> navButtons = new LinkedHashMap<>();
    private final Map<String, IconFactory.IconType> navIconTypes = new LinkedHashMap<>();

    // Data
    private ArrayList<Expense> allExpenses;
    private ArrayList<Expense> filteredExpenses;

    public ModernMainDashboard(String username) {
        this.currentUser = username;
        this.expenseManager = new ExpenseManager();
        this.undoManager = new UndoManager();
        this.budgetManager = new BudgetManager();
        this.recurringExpenseManager = new RecurringExpenseManager(expenseManager);
        this.allExpenses = new ArrayList<>();
        this.filteredExpenses = new ArrayList<>();

        UITheme.applyLookAndFeel();
        processRecurringExpenses();
        initializeUI();
        loadExpenses();
        setVisible(true);
    }

    private void processRecurringExpenses() {
        int generated = recurringExpenseManager.processDueRecurringExpenses(currentUser);
        if (generated > 0) {
            System.out.println("Generated " + generated + " recurring expenses");
        }
    }

    private void initializeUI() {
        setTitle("Trackit - Personal Finance Manager");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(UITheme.BG_COLOR);

        // Left Sidebar
        mainContainer.add(createSidebar(), BorderLayout.WEST);

        // Main Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BG_COLOR);
        
        contentPanel.add(createDashboardView(), "DASHBOARD");
        contentPanel.add(new PersonalPanel(currentUser, expenseManager, undoManager, this), "PERSONAL");
        contentPanel.add(new ChartsDashboardPanel(currentUser, expenseManager), "CHARTS");
        
        mainContainer.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainContainer);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(248, getHeight()));
        sidebar.setBorder(new EmptyBorder(26, 18, 24, 18));

        // Brand lockup with anti-aliased vector mark
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(220, 48));

        JLabel logoBadge = new JLabel(IconFactory.createBadged(
                IconFactory.IconType.BRAND_LOGO, 40, 22,
                new Color(52, 211, 153), new Color(16, 185, 129, 36), 11));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel appTitle = new JLabel("Trackit");
        appTitle.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);

        JLabel appSubtitle = new JLabel("Personal Finance");
        appSubtitle.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 11));
        appSubtitle.setForeground(UITheme.SIDEBAR_MUTED);

        brandText.add(appTitle);
        brandText.add(appSubtitle);
        brandRow.add(logoBadge);
        brandRow.add(brandText);

        sidebar.add(brandRow);
        sidebar.add(Box.createVerticalStrut(28));

        JLabel navHeader = new JLabel("WORKSPACE");
        navHeader.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 10));
        navHeader.setForeground(new Color(100, 116, 139));
        navHeader.setBorder(new EmptyBorder(0, 12, 8, 0));
        navHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(navHeader);

        // Navigation Menu with Lucide-inspired vector icons & active state
        sidebar.add(createMenuButton("DASHBOARD", "Dashboard", IconFactory.IconType.DASHBOARD, e -> showView("DASHBOARD")));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createMenuButton("PERSONAL", "My Expenses", IconFactory.IconType.WALLET, e -> showView("PERSONAL")));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createMenuButton("CHARTS", "Analytics", IconFactory.IconType.ANALYTICS, e -> showView("CHARTS")));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createMenuButton(null, "Budgets", IconFactory.IconType.BUDGET, e -> openBudgetSettings()));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createMenuButton(null, "Recurring", IconFactory.IconType.RECURRING, e -> openRecurringExpenses()));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createMenuButton(null, "Export Report", IconFactory.IconType.EXPORT, e -> exportReport()));

        setActiveNavButton("DASHBOARD");
        sidebar.add(Box.createVerticalGlue());

        // User Profile & Logout Footer
        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setOpaque(false);
        userPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userPanel.setMaximumSize(new Dimension(220, 96));
        userPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(31, 41, 55)),
            new EmptyBorder(16, 6, 0, 6)
        ));

        JPanel userRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        userRow.setOpaque(false);
        userRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userAvatar = new JLabel(IconFactory.createBadged(
                IconFactory.IconType.USER, 30, 15,
                new Color(226, 232, 240), UITheme.SIDEBAR_SURFACE, 15));
        JLabel userLabel = new JLabel(currentUser);
        userLabel.setFont(UITheme.FONT_BOLD);
        userLabel.setForeground(new Color(241, 245, 249));
        userRow.add(userAvatar);
        userRow.add(userLabel);

        JButton logoutBtn = createLogoutButton("Sign out", e -> logout());
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        userPanel.add(userRow);
        userPanel.add(Box.createVerticalStrut(10));
        userPanel.add(logoutBtn);

        sidebar.add(userPanel);

        return sidebar;
    }

    private UITheme.ModernButton createMenuButton(String viewKey, String text, IconFactory.IconType iconType,
            java.awt.event.ActionListener action) {
        UITheme.ModernButton btn = UITheme.createSidebarButton(text);
        btn.setIcon(IconFactory.create(iconType, 16, UITheme.SIDEBAR_MUTED));
        btn.setMaximumSize(new Dimension(216, 42));
        btn.setPreferredSize(new Dimension(216, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(action);
        if (viewKey != null) {
            navButtons.put(viewKey, btn);
            navIconTypes.put(viewKey, iconType);
        }
        return btn;
    }

    private void setActiveNavButton(String activeKey) {
        for (Map.Entry<String, UITheme.ModernButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(activeKey);
            UITheme.ModernButton btn = entry.getValue();
            IconFactory.IconType iconType = navIconTypes.get(entry.getKey());
            if (active) {
                btn.setActive(true, UITheme.SIDEBAR_SURFACE, Color.WHITE, UITheme.SUCCESS);
                btn.setIcon(IconFactory.create(iconType, 16, new Color(52, 211, 153)));
            } else {
                btn.setActive(false, UITheme.SIDEBAR_COLOR, UITheme.SIDEBAR_MUTED, null);
                btn.setIcon(IconFactory.create(iconType, 16, UITheme.SIDEBAR_MUTED));
            }
        }
    }

    private JButton createLogoutButton(String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text, IconFactory.create(IconFactory.IconType.LOGOUT, 14, new Color(248, 113, 113)));
        btn.setFont(UITheme.FONT_SMALL);
        btn.setForeground(new Color(248, 113, 113));
        btn.setIconTextGap(8);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(4, 4, 4, 4));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    private JPanel createDashboardView() {
        JPanel dashboard = new JPanel(new BorderLayout(0, 20));
        dashboard.setBackground(UITheme.BG_COLOR);
        dashboard.setBorder(new EmptyBorder(30, 35, 30, 35));

        // Header
        dashboard.add(createDashboardHeader(), BorderLayout.NORTH);

        // Main Content
        JPanel mainContent = new JPanel(new BorderLayout(0, 20));
        mainContent.setOpaque(false);
        
        mainContent.add(createStatsCards(), BorderLayout.NORTH);
        mainContent.add(createExpenseTable(), BorderLayout.CENTER);
        
        dashboard.add(mainContent, BorderLayout.CENTER);
        
        return dashboard;
    }

    private JPanel createDashboardHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel leftSection = new JPanel();
        leftSection.setLayout(new BoxLayout(leftSection, BoxLayout.Y_AXIS));
        leftSection.setOpaque(false);

        JLabel title = new JLabel("Expense Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);

        JLabel subtitle = new JLabel("Monitor spending activity, category trends, and recent transactions");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        leftSection.add(title);
        leftSection.add(Box.createVerticalStrut(4));
        leftSection.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton undoBtn = UITheme.createSecondaryButton("Undo");
        undoBtn.setIcon(IconFactory.create(IconFactory.IconType.UNDO, 15, UITheme.TEXT_SECONDARY));
        undoBtn.setPreferredSize(new Dimension(98, 40));
        undoBtn.addActionListener(e -> performUndo());

        JButton addBtn = UITheme.createPrimaryButton("Add Expense");
        addBtn.setIcon(IconFactory.create(IconFactory.IconType.PLUS, 15, Color.WHITE));
        addBtn.setPreferredSize(new Dimension(148, 40));
        addBtn.addActionListener(e -> openAddExpenseDialog());

        actions.add(undoBtn);
        actions.add(addBtn);

        header.add(leftSection, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatsCards() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 18, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 118));

        totalExpenseLabel = new JLabel("$0.00");
        monthlyExpenseLabel = new JLabel("$0.00");
        weeklyExpenseLabel = new JLabel("$0.00");
        countLabel = new JLabel("0");

        statsPanel.add(createStatCard("Total Expenses", totalExpenseLabel,
                IconFactory.IconType.ANALYTICS, UITheme.PRIMARY_COLOR, UITheme.PRIMARY_SOFT));
        statsPanel.add(createStatCard("This Month", monthlyExpenseLabel,
                IconFactory.IconType.CALENDAR, UITheme.ACCENT_COLOR, UITheme.ACCENT_SOFT));
        statsPanel.add(createStatCard("This Week", weeklyExpenseLabel,
                IconFactory.IconType.CALENDAR_WEEK, UITheme.WARNING, UITheme.WARNING_SOFT));
        statsPanel.add(createStatCard("Transactions", countLabel,
                IconFactory.IconType.HASH, UITheme.INFO, UITheme.INFO_SOFT));

        return statsPanel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel,
            IconFactory.IconType iconType, Color iconColor, Color badgeBg) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(14, Color.WHITE, UITheme.BORDER_COLOR);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topSection = new JPanel(new BorderLayout(10, 0));
        topSection.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 13));
        titleLabel.setForeground(UITheme.TEXT_MUTED);

        JLabel iconBadge = new JLabel(IconFactory.createBadged(iconType, 34, 17, iconColor, badgeBg, 9));

        topSection.add(titleLabel, BorderLayout.WEST);
        topSection.add(iconBadge, BorderLayout.EAST);

        valueLabel.setFont(UITheme.FONT_HUGE);
        valueLabel.setForeground(UITheme.TEXT_DARK);

        card.add(topSection, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createExpenseTable() {
        UITheme.RoundedPanel panel = new UITheme.RoundedPanel(14, Color.WHITE, UITheme.BORDER_COLOR);
        panel.setLayout(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));

        // Toolbar
        panel.add(createTableToolbar(), BorderLayout.NORTH);

        // Table
        String[] columns = {"Category", "Amount", "Description", "Date", "Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        expenseTable = new JTable(tableModel);
        UITheme.styleTable(expenseTable);

        DefaultTableCellRenderer paddedTextRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setForeground(column == 3 ? UITheme.TEXT_MUTED : UITheme.TEXT_DARK);
                setFont(UITheme.FONT_REGULAR);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        };

        expenseTable.getColumnModel().getColumn(0).setCellRenderer(new UITheme.PillCellRenderer(true));
        expenseTable.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setForeground(UITheme.TEXT_DARK);
                setFont(UITheme.FONT_BOLD);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        });
        expenseTable.getColumnModel().getColumn(2).setCellRenderer(paddedTextRenderer);
        expenseTable.getColumnModel().getColumn(3).setCellRenderer(paddedTextRenderer);
        expenseTable.getColumnModel().getColumn(4).setCellRenderer(new UITheme.PillCellRenderer(true));

        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTableToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        // Left side - Filters
        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTools.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter");
        filterLabel.setFont(UITheme.FONT_CAPTION);
        filterLabel.setForeground(UITheme.TEXT_MUTED);

        filterCategoryBox = new JComboBox<>(new String[]{"All Categories"});
        UITheme.styleComboBox(filterCategoryBox);
        filterCategoryBox.setPreferredSize(new Dimension(160, 36));
        filterCategoryBox.addActionListener(e -> applyFilters());

        filterPeriodBox = new JComboBox<>(new String[]{"All Time", "This Month", "This Week", "Today"});
        UITheme.styleComboBox(filterPeriodBox);
        filterPeriodBox.setPreferredSize(new Dimension(138, 36));
        filterPeriodBox.addActionListener(e -> applyFilters());

        JButton resetBtn = UITheme.createSecondaryButton("Reset");
        resetBtn.setIcon(IconFactory.create(IconFactory.IconType.RESET, 14, UITheme.TEXT_SECONDARY));
        resetBtn.addActionListener(e -> resetFilters());

        JButton advFilterBtn = UITheme.createSecondaryButton("More Filters");
        advFilterBtn.setIcon(IconFactory.create(IconFactory.IconType.FILTER, 14, UITheme.TEXT_SECONDARY));
        advFilterBtn.addActionListener(e -> openAdvancedFilterDialog());

        leftTools.add(filterLabel);
        leftTools.add(filterCategoryBox);
        leftTools.add(filterPeriodBox);
        leftTools.add(resetBtn);
        leftTools.add(advFilterBtn);

        // Right side - Row Actions
        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTools.setOpaque(false);

        JButton editBtn = UITheme.createSecondaryButton("Edit");
        editBtn.setIcon(IconFactory.create(IconFactory.IconType.EDIT, 14, UITheme.TEXT_DARK));
        editBtn.addActionListener(e -> editSelectedExpense());

        JButton deleteBtn = UITheme.createSoftDangerButton("Delete");
        deleteBtn.setIcon(IconFactory.create(IconFactory.IconType.DELETE, 14, UITheme.DANGER));
        deleteBtn.addActionListener(e -> deleteSelectedExpense());

        rightTools.add(editBtn);
        rightTools.add(deleteBtn);

        toolbar.add(leftTools, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        return toolbar;
    }

    // === ACTION METHODS ===

    private void showView(String viewName) {
        setActiveNavButton(viewName);
        cardLayout.show(contentPanel, viewName);
        if ("PERSONAL".equals(viewName) || "DASHBOARD".equals(viewName)) {
            loadExpenses();
        }
    }

    private void openAddExpenseDialog() {
        AddExpenseForm form = new AddExpenseForm(this, currentUser);
        form.setVisible(true);
        if (form.isSucceeded()) {
            Command addCommand = new AddExpenseCommand(expenseManager, currentUser, form.getExpense());
            undoManager.executeCommand(addCommand);
            
            if (form.isRecurring()) {
                com.trackit.model.RecurringExpense recurring = form.getRecurringExpense();
                if (recurring != null) {
                    recurringExpenseManager.addRecurringExpense(recurring);
                    UITheme.showMessage(this, 
                        "Expense added as recurring. It will auto-generate based on your schedule.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            loadExpenses();
        }
    }

    private void editSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            UITheme.showMessage(this, "Please select an expense to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Expense expense = getExpenseFromRow(selectedRow);
        if (expense != null) {
            AddExpenseForm form = new AddExpenseForm(this, currentUser, expense);
            form.setVisible(true);
            if (form.isSucceeded()) {
                Command editCommand = new EditExpenseCommand(expenseManager, currentUser, expense, form.getExpense());
                undoManager.executeCommand(editCommand);
                loadExpenses();
            }
        }
    }

    private void deleteSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            UITheme.showMessage(this, "Please select an expense to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = UITheme.showConfirm(this, "Are you sure you want to delete this expense?", "Confirm Delete");
        if (confirm == JOptionPane.YES_OPTION) {
            Expense expense = getExpenseFromRow(selectedRow);
            if (expense != null) {
                undoManager.executeCommand(new DeleteExpenseCommand(expenseManager, currentUser, expense));
                loadExpenses();
            }
        }
    }

    private void performUndo() {
        if (undoManager.undo()) {
            loadExpenses();
            UITheme.showMessage(this, "Action undone successfully", "Undo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            UITheme.showMessage(this, "Nothing to undo", "Undo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void loadExpenses() {
        allExpenses = expenseManager.getAllExpenses(currentUser);
        updateCategoryFilter();
        applyFilters();
        
        // Real-time update: Refresh all panels
        refreshAllPanels();
    }
    
    /**
     * Refresh all panels for real-time updates
     */
    private void refreshAllPanels() {
        // Refresh each panel in the content area for real-time updates
        Component[] components = contentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof ChartsDashboardPanel) {
                ((ChartsDashboardPanel) comp).refreshData();
            } else if (comp instanceof PersonalPanel) {
                ((PersonalPanel) comp).refreshData();
            }
        }
        
        // Force repaint of entire content panel
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void applyFilters() {
        filteredExpenses.clear();
        
        List<Expense> workingList = new ArrayList<>(allExpenses);
        
        // Category filter
        String selectedCategory = (String) filterCategoryBox.getSelectedItem();
        if (selectedCategory != null && !"All Categories".equals(selectedCategory)) {
            workingList = workingList.stream()
                .filter(e -> e.getCategory().equals(selectedCategory))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // Period filter
        String selectedPeriod = (String) filterPeriodBox.getSelectedItem();
        if (selectedPeriod != null) {
            LocalDate now = LocalDate.now();
            switch (selectedPeriod) {
                case "Today":
                    workingList = workingList.stream()
                        .filter(e -> e.getDate().equals(now))
                        .collect(java.util.stream.Collectors.toList());
                    break;
                case "This Week":
                    LocalDate weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1);
                    workingList = workingList.stream()
                        .filter(e -> !e.getDate().isBefore(weekStart))
                        .collect(java.util.stream.Collectors.toList());
                    break;
                case "This Month":
                    workingList = workingList.stream()
                        .filter(e -> e.getDate().getMonth() == now.getMonth() && 
                                   e.getDate().getYear() == now.getYear())
                        .collect(java.util.stream.Collectors.toList());
                    break;
            }
        }
        
        filteredExpenses = new ArrayList<>(workingList);
        refreshTable();
        updateStatistics();
    }

    private void resetFilters() {
        filterCategoryBox.setSelectedIndex(0);
        filterPeriodBox.setSelectedIndex(0);
        applyFilters();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        
        for (Expense expense : filteredExpenses) {
            tableModel.addRow(new Object[]{
                expense.getCategory(),
                String.format("$%.2f", expense.getAmount()),
                expense.getDescription(),
                expense.getDate().format(formatter),
                expense.isSplit() ? "Split" : "Personal"
            });
        }
    }

    private void updateStatistics() {
        LocalDate now = LocalDate.now();
        
        double total = filteredExpenses.stream().mapToDouble(Expense::getAmount).sum();
        
        double monthly = filteredExpenses.stream()
            .filter(e -> e.getDate().getMonth() == now.getMonth() && 
                        e.getDate().getYear() == now.getYear())
            .mapToDouble(Expense::getAmount).sum();
        
        LocalDate weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1);
        double weekly = filteredExpenses.stream()
            .filter(e -> !e.getDate().isBefore(weekStart))
            .mapToDouble(Expense::getAmount).sum();
        
        totalExpenseLabel.setText(String.format("$%.2f", total));
        monthlyExpenseLabel.setText(String.format("$%.2f", monthly));
        weeklyExpenseLabel.setText(String.format("$%.2f", weekly));
        countLabel.setText(String.valueOf(filteredExpenses.size()));
    }

    private void updateCategoryFilter() {
        String currentSelection = (String) filterCategoryBox.getSelectedItem();
        filterCategoryBox.removeAllItems();
        filterCategoryBox.addItem("All Categories");
        
        List<String> categories = expenseManager.getUniqueCategories(currentUser);
        for (String category : categories) {
            filterCategoryBox.addItem(category);
        }
        
        if (currentSelection != null) {
            filterCategoryBox.setSelectedItem(currentSelection);
        }
    }

    private Expense getExpenseFromRow(int row) {
        if (row < 0 || row >= filteredExpenses.size()) return null;
        return filteredExpenses.get(row);
    }

    private void openBudgetSettings() {
        BudgetSettingsDialog dialog = new BudgetSettingsDialog(this, currentUser, budgetManager);
        dialog.setVisible(true);
    }

    private void openAdvancedFilterDialog() {
        ModernFilterDialog dialog = new ModernFilterDialog(this, criteria -> {
            if (criteria != null && criteria.hasActiveFilters()) {
                this.filteredExpenses = new ArrayList<>(ExpenseFilterPredicate.filter(allExpenses, criteria));
                refreshTable();
                updateStatistics();
            } else {
                applyFilters();
            }
        });
        dialog.setVisible(true);
    }

    private void openRecurringExpenses() {
        // Show dialog with recurring expenses list
        JOptionPane.showMessageDialog(this,
            "Recurring expenses are automatically processed on startup.\n" +
            "Add recurring expenses through 'Add Expense' form.",
            "Recurring Expenses",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportReport() {
        String[] options = {"Personal Report (.txt)", "CSV Export (.csv)", "JSON Export (.json)", "HTML Web Report (.html)", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
            "Select report format to export asynchronously:",
            "Export Financial Report (REQ-QA-01)",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);
        
        if (choice < 0 || choice >= 4) {
            return;
        }

        String timestamp = java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss"));
        ReportGenerator generator;
        String filename;

        if (choice == 0) {
            generator = ReportFactory.createPersonalReport(currentUser, expenseManager);
            filename = "expense_report_" + timestamp + ".txt";
        } else if (choice == 1) {
            generator = ReportFactory.createCsvReport(currentUser, allExpenses);
            filename = "expense_export_" + timestamp + ".csv";
        } else if (choice == 2) {
            generator = ReportFactory.createJsonReport(currentUser, allExpenses);
            filename = "expense_export_" + timestamp + ".json";
        } else {
            generator = ReportFactory.createHtmlReport(currentUser, allExpenses);
            filename = "expense_export_" + timestamp + ".html";
        }

        // Execute export asynchronously without blocking Swing UI thread (REQ-QA-01)
        generator.saveToFileAsync(filename).thenAccept(success -> {
            SwingUtilities.invokeLater(() -> {
                if (success) {
                    UITheme.showMessage(this,
                        generator.getReportType() + " Report exported asynchronously.\nSaved to: " + filename,
                        "Export Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    UITheme.showMessage(this,
                        "Failed to export " + generator.getReportType() + " report",
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            });
        });
    }

    private void logout() {
        int confirm = UITheme.showConfirm(this, "Are you sure you want to logout?", "Logout");
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            AuthenticationController authController = new AuthenticationController();
            LoginView loginView = new LoginView(authController);
            loginView.setVisible(true);
        }
    }
}
