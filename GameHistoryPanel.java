import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Game history and statistics panel
 * Improved for high contrast and better visibility.
 */
public class GameHistoryPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> gameTypeFilter;
    private JComboBox<String> timeFilter;
    private JButton backButton;
    private JButton refreshButton;
    private JButton exportButton;
    private JButton clearButton;
    private JLabel statsLabel;
    private JTextArea statsArea;
    
    public GameHistoryPanel(UpdatedMainGUI mainGUI) {
        this.mainGUI = mainGUI;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        // --- Header Panel ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel(" Game History", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        backButton = createStyledButton("← Back to Menu", UpdatedMainGUI.SECONDARY_COLOR);
        backButton.addActionListener(e -> mainGUI.showMainMenuPanel());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // --- Filter Panel ---
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // Labels for filters - set to Primary color or White depending on your background preference
        // Assuming dark background, we make labels light, or Primary color if it pops.
        JLabel typeLabel = new JLabel("Game Type:");
        typeLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR); 
        filterPanel.add(typeLabel);

        gameTypeFilter = new JComboBox<>(new String[]{"All Games", "Math Game", "Memory Game", "Logic Game"});
        gameTypeFilter.addActionListener(e -> refreshHistory());
        filterPanel.add(gameTypeFilter);
        
        JLabel timeLabel = new JLabel("Time Period:");
        timeLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        filterPanel.add(timeLabel);

        timeFilter = new JComboBox<>(new String[]{"All Time", "Last 7 Days", "Last 30 Days", "Last Year"});
        timeFilter.addActionListener(e -> refreshHistory());
        filterPanel.add(timeFilter);
        
        refreshButton = createSmallButton("🔄 Refresh", UpdatedMainGUI.SUCCESS_COLOR);
        refreshButton.addActionListener(e -> refreshHistory());
        filterPanel.add(refreshButton);
        
        exportButton = createSmallButton("💾 Export", UpdatedMainGUI.WARNING_COLOR);
        exportButton.addActionListener(e -> exportHistory());
        filterPanel.add(exportButton);
        
        clearButton = createSmallButton("🗑 Clear History", UpdatedMainGUI.DANGER_COLOR);
        clearButton.addActionListener(e -> clearHistory());
        filterPanel.add(clearButton);
        
        add(filterPanel, BorderLayout.CENTER);
        
        // --- Main Content Panel ---
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // --- History Table Panel ---
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel tableTitle = new JLabel("Game History");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        
        // Create table
        String[] columnNames = {"Date", "Game", "Score", "Duration", "Coins", "XP", "🏆"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 6) { // Trophy column
                    return Boolean.class;
                }
                return String.class;
            }
        };
        
        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyTable.setRowHeight(30);
        // Ensure row text is black for visibility against white background
        historyTable.setForeground(Color.BLACK); 
        
        // *** FIX: Darkened Table Header Text ***
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyTable.getTableHeader().setBackground(UpdatedMainGUI.PRIMARY_COLOR);
        historyTable.getTableHeader().setForeground(Color.BLACK); // Changed from WHITE to BLACK
        
        historyTable.setFillsViewportHeight(true);
        historyTable.setAutoCreateRowSorter(true);
        
        // Custom renderer for trophy column
        historyTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel();
                label.setHorizontalAlignment(SwingConstants.CENTER);
                if (Boolean.TRUE.equals(value)) {
                    label.setText("🏆");
                    label.setToolTipText("New High Score!");
                }
                // Ensure background matches table selection or default
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                } else {
                    label.setBackground(Color.WHITE);
                }
                label.setOpaque(true);
                return label;
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(historyTable);
        tablePanel.add(tableScroll, BorderLayout.CENTER);
        
        contentPanel.add(tablePanel);
        
        // --- Statistics Panel ---
        JPanel statsPanel = new JPanel(new BorderLayout(10, 10));
        statsPanel.setBackground(Color.PINK);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SUCCESS_COLOR, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel statsTitle = new JLabel(" Statistics");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        // Use Dark Gray on Pink for visibility, or keep Success color if it's dark enough
        statsTitle.setForeground(Color.DARK_GRAY); 
        statsPanel.add(statsTitle, BorderLayout.NORTH);
        
        statsArea = new JTextArea();
        statsArea.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Made Bold for better visibility
        statsArea.setBackground(Color.PINK);
        statsArea.setForeground(Color.BLACK); // *** FIX: Text is now Black ***
        statsArea.setEditable(false);
        statsArea.setLineWrap(true);
        statsArea.setWrapStyleWord(true);
        
        JScrollPane statsScroll = new JScrollPane(statsArea);
        statsScroll.setBorder(null);
        // Make scroll pane transparent to show pink background
        statsScroll.getViewport().setBackground(Color.PINK); 
        statsPanel.add(statsScroll, BorderLayout.CENTER);
        
        statsLabel = new JLabel("Total Games: 0", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statsLabel.setForeground(Color.BLACK); // *** FIX: Text is now Black ***
        statsPanel.add(statsLabel, BorderLayout.SOUTH);
        
        contentPanel.add(statsPanel);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        refreshHistory();
    }
    
    // *** FIX: Changed Button Text Color to BLACK ***
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.BLACK); // Changed from PINK to BLACK
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    // *** FIX: Changed Button Text Color to BLACK ***
    private JButton createSmallButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK); // Changed from PINK to BLACK
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void refreshHistory() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private List<GameRecord> history;
            private PlayerStatistics statistics;
            
            @Override
            protected Void doInBackground() throws Exception {
                Player player = mainGUI.getCurrentPlayer();
                if (player != null) {
                    GameHistoryManager historyManager = mainGUI.getGameManager().getHistoryManager();
                    
                    // Get filtered history
                    String gameType = (String) gameTypeFilter.getSelectedItem();
                    String filterType = gameType.equals("All Games") ? null : 
                                      gameType.replace(" Game", "").toLowerCase();
                    
                    if (filterType != null) {
                        history = historyManager.getGameTypeHistory(player.getUserName(), filterType);
                    } else {
                        history = historyManager.getPlayerHistory(player.getUserName());
                    }
                    
                    // Calculate statistics
                    statistics = historyManager.calculateStatistics(player.getUserName());
                }
                return null;
            }
            
            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    
                    Player player = mainGUI.getCurrentPlayer();
                    if (player != null && history != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                        
                        for (GameRecord record : history) {
                            tableModel.addRow(new Object[]{
                                sdf.format(new Date(record.getTimestamp())),
                                record.getGameType(),
                                record.getScore(),
                                record.getFormattedDuration(),
                                record.getCoinsEarned(),
                                record.getXpEarned(),
                                record.isNewHighScore()
                            });
                        }
                        
                        statsLabel.setText("Total Games: " + history.size());
                        
                        // Update statistics text
                        if (statistics != null) {
                            statsArea.setText(statistics.toDetailedString());
                        }
                    } else {
                        statsLabel.setText("No games played yet");
                        statsArea.setText("Play games to see your statistics here!");
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GameHistoryPanel.this,
                        "Error loading history: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    private void exportHistory() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) {
            JOptionPane.showMessageDialog(this,
                "No player logged in!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File(player.getUserName() + "_history.txt"));
        fileChooser.setDialogTitle("Export Game History");
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    GameHistoryManager historyManager = mainGUI.getGameManager().getHistoryManager();
                    historyManager.exportHistoryToText(player.getUserName(), file.getAbsolutePath());
                    return true;
                }
                
                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(GameHistoryPanel.this,
                                "History exported successfully to:\n" + file.getAbsolutePath(),
                                "Export Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(GameHistoryPanel.this,
                            "Error exporting history: " + e.getMessage(),
                            "Export Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void clearHistory() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to clear ALL game history?\nThis action cannot be undone.",
            "Clear History",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    GameHistoryManager historyManager = mainGUI.getGameManager().getHistoryManager();
                    historyManager.clearHistory();
                    return true;
                }
                
                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(GameHistoryPanel.this,
                                "Game history cleared successfully!",
                                "Clear Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                            refreshHistory();
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(GameHistoryPanel.this,
                            "Error clearing history: " + e.getMessage(),
                            "Clear Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            
            worker.execute();
        }
    }

    public void refresh() {
        refreshHistory();
    }
}