package com.mycompany.labopr.ui.panels;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.observer.PanelObserver;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.factories.RoundedButtonFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/**
 * SettingsPanel - REDESIGNED: Simplified with only Appearance and Data Management
 * REMOVED: Currency and Date Format settings completely
 */
public class SettingsPanel extends JPanel implements UITheme.ThemeChangeListener {
    private final DataFacade dataFacade;
    private final JFrame parentFrame;
    private final ButtonFactory buttonFactory;
    private final PanelFactory panelFactory;
    
    private JButton themeToggleBtn;
    
    public SettingsPanel(JFrame parent, DataFacade dataFacade,
                        ButtonFactory buttonFactory, PanelFactory panelFactory) {
        this.parentFrame = parent;
        this.dataFacade = dataFacade;
        this.buttonFactory = buttonFactory;
        this.panelFactory = panelFactory;
        
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.PRIMARY_GREEN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        UITheme.addThemeChangeListener(this);
        
        initComponents();
    }
    
    private void initComponents() {
        // Title - Left-aligned
        JPanel topPanel = panelFactory.createPanel(new BorderLayout());
        topPanel.setBackground(UITheme.PRIMARY_GREEN);
        
        JLabel titleLabel = new JLabel("Settings and Data Management");
        titleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 32));
        titleLabel.setForeground(UITheme.TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // Theme toggle in top-right corner
        JPanel rightPanel = panelFactory.createFlowPanel(FlowLayout.RIGHT, 0, 0);
        themeToggleBtn = buttonFactory.createThemeToggleButton();
        themeToggleBtn.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.revalidate();
                window.repaint();
            }
        });
        rightPanel.add(themeToggleBtn);
        topPanel.add(rightPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Center content panel
        JPanel centerPanel = panelFactory.createPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        
        // Add vertical spacing from top
        centerPanel.add(Box.createVerticalStrut(40));
        
        // Appearance section
        centerPanel.add(createAppearanceSection());
        centerPanel.add(Box.createVerticalStrut(30));
        
        // Data Management section
        centerPanel.add(createDataManagementSection());
        
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(UITheme.PRIMARY_GREEN);
        scrollPane.setBorder(null);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * NEW: Appearance section with Dark/Light mode toggle
     */
    private JPanel createAppearanceSection() {
        JPanel section = panelFactory.createPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xcccccc), 1),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        section.setMaximumSize(new Dimension(800, Integer.MAX_VALUE));
        section.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Section title - centered
        JPanel titlePanel = panelFactory.createFlowPanel(FlowLayout.CENTER, 0, 0);
        JLabel titleLabel = new JLabel("Theme Mode");
        titleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 24));
        titleLabel.setForeground(new Color(0x333333));
        titlePanel.add(titleLabel);
        section.add(titlePanel);
        section.add(Box.createVerticalStrut(25));
        
        // Theme mode toggle - centered
        JPanel modePanel = panelFactory.createPanel();
        modePanel.setLayout(new BoxLayout(modePanel, BoxLayout.Y_AXIS));
        modePanel.setOpaque(false);
        modePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel togglePanel = panelFactory.createFlowPanel(FlowLayout.CENTER, 10, 10);
        
        JButton lightModeBtn = buttonFactory.createToggleButton("Light Mode", !UITheme.isDarkMode());
        JButton darkModeBtn = buttonFactory.createToggleButton("Dark Mode", UITheme.isDarkMode());
        
        lightModeBtn.setPreferredSize(new Dimension(140, 45));
        darkModeBtn.setPreferredSize(new Dimension(140, 45));
        
        lightModeBtn.addActionListener(e -> {
            if (UITheme.isDarkMode()) {
                UITheme.toggleDarkMode();
                buttonFactory.updateToggleButtonState(lightModeBtn, true);
                buttonFactory.updateToggleButtonState(darkModeBtn, false);
                Window window = SwingUtilities.getWindowAncestor(this);
                if (window != null) {
                    window.revalidate();
                    window.repaint();
                }
            }
        });
        
        darkModeBtn.addActionListener(e -> {
            if (!UITheme.isDarkMode()) {
                UITheme.toggleDarkMode();
                buttonFactory.updateToggleButtonState(darkModeBtn, true);
                buttonFactory.updateToggleButtonState(lightModeBtn, false);
                Window window = SwingUtilities.getWindowAncestor(this);
                if (window != null) {
                    window.revalidate();
                    window.repaint();
                }
            }
        });
        
        togglePanel.add(lightModeBtn);
        togglePanel.add(darkModeBtn);
        
        modePanel.add(Box.createVerticalStrut(12));
        modePanel.add(togglePanel);
        
        section.add(modePanel);
        
        return section;
    }
    
    /**
     * Data Management section with green buttons
     */
    private JPanel createDataManagementSection() {
        JPanel section = panelFactory.createPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xcccccc), 1),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        section.setMaximumSize(new Dimension(800, Integer.MAX_VALUE));
        section.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Section title - centered
        JPanel titlePanel = panelFactory.createFlowPanel(FlowLayout.CENTER, 0, 0);
        JLabel titleLabel = new JLabel("Data Management");
        titleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 24));
        titleLabel.setForeground(new Color(0x333333));
        titlePanel.add(titleLabel);
        section.add(titlePanel);
        section.add(Box.createVerticalStrut(25));
        
        // Buttons panel - centered with green buttons
        JPanel buttonsPanel = panelFactory.createPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        RoundedButtonFactory factory = (RoundedButtonFactory) buttonFactory;
        
        // Export Data button
        JButton exportBtn = factory.createGreenButton("Export Data", new Dimension(240, 50));
        exportBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exportBtn.addActionListener(e -> handleExportData());
        
        // Import Data button
        JButton importBtn = factory.createGreenButton("Import Data", new Dimension(240, 50));
        importBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        importBtn.addActionListener(e -> handleImportData());
        
        // Reset All Data button
        JButton resetBtn = factory.createGreenButton("Reset All Data", new Dimension(240, 50));
        resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetBtn.addActionListener(e -> handleResetData());
        
        buttonsPanel.add(exportBtn);
        buttonsPanel.add(Box.createVerticalStrut(15));
        buttonsPanel.add(importBtn);
        buttonsPanel.add(Box.createVerticalStrut(15));
        buttonsPanel.add(resetBtn);
        
        section.add(buttonsPanel);
        
        return section;
    }
    
    /**
     * Export all user data to CSV file
     */
    private void handleExportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Data");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("kwartrack_export.csv"));
        
        int result = fileChooser.showSaveDialog(parentFrame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filepath = file.getAbsolutePath();
            if (!filepath.endsWith(".csv")) {
                filepath += ".csv";
            }
            
            if (dataFacade.exportData(filepath)) {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Data exported successfully to:\n" + filepath,
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Failed to export data. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    
    /**
     * Import data from CSV file
     */
    private void handleImportData() {
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Importing data will add to your existing data.\n" +
            "It's recommended to export your current data first as a backup.\n\n" +
            "Continue with import?",
            "Confirm Import",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Import Data");
            fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
            
            int result = fileChooser.showOpenDialog(parentFrame);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                
                if (dataFacade.importData(file.getAbsolutePath())) {
                    JOptionPane.showMessageDialog(
                        parentFrame,
                        "Data imported successfully!\nAll panels will refresh automatically.",
                        "Import Complete",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    PanelObserver.getInstance().notifyObservers();
                } else {
                    JOptionPane.showMessageDialog(
                        parentFrame,
                        "Failed to import data. Please check the file format.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }
    }
    
    /**
     * Reset all user data (transactions, budgets, balance)
     */
    private void handleResetData() {
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Are you sure you want to reset all data?\n\n" +
            "This will permanently delete:\n" +
            "• All transactions\n" +
            "• All budget goals\n" +
            "• Balance information\n\n" +
            "This action cannot be undone!",
            "Confirm Reset",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (dataFacade.resetAllData()) {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "All data has been reset successfully.",
                    "Reset Complete",
                    JOptionPane.INFORMATION_MESSAGE
                );
                PanelObserver.getInstance().notifyObservers();
            } else {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Failed to reset data. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    
    @Override
    public void onThemeChanged() {
        setBackground(UITheme.PRIMARY_GREEN);
        repaint();
    }
    
    public void cleanup() {
        UITheme.removeThemeChangeListener(this);
    }
}