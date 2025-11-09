package com.mycompany.labopr.ui.panels;

import com.mycompany.labopr.data.DataFacade;
import com.mycompany.labopr.data.DataFacade.DashboardData;
import com.mycompany.labopr.data.DataFacade.AnalyticsSummary;
import com.mycompany.labopr.data.AnalyticsData.MonthlyData;
import com.mycompany.labopr.data.AnalyticsData.CategorySpending;
import com.mycompany.labopr.data.TransactionData.Transaction;
import com.mycompany.labopr.observer.PanelObserver;
import com.mycompany.labopr.observer.Refreshable;
import com.mycompany.labopr.ui.factories.ButtonFactory;
import com.mycompany.labopr.ui.factories.PanelFactory;
import com.mycompany.labopr.ui.theme.UITheme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * DashboardPanel - Factory Method Pattern Refactored
 * Uses injected ButtonFactory and PanelFactory for all UI component creation
 */
public class DashboardPanel extends JPanel implements UITheme.ThemeChangeListener, Refreshable {
    
    private final DataFacade dataFacade;
    private final JFrame parentFrame;
    private final ButtonFactory buttonFactory;
    private final PanelFactory panelFactory;
    
    private String currentMonth;
    
    private JLabel balanceValueLabel;
    private JLabel incomeValueLabel;
    private JLabel expensesValueLabel;
    private JLabel savingsValueLabel;
    private JComboBox<String> monthSelector;
    private JPanel metricsPanel;
    private JPanel chartsPanel;
    private JPanel topCategoriesPanel;
    private JTable recentTransactionsTable;
    private DefaultTableModel transactionTableModel;
    private JLabel budgetStatusLabel;
    private JButton themeToggleBtn;
    
    public DashboardPanel(JFrame parentFrame, DataFacade dataFacade, 
                         ButtonFactory buttonFactory, PanelFactory panelFactory) {
        this.parentFrame = parentFrame;
        this.dataFacade = dataFacade;
        this.buttonFactory = buttonFactory;
        this.panelFactory = panelFactory;
        this.currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
        
        setLayout(new BorderLayout());
        setBackground(UITheme.PRIMARY_GREEN);
        
        UITheme.addThemeChangeListener(this);
        PanelObserver.getInstance().registerObserver(this);
        
        initComponents();
        loadDashboardData();
    }
    
    @Override
    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            loadDashboardData();
        });
    }
    
    private void initComponents() {
        JPanel mainContentPanel = panelFactory.createPanel(new GridBagLayout());
        mainContentPanel.setBackground(UITheme.PRIMARY_GREEN);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        
        mainContentPanel.add(createTitleSection(), gbc);
        
        gbc.gridy++;
        mainContentPanel.add(createOverviewSection(), gbc);
        
        gbc.gridy++;
        gbc.insets = new Insets(10, 0, 10, 0);
        mainContentPanel.add(createMonthSelectorSection(), gbc);
        
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 20, 0);
        mainContentPanel.add(createAnalyticsMetricsSection(), gbc);
        
        gbc.gridy++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.4;
        mainContentPanel.add(createChartsSection(), gbc);
        
        gbc.gridy++;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainContentPanel.add(createTopCategoriesSection(), gbc);
        
        gbc.gridy++;
        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.BOTH;
        mainContentPanel.add(createRecentTransactionsSection(), gbc);
        
        JScrollPane scrollPane = new JScrollPane(mainContentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(UITheme.PRIMARY_GREEN);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createTitleSection() {
        JPanel panel = panelFactory.createPanel(UITheme.PRIMARY_GREEN);
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = createSectionTitle("Dashboard Overview", 32);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, BorderLayout.WEST);
        
        JPanel rightPanel = panelFactory.createFlowPanel(FlowLayout.RIGHT, 5, 0);
        themeToggleBtn = buttonFactory.createThemeToggleButton();
        themeToggleBtn.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.revalidate();
                window.repaint();
            }
        });
        rightPanel.add(themeToggleBtn);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createOverviewSection() {
        JPanel section = panelFactory.createPanel(new GridBagLayout());
        section.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);
        
        JLabel sectionTitle = createSectionTitle("Financial Overview", 24);
        section.add(sectionTitle, gbc);
        
        gbc.gridy++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        
        JPanel cardsContainer = panelFactory.createPanel(new GridLayout(1, 4, 15, 0));
        cardsContainer.setOpaque(false);
        
        balanceValueLabel = new JLabel("₱0.00");
        incomeValueLabel = new JLabel("₱0.00");
        expensesValueLabel = new JLabel("₱0.00");
        savingsValueLabel = new JLabel("₱0.00");
        
        cardsContainer.add(createResponsiveOverviewCard("Current Balance", balanceValueLabel, new Color(0x7ed957)));
        cardsContainer.add(createResponsiveOverviewCard("Monthly Income", incomeValueLabel, new Color(0x4fc3f7)));
        cardsContainer.add(createResponsiveOverviewCard("Monthly Expenses", expensesValueLabel, new Color(0xe57373)));
        cardsContainer.add(createResponsiveOverviewCard("Monthly Savings", savingsValueLabel, new Color(0x66bb6a)));
        
        section.add(cardsContainer, gbc);
        
        gbc.gridy++;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(15, 0, 0, 0);
        
        JPanel statusPanel = panelFactory.createFlowPanel(FlowLayout.CENTER, 0, 0);
        budgetStatusLabel = new JLabel("");
        budgetStatusLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        statusPanel.add(budgetStatusLabel);
        
        section.add(statusPanel, gbc);
        
        return section;
    }
    
    private JPanel createResponsiveOverviewCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = panelFactory.createRoundedPanel(Color.WHITE, 15);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 2),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        titleLabel.setForeground(Color.DARK_GRAY);
        card.add(titleLabel, gbc);
        
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        valueLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        valueLabel.setForeground(accentColor);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valueLabel, gbc);
        
        return card;
    }
    
    private JPanel createMonthSelectorSection() {
        JPanel panel = panelFactory.createFlowPanel(FlowLayout.CENTER, 10, 5);
        
        JLabel monthLabel = new JLabel("Analytics for Month:");
        monthLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 16));
        monthLabel.setForeground(UITheme.TEXT_COLOR);
        
        String[] months = generateMonthOptions();
        monthSelector = new JComboBox<>(months);
        monthSelector.setSelectedItem(currentMonth);
        monthSelector.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        monthSelector.setPreferredSize(new Dimension(150, 30));
        monthSelector.addActionListener(e -> {
            currentMonth = (String) monthSelector.getSelectedItem();
            loadAnalyticsData();
        });
        
        panel.add(monthLabel);
        panel.add(monthSelector);
        
        return panel;
    }
    
    private JPanel createAnalyticsMetricsSection() {
        JPanel section = panelFactory.createPanel(new GridBagLayout());
        section.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);
        
        JLabel sectionTitle = createSectionTitle("Monthly Analytics", 24);
        section.add(sectionTitle, gbc);
        
        gbc.gridy++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        
        metricsPanel = panelFactory.createPanel(new GridLayout(1, 4, 15, 0));
        metricsPanel.setOpaque(false);
        
        section.add(metricsPanel, gbc);
        
        return section;
    }
    
    private JPanel createChartsSection() {
        JPanel section = panelFactory.createPanel(new GridBagLayout());
        section.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);
        
        JLabel sectionTitle = createSectionTitle("Visual Analytics", 24);
        section.add(sectionTitle, gbc);
        
        gbc.gridy++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        
        chartsPanel = panelFactory.createPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setOpaque(false);
        
        section.add(chartsPanel, gbc);
        
        return section;
    }
    
    private JPanel createTopCategoriesSection() {
        JPanel section = panelFactory.createPanel(new GridBagLayout());
        section.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);
        
        JLabel sectionTitle = createSectionTitle("Top Spending Categories", 24);
        section.add(sectionTitle, gbc);
        
        gbc.gridy++;
        topCategoriesPanel = panelFactory.createFlowPanel(FlowLayout.CENTER, 15, 10);
        
        section.add(topCategoriesPanel, gbc);
        
        return section;
    }
    
    private JPanel createRecentTransactionsSection() {
        JPanel section = panelFactory.createPanel(new GridBagLayout());
        section.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);
        
        JLabel sectionTitle = createSectionTitle("Recent Transactions", 24);
        section.add(sectionTitle, gbc);
        
        gbc.gridy++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        
        String[] columnNames = {"Date", "Type", "Category", "Amount"};
        transactionTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        recentTransactionsTable = new JTable(transactionTableModel);
        recentTransactionsTable.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        recentTransactionsTable.setRowHeight(30);
        recentTransactionsTable.getTableHeader().setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        recentTransactionsTable.getTableHeader().setBackground(UITheme.BUTTON_BG);
        recentTransactionsTable.getTableHeader().setForeground(UITheme.BUTTON_TEXT);
        recentTransactionsTable.setFillsViewportHeight(true);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        recentTransactionsTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        JScrollPane scrollPane = new JScrollPane(recentTransactionsTable);
        scrollPane.setBackground(Color.WHITE);
        
        section.add(scrollPane, gbc);
        
        return section;
    }
    
    private JLabel createSectionTitle(String text, int fontSize) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, fontSize));
        label.setForeground(UITheme.TEXT_COLOR);
        return label;
    }
    
    private String[] generateMonthOptions() {
        List<String> months = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        
        cal.add(Calendar.MONTH, -11);
        
        for (int i = 0; i < 24; i++) {
            months.add(sdf.format(cal.getTime()));
            cal.add(Calendar.MONTH, 1);
        }
        
        return months.toArray(new String[0]);
    }
    
    private void loadDashboardData() {
        DashboardData data = dataFacade.getDashboardData(currentMonth);
        
        balanceValueLabel.setText("₱" + String.format("%,.2f", data.currentBalance));
        incomeValueLabel.setText("₱" + String.format("%,.2f", data.monthlyIncome));
        expensesValueLabel.setText("₱" + String.format("%,.2f", data.monthlyExpenses));
        savingsValueLabel.setText("₱" + String.format("%,.2f", data.monthlySavings));
        
        if (data.isOverBudget) {
            budgetStatusLabel.setText("⚠️ Warning: You are over budget for this month");
            budgetStatusLabel.setForeground(new Color(0xe57373));
        } else {
            budgetStatusLabel.setText("✓ You are within your budget");
            budgetStatusLabel.setForeground(Color.BLACK);
        }
        
        transactionTableModel.setRowCount(0);
        for (Transaction t : data.recentTransactions) {
            transactionTableModel.addRow(new Object[]{
                t.date,
                t.type,
                t.category,
                "₱" + String.format("%,.2f", t.amount)
            });
        }
        
        loadAnalyticsData();
    }
    
    private void loadAnalyticsData() {
        AnalyticsSummary analytics = dataFacade.getAnalyticsSummary(currentMonth);
        
        metricsPanel.removeAll();
        
        metricsPanel.add(createResponsiveMetricCard("Total Income", analytics.totalIncome, new Color(0x7ed957), false));
        metricsPanel.add(createResponsiveMetricCard("Total Expenses", analytics.totalExpenses, new Color(0xe57373), false));
        
        Color savingsColor = analytics.netSavings >= 0 ? new Color(0x66bb6a) : new Color(0xef5350);
        metricsPanel.add(createResponsiveMetricCard("Net Savings", analytics.netSavings, savingsColor, false));
        
        Color rateColor = analytics.savingsRate >= 0 ? new Color(0x66bb6a) : new Color(0xef5350);
        metricsPanel.add(createResponsiveMetricCard("Savings Rate", analytics.savingsRate, rateColor, true));
        
        metricsPanel.revalidate();
        metricsPanel.repaint();
        
        loadCharts(analytics);
        loadTopCategories(analytics);
    }
    
    private JPanel createResponsiveMetricCard(String label, double value, Color accentColor, boolean isPercentage) {
        JPanel card = panelFactory.createRoundedPanel(Color.WHITE, 15);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 2),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);
        
        JLabel labelText = new JLabel(label, SwingConstants.CENTER);
        labelText.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        labelText.setForeground(Color.DARK_GRAY);
        card.add(labelText, gbc);
        
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        
        String valueText = isPercentage ? 
            String.format("%.1f%%", value) : 
            "₱" + String.format("%,.2f", value);
        
        JLabel valueLabel = new JLabel(valueText, SwingConstants.CENTER);
        valueLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        valueLabel.setForeground(accentColor);
        card.add(valueLabel, gbc);
        
        return card;
    }
    
    private void loadCharts(AnalyticsSummary analytics) {
        chartsPanel.removeAll();
        
        ChartPanel pieChart = new ChartPanel("Spending by Category", analytics.spendingByCategory);
        chartsPanel.add(pieChart);
        
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        List<String> trendMonths = new ArrayList<>();
        
        try {
            cal.setTime(sdf.parse(currentMonth));
        } catch (Exception e) {
            cal = Calendar.getInstance();
        }
        
        cal.add(Calendar.MONTH, -2);
        for (int i = 0; i < 3; i++) {
            trendMonths.add(sdf.format(cal.getTime()));
            cal.add(Calendar.MONTH, 1);
        }
        
        Map<String, MonthlyData> trendData = dataFacade.getIncomeExpensesTrend(trendMonths);
        ChartPanel barChart = new ChartPanel("Income vs Expenses Trend", trendData, true);
        chartsPanel.add(barChart);
        
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }
    
    private void loadTopCategories(AnalyticsSummary analytics) {
        topCategoriesPanel.removeAll();
        
        if (analytics.topCategories.isEmpty()) {
            topCategoriesPanel.revalidate();
            topCategoriesPanel.repaint();
            return;
        }
        
        Color[] colors = {
            new Color(0xff6b6b),
            new Color(0xfeca57),
            new Color(0x48dbfb)
        };
        
        for (int i = 0; i < analytics.topCategories.size(); i++) {
            CategorySpending cat = analytics.topCategories.get(i);
            JPanel card = createTopCategoryCard(i + 1, cat.category, cat.amount, colors[i]);
            topCategoriesPanel.add(card);
        }
        
        topCategoriesPanel.revalidate();
        topCategoriesPanel.repaint();
    }
    
    private JPanel createTopCategoryCard(int rank, String category, double amount, Color accentColor) {
        JPanel card = panelFactory.createPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 2),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        card.setPreferredSize(new Dimension(220, 90));
        
        JLabel rankLabel = new JLabel("#" + rank);
        rankLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        rankLabel.setForeground(accentColor);
        rankLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel categoryLabel = new JLabel(category);
        categoryLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 14));
        categoryLabel.setForeground(Color.DARK_GRAY);
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel amountLabel = new JLabel("₱" + String.format("%,.2f", amount));
        amountLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        amountLabel.setForeground(Color.BLACK);
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(rankLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(categoryLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(amountLabel);
        
        return card;
    }
    
    @Override
    public void onThemeChanged() {
        setBackground(UITheme.PRIMARY_GREEN);
        recentTransactionsTable.getTableHeader().setBackground(UITheme.BUTTON_BG);
        recentTransactionsTable.getTableHeader().setForeground(UITheme.BUTTON_TEXT);
        repaint();
    }
    
    public void cleanup() {
        PanelObserver.getInstance().unregisterObserver(this);
        UITheme.removeThemeChangeListener(this);
    }
}