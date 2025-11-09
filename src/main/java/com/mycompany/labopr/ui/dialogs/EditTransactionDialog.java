package com.mycompany.labopr.ui.dialogs;

import com.mycompany.labopr.data.TransactionData;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import java.awt.*;
import java.util.*;

/**
 * Fully Refactored EditTransactionDialog using ButtonFactory and PanelFactory
 */
public class EditTransactionDialog {
    private final JFrame parent;
    private final String transactionType;
    private final String originalDate;
    private final String originalCategory;
    private final double originalAmount;
    private final String originalComment;
    private final ButtonFactory buttonFactory;
    private final PanelFactory panelFactory;
    
    private JTextField amountField;
    private JComboBox<String> categoryCombo;
    private JTextField dateField;
    private JTextArea commentArea;
    private boolean confirmed = false;
    private TransactionData.Transaction updatedTransaction;
    
    public EditTransactionDialog(JFrame parent, String type, String originalDate, 
                                 String originalCategory, double originalAmount, 
                                 String originalComment, ButtonFactory buttonFactory, 
                                 PanelFactory panelFactory) {
        this.parent = parent;
        this.transactionType = type;
        this.originalDate = originalDate;
        this.originalCategory = originalCategory;
        this.originalAmount = originalAmount;
        this.originalComment = originalComment;
        this.buttonFactory = buttonFactory;
        this.panelFactory = panelFactory;
    }
    
    public boolean showDialog() {
        JDialog dialog = createDialog();
        dialog.setVisible(true);
        return confirmed;
    }
    
    private JDialog createDialog() {
        JDialog dialog = new JDialog(parent, "Edit " + transactionType, true);
        dialog.setSize(450, 450);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());
        
        // Content panel using PanelFactory
        JPanel contentPanel = createContentPanel();
        
        // Button panel using ButtonFactory
        JPanel buttonPanel = createButtonPanel(dialog);
        
        // Main container
        JPanel mainPanel = panelFactory.createBorderPanel();
        mainPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        
        return dialog;
    }
    
    private JPanel createContentPanel() {
        JPanel contentPanel = panelFactory.createPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Amount field (pre-filled)
        amountField = new JTextField(String.valueOf(originalAmount), 20);
        contentPanel.add(createFieldRow("Amount (₱):", amountField));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Category dropdown (pre-selected) with "Create Category" option
        categoryCombo = createCategoryComboBox();
        contentPanel.add(createFieldRow("Category:", categoryCombo));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Date field (pre-filled)
        dateField = new JTextField(originalDate, 20);
        contentPanel.add(createFieldRow("Date (YYYY-MM-DD):", dateField));
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Comment area (pre-filled)
        JLabel commentLabel = new JLabel("Comment (optional):");
        commentLabel.setForeground(UITheme.TEXT_COLOR);
        commentLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        commentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(commentLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        
        commentArea = new JTextArea(originalComment, 4, 20);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(commentArea);
        scrollPane.setMaximumSize(new Dimension(350, 100));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(scrollPane);
        
        return contentPanel;
    }
    
    private JComboBox<String> createCategoryComboBox() {
        Set<String> categories = TransactionData.getCategories(transactionType);
        String[] categoryArray = categories.toArray(new String[0]);
        Arrays.sort(categoryArray);
        
        String[] categoriesWithCreate = new String[categoryArray.length + 1];
        System.arraycopy(categoryArray, 0, categoriesWithCreate, 0, categoryArray.length);
        categoriesWithCreate[categoryArray.length] = "➕ Create Category";
        
        JComboBox<String> combo = new JComboBox<>(categoriesWithCreate);
        combo.setMaximumSize(new Dimension(350, 30));
        combo.setSelectedItem(originalCategory);
        combo.addActionListener(e -> handleCategorySelection(combo));
        
        return combo;
    }
    
    private JPanel createButtonPanel(JDialog dialog) {
        JPanel buttonPanel = panelFactory.createFlowPanel(FlowLayout.RIGHT, 10, 10);
        buttonPanel.setBackground(UITheme.LIGHTER_PRIMARY_GREEN);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
        
        JButton cancelBtn = buttonFactory.createButton("Cancel", new Dimension(120, 40));
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        JButton saveBtn = buttonFactory.createButton("Save", new Dimension(120, 40));
        saveBtn.addActionListener(e -> handleSave(dialog));
        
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
    
    private void handleCategorySelection(JComboBox<String> combo) {
        if (combo.getSelectedItem().toString().equals("➕ Create Category")) {
            String newCategory = JOptionPane.showInputDialog(
                parent,
                "Enter new category name:",
                "Create Category",
                JOptionPane.PLAIN_MESSAGE
            );
            
            if (newCategory != null && !newCategory.trim().isEmpty()) {
                newCategory = newCategory.trim();
                TransactionData.addCustomCategory(transactionType, newCategory);
                
                // Rebuild dropdown
                Set<String> categories = TransactionData.getCategories(transactionType);
                String[] categoryArray = categories.toArray(new String[0]);
                Arrays.sort(categoryArray);
                
                String[] categoriesWithCreate = new String[categoryArray.length + 1];
                System.arraycopy(categoryArray, 0, categoriesWithCreate, 0, categoryArray.length);
                categoriesWithCreate[categoryArray.length] = "➕ Create Category";
                
                combo.setModel(new DefaultComboBoxModel<>(categoriesWithCreate));
                combo.setSelectedItem(newCategory);
            } else {
                // If cancelled, revert to original category
                combo.setSelectedItem(originalCategory);
            }
        }
    }
    
    private void handleSave(JDialog dialog) {
        // Validate amount
        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Please enter an amount.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                JOptionPane.showMessageDialog(dialog, "Amount must be positive.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "Invalid amount format.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate category
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null || category.equals("➕ Create Category")) {
            JOptionPane.showMessageDialog(dialog, "Please select a category.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate date
        String date = dateField.getText().trim();
        if (date.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Please enter a date.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate date format
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String comment = commentArea.getText().trim();
        
        // Create updated transaction
        updatedTransaction = new TransactionData.Transaction(
            transactionType, date, category, amount, comment
        );
        
        confirmed = true;
        dialog.dispose();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public TransactionData.Transaction getUpdatedTransaction() {
        return updatedTransaction;
    }
}