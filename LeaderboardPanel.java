import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.util.List;

/**
 * Leaderboards panel showing top scores for each game
 */
public class LeaderboardPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JTabbedPane tabbedPane;
    private JTable mathLeaderboardTable;
    private JTable memoryLeaderboardTable;
    private JTable logicLeaderboardTable;
    private JButton backButton;
    private JButton refreshButton;

    // Theme colors
    private static final Color PRIMARY_COLOR = new Color(255, 105, 180);   // Hot Pink
    private static final Color SECONDARY_COLOR = new Color(255, 182, 193); // Light Pink
    private static final Color SUCCESS_COLOR = new Color(219, 112, 147);   // Darker Pink
    
    // CHANGED: Changed from WHITE to BLACK for visibility on light buttons
    private static final Color HEADER_TEXT_COLOR = Color.BLACK; 
    
    private static final Color TABLE_ROW_HIGHLIGHT = new Color(255, 240, 245);

    public LeaderboardPanel(UpdatedMainGUI mainGUI) {
        this.mainGUI = mainGUI;
        initComponents();
        applyTheme(); 
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel(" Leaderboards", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        // Ensure main title is visible (Cyan/Blue usually looks good on dark, or use Primary Pink)
        titleLabel.setForeground(Color.CYAN); 

        backButton = createStyledButton("← Back to Menu", UpdatedMainGUI.SECONDARY_COLOR);
        backButton.addActionListener(e -> mainGUI.showMainMenuPanel());

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Control Panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);

        refreshButton = createStyledButton(" Refresh All", UpdatedMainGUI.SUCCESS_COLOR);
        refreshButton.addActionListener(e -> refreshAllLeaderboards());
        controlPanel.add(refreshButton);

        add(controlPanel, BorderLayout.SOUTH);

        // Tabbed Panels for each game
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        tabbedPane.setForeground(Color.WHITE); // Tab text color

        // Math Game Leaderboard
        JPanel mathPanel = createLeaderboardPanel(" Math Challenge");
        mathLeaderboardTable = createLeaderboardTable();
        mathPanel.add(new JScrollPane(mathLeaderboardTable), BorderLayout.CENTER);
        tabbedPane.addTab("Math Game", mathPanel);

        // Memory Game Leaderboard
        JPanel memoryPanel = createLeaderboardPanel(" Memory Master");
        memoryLeaderboardTable = createLeaderboardTable();
        memoryPanel.add(new JScrollPane(memoryLeaderboardTable), BorderLayout.CENTER);
        tabbedPane.addTab("Memory Game", memoryPanel);

        // Logic Game Leaderboard
        JPanel logicPanel = createLeaderboardPanel(" Logic Puzzles");
        logicLeaderboardTable = createLeaderboardTable();
        logicPanel.add(new JScrollPane(logicLeaderboardTable), BorderLayout.CENTER);
        tabbedPane.addTab("Logic Game", logicPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Load initial data
        refreshAllLeaderboards();
    }

    private void applyTheme() {
        // Apply theme to buttons
        backButton.setBackground(PRIMARY_COLOR);
        backButton.setForeground(HEADER_TEXT_COLOR); // Now Black

        refreshButton.setBackground(PRIMARY_COLOR);
        refreshButton.setForeground(HEADER_TEXT_COLOR); // Now Black

        // Apply theme to tabbedPane
        tabbedPane.setBackground(SECONDARY_COLOR);
        
        // Apply theme to tables
        JTable[] tables = { mathLeaderboardTable, memoryLeaderboardTable, logicLeaderboardTable };
        for (JTable table : tables) {
            table.setBackground(Color.BLACK);
            // FIXED: Body text should be White to be visible on Black background
            table.setForeground(Color.WHITE); 
            table.setSelectionBackground(TABLE_ROW_HIGHLIGHT);
            table.setSelectionForeground(Color.BLACK);
            
            // FIXED: Explicitly style the header to be visible
            JTableHeader header = table.getTableHeader();
            header.setBackground(SECONDARY_COLOR); // Pink Header Background
            header.setForeground(Color.BLACK);     // Black Header Text
            header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }
    }

    private JPanel createLeaderboardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        panel.add(titleLabel, BorderLayout.NORTH);
        return panel;
    }

    private JTable createLeaderboardTable() {
        String[] columnNames = {"Rank", "Player", "Score", "Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) { return String.class; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(35);
        
        // Header styling is further reinforced in applyTheme()
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);

                // Highlight current player
                Player currentPlayer = mainGUI.getCurrentPlayer();
                if (currentPlayer != null && column == 1 && 
                    value != null && value.equals(currentPlayer.getUserName())) {
                    c.setBackground(TABLE_ROW_HIGHLIGHT);
                    c.setForeground(Color.BLACK); // Text black on highlight
                    c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                } else {
                    // Standard Rows
                    if (!isSelected) {
                        c.setBackground(Color.BLACK);
                        c.setForeground(Color.WHITE); // White text on black background
                    } else {
                        // Keep selection colors
                        c.setForeground(table.getSelectionForeground());
                        c.setBackground(table.getSelectionBackground());
                    }
                    c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                }

                // Style rank column specifically
                if (column == 0) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (row == 0) setForeground(new Color(255, 215, 0)); // Gold
                    else if (row == 1) setForeground(new Color(192, 192, 192)); // Silver
                    else if (row == 2) setForeground(new Color(205, 127, 50)); // Bronze
                    // Ranks 4+ keep default color set above
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        });

        return table;
    }

   private JButton createStyledButton(String text, Color color) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // Make button opaque so background shows
    button.setOpaque(true);
    button.setContentAreaFilled(true); 
    button.setBackground(color != null ? color : PRIMARY_COLOR);
    // Use the black text color constant
    button.setForeground(HEADER_TEXT_COLOR); 

    // Hover effect
    button.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            button.setBackground(button.getBackground().darker());
        }
        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            button.setBackground(color != null ? color : PRIMARY_COLOR);
        }
    });

    return button;
}

    private void refreshAllLeaderboards() {
        refreshLeaderboard("math", mathLeaderboardTable);
        refreshLeaderboard("memory", memoryLeaderboardTable);
        refreshLeaderboard("logic", logicLeaderboardTable);
    }

    private void refreshLeaderboard(String gameType, JTable table) {
        SwingWorker<List<LeaderboardEntry>, Void> worker = 
            new SwingWorker<List<LeaderboardEntry>, Void>() {
                @Override
                protected List<LeaderboardEntry> doInBackground() throws Exception {
                    GameHistoryManager historyManager = mainGUI.getGameManager().getHistoryManager();
                    return historyManager.getLeaderboard(gameType, 10);
                }

                @Override
                protected void done() {
                    try {
                        List<LeaderboardEntry> leaderboard = get();
                        DefaultTableModel model = (DefaultTableModel) table.getModel();
                        model.setRowCount(0);

                        if (leaderboard.isEmpty()) {
                            model.addRow(new Object[]{"-", "No scores yet", "-", "-"});
                        } else {
                            int rank = 1;
                            for (LeaderboardEntry entry : leaderboard) {
                                model.addRow(new Object[]{
                                    getRankIcon(rank),
                                    entry.getPlayerName(),
                                    entry.getScore(),
                                    "Recent"
                                });
                                rank++;
                            }
                        }

                        int tabIndex = -1;
                        switch (gameType) {
                            case "math": tabIndex = 0; break;
                            case "memory": tabIndex = 1; break;
                            case "logic": tabIndex = 2; break;
                        }

                        if (tabIndex >= 0) {
                            String title = tabbedPane.getTitleAt(tabIndex);
                            title = title.replaceAll(" \\(\\d+\\)", "") + 
                                    " (" + leaderboard.size() + ")";
                            tabbedPane.setTitleAt(tabIndex, title);
                        }

                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(LeaderboardPanel.this,
                                "Error loading leaderboard: " + e.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };

        worker.execute();
    }

    public void refresh() { refreshAllLeaderboards(); }

    private String getRankIcon(int rank) {
        switch (rank) {
            case 1: return "1st " + rank;
            case 2: return "2nd " + rank;
            case 3: return "3rd " + rank;
            default: return String.valueOf(rank);
        }
    }
}