import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.util.List;

/**
 * High scores display panel with personal bests
 */
public class HighScoresPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JTable scoresTable;
    private DefaultTableModel tableModel;
    private JLabel personalBestLabel;
    private JLabel averageScoreLabel;
    private JLabel gamesPlayedLabel;
    private JLabel totalScoreLabel;
    private JComboBox<String> timeRangeCombo;
    private JComboBox<String> gameTypeCombo;
    private JButton backButton;
    private JButton refreshButton;
    private JButton compareButton;
    private JPanel progressPanel;
    
    public HighScoresPanel(UpdatedMainGUI mainGUI) {
        this.mainGUI = mainGUI;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("🏆 High Scores", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        // 1. FIX: Back button text will now be dark
        backButton = createStyledButton("← Back to Menu", UpdatedMainGUI.SECONDARY_COLOR);
        backButton.addActionListener(e -> mainGUI.showMainMenuPanel());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        filterPanel.add(new JLabel("Game Type:"));
        gameTypeCombo = new JComboBox<>(new String[]{"All Games", "Math Game", "Memory Game", "Logic Game"});
        gameTypeCombo.addActionListener(e -> updateScores());
        filterPanel.add(gameTypeCombo);
        
        filterPanel.add(new JLabel("Time Range:"));
        timeRangeCombo = new JComboBox<>(new String[]{"All Time", "This Month", "This Week", "Today"});
        timeRangeCombo.addActionListener(e -> updateScores());
        filterPanel.add(timeRangeCombo);
        
        // 2. FIX: Refresh and Compare buttons text darkened
        refreshButton = createSmallButton("🔄 Refresh", UpdatedMainGUI.SUCCESS_COLOR);
        refreshButton.addActionListener(e -> updateScores());
        filterPanel.add(refreshButton);
        
        compareButton = createSmallButton("📊 Compare", UpdatedMainGUI.WARNING_COLOR);
        compareButton.addActionListener(e -> showComparison());
        filterPanel.add(compareButton);
        
        add(filterPanel, BorderLayout.SOUTH);
        
        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // Left Panel - Statistics
        JPanel statsPanel = new JPanel(new GridBagLayout());
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SUCCESS_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel statsTitle = new JLabel("📊 Your Statistics");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        statsTitle.setForeground(UpdatedMainGUI.SUCCESS_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        statsPanel.add(statsTitle, gbc);
        
        // Personal Best
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        JLabel bestLabel = createStatLabel("Personal Best:");
        statsPanel.add(bestLabel, gbc);
        
        gbc.gridx = 1;
        personalBestLabel = createStatValue("0");
        statsPanel.add(personalBestLabel, gbc);
        
        // Average Score
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel avgLabel = createStatLabel("Average Score:");
        statsPanel.add(avgLabel, gbc);
        
        gbc.gridx = 1;
        averageScoreLabel = createStatValue("0");
        statsPanel.add(averageScoreLabel, gbc);
        
        // Games Played
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel gamesLabel = createStatLabel("Games Played:");
        statsPanel.add(gamesLabel, gbc);
        
        gbc.gridx = 1;
        gamesPlayedLabel = createStatValue("0");
        statsPanel.add(gamesPlayedLabel, gbc);
        
        // Total Score
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel totalLabel = createStatLabel("Total Score:");
        statsPanel.add(totalLabel, gbc);
        
        gbc.gridx = 1;
        totalScoreLabel = createStatValue("0");
        statsPanel.add(totalScoreLabel, gbc);
        
        // Progress Bars for each game
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        progressPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        progressPanel.setBackground(Color.WHITE);
        progressPanel.setBorder(BorderFactory.createTitledBorder("Game Performance"));
        
        progressPanel.add(createGameProgressBar("Math Game", UpdatedMainGUI.PRIMARY_COLOR, 0));
        progressPanel.add(createGameProgressBar("Memory Game", UpdatedMainGUI.SUCCESS_COLOR, 0));
        progressPanel.add(createGameProgressBar("Logic Game", new Color(155, 89, 182), 0));
        
        statsPanel.add(progressPanel, gbc);
        
        // Achievement Summary
        gbc.gridy = 6;
        JButton achievementsButton = createSmallButton("🎖 View Achievements", UpdatedMainGUI.WARNING_COLOR);
        achievementsButton.addActionListener(e -> showAchievements());
        statsPanel.add(achievementsButton, gbc);
        
        contentPanel.add(statsPanel);
        
        // Right Panel - Scores Table
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel tableTitle = new JLabel("Your High Scores");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        tableTitle.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        
        // Create scores table
        String[] columnNames = {"#", "Game", "Score", "Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };
        
        scoresTable = new JTable(tableModel);
        scoresTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        scoresTable.setRowHeight(35);
        
        // 3. FIX: Table Header text changed to BLACK for visibility
        scoresTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        scoresTable.getTableHeader().setBackground(UpdatedMainGUI.PRIMARY_COLOR);
        scoresTable.getTableHeader().setForeground(Color.BLACK); // Changed from WHITE to BLACK
        scoresTable.setFillsViewportHeight(true);
        scoresTable.setAutoCreateRowSorter(true);
        
        // Custom renderer for highlighting personal bests
        scoresTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                // Ensure text is black for regular cells
                c.setForeground(Color.BLACK);

                // Highlight personal best rows
                if (column == 4 && "🏆 Personal Best".equals(value)) {
                    c.setBackground(new Color(255, 255, 200));
                    c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                } else {
                    c.setBackground(Color.WHITE);
                    c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                }
                
                // Center align rank column
                if (column == 0) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                
                return c;
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(scoresTable);
        tablePanel.add(tableScroll, BorderLayout.CENTER);
        
        contentPanel.add(tablePanel);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        updateScores();
    }
    
    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(UpdatedMainGUI.TEXT_COLOR);
        return label;
    }
    
    private JLabel createStatValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        return label;
    }
    
    private JPanel createGameProgressBar(String gameName, Color color, int percentage) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel(gameName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(color);
        
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(percentage);
        progressBar.setString(percentage + "%");
        progressBar.setStringPainted(true);
        progressBar.setForeground(color);
        progressBar.setBackground(color.brighter().brighter());
        progressBar.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 10));
        
        panel.add(nameLabel, BorderLayout.WEST);
        panel.add(progressBar, BorderLayout.CENTER);
        
        return panel;
    }
    
    // 4. FIX: Helper method created buttons with White text. Changed to BLACK.
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.BLACK); // Changed from WHITE to BLACK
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
    
    // 5. FIX: Helper method created small buttons with White text. Changed to BLACK.
    private JButton createSmallButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK); // Changed from WHITE to BLACK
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
    
    private void updateScores() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private Object[][] scoresData;
            private int personalBest;
            private double averageScore;
            private int gamesPlayed;
            private int totalScore;
            
            @Override
            protected Void doInBackground() throws Exception {
                Player player = mainGUI.getCurrentPlayer();
                if (player == null) return null;
                
                // Get game history
                GameHistoryManager historyManager = mainGUI.getGameManager().getHistoryManager();
                String gameType = (String) gameTypeCombo.getSelectedItem();
                String filterType = gameType.equals("All Games") ? null : 
                                   gameType.replace(" Game", "").toLowerCase();
                
                List<GameRecord> history;
                if (filterType != null) {
                    history = historyManager.getGameTypeHistory(player.getUserName(), filterType);
                } else {
                    history = historyManager.getPlayerHistory(player.getUserName());
                }
                
                // Prepare scores data
                scoresData = new Object[history.size()][5];
                gamesPlayed = history.size();
                totalScore = 0;
                personalBest = 0;
                
                // Sort by score descending
                history.sort((a, b) -> b.getScore() - a.getScore());
                
                for (int i = 0; i < history.size(); i++) {
                    GameRecord record = history.get(i);
                    scoresData[i][0] = i + 1;
                    scoresData[i][1] = record.getGameType();
                    scoresData[i][2] = record.getScore();
                    scoresData[i][3] = new java.text.SimpleDateFormat("yyyy-MM-dd")
                        .format(new java.util.Date(record.getTimestamp()));
                    scoresData[i][4] = record.isNewHighScore() ? "🏆 Personal Best" : "";
                    
                    totalScore += record.getScore();
                    if (record.getScore() > personalBest) {
                        personalBest = record.getScore();
                    }
                }
                
                averageScore = gamesPlayed > 0 ? (double) totalScore / gamesPlayed : 0;
                
                return null;
            }
            
            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    
                    if (scoresData != null) {
                        for (Object[] row : scoresData) {
                            tableModel.addRow(row);
                        }
                    }
                    
                    // Update statistics
                    personalBestLabel.setText(String.valueOf(personalBest));
                    averageScoreLabel.setText(String.format("%.1f", averageScore));
                    gamesPlayedLabel.setText(String.valueOf(gamesPlayed));
                    totalScoreLabel.setText(String.valueOf(totalScore));
                    
                    // Update progress bars
                    updateProgressBars();
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(HighScoresPanel.this,
                        "Error loading scores: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    private void updateProgressBars() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) return;
        
        // Get max possible scores (estimate)
        int maxMathScore = 500;
        int maxMemoryScore = 400;
        int maxLogicScore = 600;
        
        // Calculate percentages
        int mathPercent = (player.getMathHighScore() * 100) / maxMathScore;
        int memoryPercent = (player.getMemoryHighScore() * 100) / maxMemoryScore;
        int logicPercent = (player.getLogicGameHighScore() * 100) / maxLogicScore;
        
        // Update progress bars in the stats panel
        if (progressPanel == null) {
            return;
        }

        progressPanel.removeAll();
        progressPanel.add(createGameProgressBar("Math Game", UpdatedMainGUI.PRIMARY_COLOR, mathPercent));
        progressPanel.add(createGameProgressBar("Memory Game", UpdatedMainGUI.SUCCESS_COLOR, memoryPercent));
        progressPanel.add(createGameProgressBar("Logic Game", new Color(155, 89, 182), logicPercent));

        progressPanel.revalidate();
        progressPanel.repaint();
    }
    
    private void showComparison() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) {
            JOptionPane.showMessageDialog(this,
                "No player logged in!",
                "Comparison Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get leaderboard for comparison
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                GameHistoryManager historyManager = mainGUI.getGameManager().getHistoryManager();
                StringBuilder comparison = new StringBuilder();
                
                comparison.append("📊 Performance Comparison\n");
                comparison.append("=========================\n\n");
                
                String[] gameTypes = {"math", "memory", "logic"};
                String[] gameNames = {"Math Game", "Memory Game", "Logic Game"};
                
                for (int i = 0; i < gameTypes.length; i++) {
                    java.util.List<LeaderboardEntry> leaderboard = 
                        historyManager.getLeaderboard(gameTypes[i], 10);
                    
                    comparison.append(gameNames[i]).append(":\n");
                    
                    if (leaderboard.isEmpty()) {
                        comparison.append("  No scores yet\n");
                    } else {
                        // Find player's position
                        int playerRank = -1;
                        int playerScore = player.getHighScore(gameTypes[i]);
                        
                        for (int j = 0; j < leaderboard.size(); j++) {
                            LeaderboardEntry entry = leaderboard.get(j);
                            if (entry.getPlayerName().equals(player.getUserName())) {
                                playerRank = j + 1;
                                break;
                            }
                        }
                        
                        if (playerRank != -1) {
                            comparison.append(String.format("  Rank: #%d/%d\n", playerRank, leaderboard.size()));
                            comparison.append(String.format("  Score: %d\n", playerScore));
                            
                            // Compare with top score
                            int topScore = leaderboard.get(0).getScore();
                            if (topScore > 0) {
                                int percentage = (playerScore * 100) / topScore;
                                comparison.append(String.format("  vs Top Score: %d%%\n", percentage));
                            }
                        } else {
                            comparison.append("  Not ranked yet\n");
                        }
                    }
                    comparison.append("\n");
                }
                
                return comparison.toString();
            }
            
            @Override
            protected void done() {
                try {
                    String comparison = get();
                    JTextArea textArea = new JTextArea(comparison, 20, 40);
                    textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    textArea.setEditable(false);
                    
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    
                    JOptionPane.showMessageDialog(HighScoresPanel.this,
                        scrollPane,
                        "Performance Comparison",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(HighScoresPanel.this,
                        "Error generating comparison: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    private void showAchievements() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) {
            JOptionPane.showMessageDialog(this,
                "No player logged in!",
                "Achievements Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        List<String> achievements = player.getUnlockedAchievements();
        if (achievements.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No achievements unlocked yet!\n" +
                "Play games to earn achievements.",
                "Achievements",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder achievementsText = new StringBuilder();
        achievementsText.append("<html><h2>🎖 Your Achievements</h2>");
        achievementsText.append("<p>Total: ").append(achievements.size()).append(" unlocked</p>");
        achievementsText.append("<ul>");
        
        for (String achievement : achievements) {
            achievementsText.append("<li>✓ ").append(achievement).append("</li>");
        }
        
        achievementsText.append("</ul>");
        achievementsText.append("<p>Completion: ").append((int)player.getCompletionPercentage())
                         .append("%</p></html>");
        
        JOptionPane.showMessageDialog(this,
            achievementsText.toString(),
            "Achievements",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void refresh() {
        updateScores();
    }
}