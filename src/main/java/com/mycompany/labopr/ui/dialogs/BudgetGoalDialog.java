package com.mycompany.labopr.ui.dialogs;

import com.mycompany.labopr.data.BudgetData;
import com.mycompany.labopr.data.TransactionData;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Fully Refactored BudgetGoalDialog using ButtonFactory and PanelFactory
 */
public class BudgetGoalDialog {
    private final JFrame parent;
    private final String selectedMonth;
    private final String preselectedCategory;
    private final double currentGoal;
    private final boolean isSetAllMode;
    private final ButtonFactory buttonFactory;
    private final PanelFactory panelFactory;
    
    private JComboBox<String> categoryCombo;
    private JTextField goalField;
    private Map<String, JTextField> categoryFields;
    private boolean confirmed = false;
    
    // Constructor for single goal (add)
    public BudgetGoalDialog(JFrame parent, String month, ButtonFactory buttonFactory, PanelFactory panelFactory) {
        this(parent, month, null, 0, false, buttonFactory, panelFactory);
    }
    
    // Constructor for editing specific category
    public BudgetGoalDialog(JFrame parent, String month, String category, double currentGoal, 
                           ButtonFactory buttonFactory, PanelFactory panelFactory) {
        this(parent, month, category, currentGoal, false, buttonFactory, panelFactory);
    }
    
    // Constructor for set all goals mode
    public BudgetGoalDialog(JFrame parent, String month, boolean setAllMode, 
                           ButtonFactory buttonFactory, PanelFactory panelFactory) {
        this(parent, month, null, 0, setAllMode, buttonFactory, panelFactory);
    }
    
    private BudgetGoalDialog(JFrame parent, String month, String category, double currentGoal, boolean setAllMode,
                            ButtonFactory buttonFactory, PanelFactory panelFactory) {
        this.parent = parent;
        this.selectedMonth = month;
        this.preselectedCategory = category;
        this.currentGoal = currentGoal;
        this.isSetAllMode = setAllMode;
        this.buttonFactory = buttonFactory;
        this.panelFactory = panelFactory;
    }
    
    public boolean showDialog() {
        if (isSetAllMode) {
            return showSetAllDialog();
        } else {
            return showSingleGoalDialog();
        }
    }
    
    private boolean showSingleGoalDialog() {
        JDialog dialog = createSingleGoalDialog();
        dialog.setVisible(true);
        return confirmed;
    }
    
    private boolean showSetAllDialog() {
        this.categoryFields = new HashMap<>();
        JDialog dialog = createSetAllDialog();
        dialog.setVisible(true);
        return confirmed;
    }
    
    private JDialog createSingleGoalDialog() {
        String title = preselectedCategory == null ? "Add Budget Goal" : "Edit Budget Goal";
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());
        
        // Content panel using PanelFactory
        JPanel contentPanel = createSingleGoalContentPanel();
        
        // Button panel using ButtonFactory
        JPanel buttonPanel = createSingleGoalButtonPanel(dialog);
        
        // Main container
        JPanel mainPanel = panelFactory.createBorderPanel();
        mainPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        
        return dialog;
    }
    
    private JPanel createSingleGoalContentPanel() {
        JPanel contentPanel = panelFactory.createPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Month label
        JLabel monthLabel = new JLabel("Month: " + selectedMonth);
        monthLabel.setForeground(UITheme.TEXT_COLOR);
        monthLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        monthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(monthLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Category dropdown
        Set<String> categories = TransactionData.getCategories("Expenses");
        String[] categoryArray = categories.toArray(new String[0]);
        Arrays.sort(categoryArray);
        
        categoryCombo = new JComboBox<>(categoryArray);
        categoryCombo.setMaximumSize(new Dimension(350, 30));
        
        if (preselectedCategory != null) {
            categoryCombo.setSelectedItem(preselectedCategory);
            categoryCombo.setEnabled(false);
        }
        
        JPanel categoryRow = createFieldRow("Category:", categoryCombo);
        contentPanel.add(categoryRow);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Goal field
        goalField = new JTextField(currentGoal > 0 ? String.valueOf(currentGoal) : "", 20);
        JPanel goalRow = createFieldRow("Goal Amount (₱):", goalField);
        contentPanel.add(goalRow);
        
        return contentPanel;
    }
    
    private JPanel createSingleGoalButtonPanel(JDialog dialog) {
        JPanel buttonPanel = panelFactory.createFlowPanel(FlowLayout.RIGHT, 10, 10);
        buttonPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
        
        JButton cancelBtn = buttonFactory.createButton("Cancel", new Dimension(100, 40));
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        JButton saveBtn = buttonFactory.createButton("Save", new Dimension(100, 40));
        saveBtn.addActionListener(e -> handleSaveSingle(dialog));
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        
        return buttonPanel;
    }
    
    private JDialog createSetAllDialog() {
        JDialog dialog = new JDialog(parent, "Set All Budget Goals", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());
        
        // Top panel with title
        JPanel topPanel = panelFactory.createFlowPanel(FlowLayout.LEFT, 0, 0);
        topPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel monthLabel = new JLabel("Set Goals for Month: " + selectedMonth);
        monthLabel.setForeground(UITheme.TEXT_COLOR);
        monthLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        topPanel.add(monthLabel);
        
        // Content panel with all categories
        JPanel contentPanel = createSetAllContentPanel();
        
        // Button panel
        JPanel buttonPanel = createSetAllButtonPanel(dialog);
        
        // Main container
        JPanel mainPanel = panelFactory.createBorderPanel();
        mainPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        
        return dialog;
    }
    
    private JPanel createSetAllContentPanel() {
        JPanel categoriesPanel = panelFactory.createPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.Y_AXIS));
        categoriesPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        categoriesPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Get all expense categories
        Set<String> categories = TransactionData.getCategories("Expenses");
        List<String> sortedCategories = new ArrayList<>(categories);
        Collections.sort(sortedCategories);
        
        // Get existing goals for this month
        Map<String, Double> existingGoals = BudgetData.getBudgetGoalsForMonth(selectedMonth);
        
        for (String category : sortedCategories) {
            JPanel rowPanel = panelFactory.createPanel(new BorderLayout(10, 0));
            rowPanel.setOpaque(false);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            
            JLabel categoryLabel = new JLabel(category);
            categoryLabel.setForeground(UITheme.TEXT_COLOR);
            categoryLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
            categoryLabel.setPreferredSize(new Dimension(200, 30));
            
            JTextField goalField = new JTextField(10);
            goalField.setPreferredSize(new Dimension(150, 30));
            
            // Pre-fill existing goal if available
            if (existingGoals.containsKey(category)) {
                goalField.setText(String.valueOf(existingGoals.get(category)));
            }
            
            categoryFields.put(category, goalField);
            
            rowPanel.add(categoryLabel, BorderLayout.WEST);
            
            JPanel fieldWrapper = panelFactory.createFlowPanel(FlowLayout.LEFT, 0, 0);
            JLabel pesoLabel = new JLabel("₱ ");
            pesoLabel.setForeground(UITheme.TEXT_COLOR);
            pesoLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
            fieldWrapper.add(pesoLabel);
            fieldWrapper.add(goalField);
            
            rowPanel.add(fieldWrapper, BorderLayout.CENTER);
            
            categoriesPanel.add(rowPanel);
            categoriesPanel.add(Box.createVerticalStrut(10));
        }
        
        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        JPanel wrapperPanel = panelFactory.createBorderPanel();
        wrapperPanel.setBackground(UITheme.PRIMARY_GREEN);
        wrapperPanel.add(scrollPane, BorderLayout.CENTER);
        
        return wrapperPanel;
    }
    
    private JPanel createSetAllButtonPanel(JDialog dialog) {
        JPanel buttonPanel = panelFactory.createFlowPanel(FlowLayout.RIGHT, 10, 10);
        buttonPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        
        JButton cancelBtn = buttonFactory.createButton("Cancel", new Dimension(120, 40));
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        JButton saveBtn = buttonFactory.createButton("Save All", new Dimension(120, 40));
        saveBtn.addActionListener(e -> handleSaveAll(dialog));
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        
        return buttonPanel;
    }
    
    private JPanel createFieldRow(String labelText, JComponent component) {
        JPanel panel = panelFactory.createPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_COLOR);
        label.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setMaximumSize(new Dimension(350, 30));
        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(component);

        return panel;
    }
    
    private void handleSaveSingle(JDialog dialog) {
        // Validate category
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null || category.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Please select a category.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate goal
        String goalText = goalField.getText().trim();
        if (goalText.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Please enter a goal amount.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double goal;
        try {
            goal = Double.parseDouble(goalText);
            if (goal < 0) {
                JOptionPane.showMessageDialog(dialog, "Goal must be non-negative.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "Invalid amount format.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Save budget goal
        BudgetData.BudgetGoal budgetGoal = new BudgetData.BudgetGoal(category, selectedMonth, goal);
        BudgetData.saveBudgetGoal(budgetGoal);
        
        confirmed = true;
        dialog.dispose();
    }
    
    private void handleSaveAll(JDialog dialog) {
        List<BudgetData.BudgetGoal> goals = new ArrayList<>();
        
        for (Map.Entry<String, JTextField> entry : categoryFields.entrySet()) {
            String category = entry.getKey();
            String goalText = entry.getValue().getText().trim();
            
            if (!goalText.isEmpty()) {
                try {
                    double goal = Double.parseDouble(goalText);
                    if (goal >= 0) {
                        goals.add(new BudgetData.BudgetGoal(category, selectedMonth, goal));
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(
                        dialog,
                        "Invalid amount for category: " + category,
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }
            }
        }
        
        if (goals.isEmpty()) {
            JOptionPane.showMessageDialog(
                dialog,
                "Please enter at least one goal.",
                "Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        BudgetData.saveBudgetGoals(goals);
        confirmed = true;
        dialog.dispose();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}