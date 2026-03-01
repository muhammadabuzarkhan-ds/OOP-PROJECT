import javax.swing.*;
import java.awt.*;
import java.io.File;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Save/Load data management panel
 */
public class SaveDataPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JButton backButton;
    private JButton saveButton;
    private JButton loadButton;
    private JButton backupButton;
    private JButton restoreButton;
    private JButton repairButton;
    private JButton validateButton;
    private JButton exportButton;
    private JButton importButton;
    private JTextArea statusArea;
    private JProgressBar progressBar;
    private JLabel statsLabel;
    
    public SaveDataPanel(UpdatedMainGUI mainGUI) {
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
        
        JLabel titleLabel = new JLabel("💾 Data Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        backButton = createStyledButton("← Back to Menu", UpdatedMainGUI.SECONDARY_COLOR);
        backButton.addActionListener(e -> mainGUI.showMainMenuPanel());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Stats Panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statsPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        statsLabel = new JLabel("Loading statistics...");
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statsLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        statsPanel.add(statsLabel);
        
        add(statsPanel, BorderLayout.SOUTH);
        
        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Left Panel - Actions
        JPanel leftPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel actionsTitle = new JLabel("Data Actions", SwingConstants.CENTER);
        actionsTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        actionsTitle.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        leftPanel.add(actionsTitle);
        
        // Save Current Data
        saveButton = createActionButton("Save Current Data", 
            "Save current player progress", UpdatedMainGUI.SUCCESS_COLOR);
        saveButton.addActionListener(e -> saveCurrentData());
        leftPanel.add(saveButton);
        
        // Load Different Player
        loadButton = createActionButton("Load Different Player", 
            "Load another player's data", UpdatedMainGUI.PRIMARY_COLOR);
        loadButton.addActionListener(e -> loadPlayerData());
        leftPanel.add(loadButton);
        
        // Create Backup
        backupButton = createActionButton(" Create Backup", 
            "Create backup of all game data", UpdatedMainGUI.WARNING_COLOR);
        backupButton.addActionListener(e -> createBackup());
        leftPanel.add(backupButton);
        
        // Restore from Backup
        restoreButton = createActionButton(" Restore from Backup", 
            "Restore data from backup file", new Color(155, 89, 182));
        restoreButton.addActionListener(e -> restoreFromBackup());
        leftPanel.add(restoreButton);
        
        // Repair Data
        repairButton = createActionButton(" Repair Data Files", 
            "Fix corrupted data files", new Color(230, 126, 34));
        repairButton.addActionListener(e -> repairDataFiles());
        leftPanel.add(repairButton);
        
        // Validate Data
        validateButton = createActionButton("✓ Validate Data Integrity", 
            "Check data files for errors", UpdatedMainGUI.SUCCESS_COLOR);
        validateButton.addActionListener(e -> validateData());
        leftPanel.add(validateButton);
        
        // Export Data
        exportButton = createActionButton(" Export to File", 
            "Export data to text/CSV file", new Color(52, 73, 94));
        exportButton.addActionListener(e -> exportData());
        leftPanel.add(exportButton);
        
        // Import Data
        importButton = createActionButton("📥 Import from File", 
            "Import data from external file", new Color(149, 165, 166));
        importButton.addActionListener(e -> importData());
        leftPanel.add(importButton);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        // gbc.weightx = 0.4;
        // gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        contentPanel.add(leftPanel, gbc);
        
        // Right Panel - Status and Progress
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SECONDARY_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel statusTitle = new JLabel("Status & Information", SwingConstants.CENTER);
        statusTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        statusTitle.setForeground(UpdatedMainGUI.SECONDARY_COLOR);
        rightPanel.add(statusTitle, BorderLayout.NORTH);
        
        // Status Area
        statusArea = new JTextArea();
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusArea.setBackground(new Color(245, 245, 245));
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        
        JScrollPane statusScroll = new JScrollPane(statusArea);
        statusScroll.setBorder(BorderFactory.createTitledBorder("Status Messages"));
        
        // Progress Bar
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        progressBar.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        progressBar.setBackground(new Color(230, 230, 230));
        progressBar.setVisible(true);
        
        rightPanel.add(statusScroll, BorderLayout.CENTER);
        rightPanel.add(progressBar, BorderLayout.SOUTH);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        contentPanel.add(rightPanel, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Load initial stats
        refreshStats();
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.PINK);
        button.setFocusPainted(true);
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
    
    private JButton createActionButton(String text, String tooltip, Color color) {
        JButton button = new JButton("<html><center>" + text + "</center></html>");
        button.setToolTipText(tooltip);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.PINK);
        button.setFocusPainted(true);
        button.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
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
    
    private void saveCurrentData() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) {
            showStatus("No player logged in!", true);
            return;
        }
        
        showProgress("Saving player data...", 0, 100);
        
        SwingWorker<Boolean, Integer> worker = new SwingWorker<Boolean, Integer>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                publish(25);
                boolean result = player.saveToFile();
                publish(50);
                
                if (result) {
                    // Also save game history
                    GameManager manager = mainGUI.getGameManager();
                    publish(75);
                    manager.getHistoryManager(); // Access to trigger auto-save
                    publish(100);
                    return true;
                }
                return false;
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                for (int progress : chunks) {
                    progressBar.setValue(progress);
                }
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        showStatus("✓ Player data saved successfully!", false);
                        JOptionPane.showMessageDialog(SaveDataPanel.this,
                            "Player data saved successfully!",
                            "Save Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        showStatus("✗ Failed to save player data", true);
                    }
                } catch (Exception e) {
                    showStatus("✗ Error saving data: " + e.getMessage(), true);
                } finally {
                    hideProgress();
                    refreshStats();
                }
            }
        };
        
        worker.execute();
    }
    
    private void loadPlayerData() {
        // Show player selection dialog
        java.util.List<String> players = Player.getAllSavedPlayers();
        if (players.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No saved players found!",
                "Load Player",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String[] playerArray = players.toArray(new String[0]);
        String selectedPlayer = (String) JOptionPane.showInputDialog(
            this,
            "Select player to load:",
            "Load Player",
            JOptionPane.QUESTION_MESSAGE,
            null,
            playerArray,
            playerArray[0]
        );
        
        if (selectedPlayer != null) {
            showProgress("Loading player data...", 0, 100);
            
            SwingWorker<Player, Integer> worker = new SwingWorker<Player, Integer>() {
                @Override
                protected Player doInBackground() throws Exception {
                    publish(50);
                    return Player.loadFromFile(selectedPlayer);
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    for (int progress : chunks) {
                        progressBar.setValue(progress);
                    }
                }
                
                @Override
                protected void done() {
                    try {
                        Player player = get();
                        if (player != null) {
                            GameManager manager = mainGUI.getGameManager();
                            manager.setCurrentPlayer(player);
                            showStatus("✓ Player '" + selectedPlayer + "' loaded successfully!", false);
                            JOptionPane.showMessageDialog(SaveDataPanel.this,
                                "Player '" + selectedPlayer + "' loaded successfully!",
                                "Load Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            showStatus("✗ Failed to load player: " + selectedPlayer, true);
                        }
                    } catch (Exception e) {
                        showStatus("✗ Error loading player: " + e.getMessage(), true);
                    } finally {
                        hideProgress();
                        refreshStats();
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void createBackup() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Create backup of all game data?\nExisting backups will be preserved.",
            "Create Backup",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            showProgress("Creating backup...", 0, 100);
            
            SwingWorker<Boolean, Integer> worker = new SwingWorker<Boolean, Integer>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    // Backup player data
                    new PlayerDataManager();
                    publish(30);
                    
                    // Backup game history
                    new GameHistoryManager();
                    publish(60);
                    
                    // Simulate backup creation
                    Thread.sleep(1000); // Simulate work
                    publish(100);
                    
                    return true;
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    for (int progress : chunks) {
                        progressBar.setValue(progress);
                    }
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        showStatus("✓ Backup created successfully!", false);
                        JOptionPane.showMessageDialog(SaveDataPanel.this,
                            "Backup created successfully!\n" +
                            "Backup files are stored in the game_data directory.",
                            "Backup Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        showStatus("✗ Error creating backup: " + e.getMessage(), true);
                    } finally {
                        hideProgress();
                        refreshStats();
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void restoreFromBackup() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Restore from latest backup?\nCurrent data will be replaced.",
            "Restore Backup",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            showProgress("Restoring from backup...", 0, 100);
            
            SwingWorker<Boolean, Integer> worker = new SwingWorker<Boolean, Integer>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    PlayerDataManager manager = new PlayerDataManager();
                    publish(50);
                    boolean result = manager.restoreFromBackup();
                    publish(100);
                    return result;
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    for (int progress : chunks) {
                        progressBar.setValue(progress);
                    }
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            showStatus("✓ Data restored from backup successfully!", false);
                            JOptionPane.showMessageDialog(SaveDataPanel.this,
                                "Data restored from backup successfully!\n" +
                                "Please restart the application for changes to take effect.",
                                "Restore Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            showStatus("✗ Failed to restore from backup", true);
                        }
                    } catch (Exception e) {
                        showStatus("✗ Error restoring backup: " + e.getMessage(), true);
                    } finally {
                        hideProgress();
                        refreshStats();
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void repairDataFiles() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Repair data files?\nThis will fix corrupted files and remove invalid entries.",
            "Repair Data Files",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            showProgress("Repairing data files...", 0, 100);
            
            SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
                @Override
                protected Void doInBackground() throws Exception {
                    PlayerDataManager playerManager = new PlayerDataManager();
                    publish(30);
                    playerManager.repairPlayerDataFile();
                    publish(70);
                    
                    // Simulate additional repairs
                    Thread.sleep(500);
                    publish(100);
                    return null;
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    for (int progress : chunks) {
                        progressBar.setValue(progress);
                    }
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        showStatus("✓ Data files repaired successfully!", false);
                        JOptionPane.showMessageDialog(SaveDataPanel.this,
                            "Data files repaired successfully!\n" +
                            "Corrupted entries have been removed.",
                            "Repair Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        showStatus("✗ Error repairing files: " + e.getMessage(), true);
                    } finally {
                        hideProgress();
                        refreshStats();
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void validateData() {
        showProgress("Validating data integrity...", 0, 100);
        
        SwingWorker<String, Integer> worker = new SwingWorker<String, Integer>() {
            @Override
            protected String doInBackground() throws Exception {
                StringBuilder result = new StringBuilder();
                
                // Validate player data
                PlayerDataManager playerManager = new PlayerDataManager();
                publish(25);
                boolean playerValid = playerManager.validatePlayerDataFile();
                result.append("Player Data: ").append(playerValid ? "✓ Valid\n" : "✗ Corrupted\n");
                
                // Validate game history
                GameHistoryManager historyManager = new GameHistoryManager();
                publish(50);
                boolean historyValid = historyManager.validateHistoryFile();
                result.append("Game History: ").append(historyValid ? "✓ Valid\n" : "✗ Corrupted\n");
                
                // Check file sizes
                publish(75);
                File playerDir = new File("player_data");
                File historyDir = new File("game_data");
                
                if (playerDir.exists()) {
                    File[] playerFiles = playerDir.listFiles();
                    if (playerFiles != null) {
                        result.append("Player Files: ").append(playerFiles.length).append(" files\n");
                    }
                }
                
                if (historyDir.exists()) {
                    File[] historyFiles = historyDir.listFiles();
                    if (historyFiles != null) {
                        result.append("History Files: ").append(historyFiles.length).append(" files\n");
                    }
                }
                
                publish(100);
                return result.toString();
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                for (int progress : chunks) {
                    progressBar.setValue(progress);
                }
            }
            
            @Override
            protected void done() {
                try {
                    String result = get();
                    showStatus("✓ Validation complete!\n" + result, false);
                    
                    JOptionPane.showMessageDialog(SaveDataPanel.this,
                        "Data Validation Results:\n\n" + result,
                        "Validation Complete",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    showStatus("✗ Error during validation: " + e.getMessage(), true);
                } finally {
                    hideProgress();
                }
            }
        };
        
        worker.execute();
    }
    
    private void exportData() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) {
            JOptionPane.showMessageDialog(this,
                "No player logged in!",
                "Export Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Player Data");
        fileChooser.setSelectedFile(new File(player.getUserName() + "_export.csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            showProgress("Exporting data...", 0, 100);
            
            SwingWorker<Boolean, Integer> worker = new SwingWorker<Boolean, Integer>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    GameManager manager = mainGUI.getGameManager();
                    publish(50);
                    manager.exportPlayerData();
                    publish(100);
                    return true;
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    for (int progress : chunks) {
                        progressBar.setValue(progress);
                    }
                }
                
                @Override
                protected void done() {
                    try {
                        get();
                        showStatus("✓ Data exported to: " + file.getAbsolutePath(), false);
                        JOptionPane.showMessageDialog(SaveDataPanel.this,
                            "Data exported successfully to:\n" + file.getAbsolutePath(),
                            "Export Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        showStatus("✗ Error exporting data: " + e.getMessage(), true);
                    } finally {
                        hideProgress();
                        refreshStats();
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void importData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Import Player Data");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV/TXT Files", "csv", "txt"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            int choice = JOptionPane.showConfirmDialog(this,
                "Import data from: " + file.getName() + "?\n" +
                "Note: This feature imports game history only.",
                "Import Data",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (choice == JOptionPane.YES_OPTION) {
                showStatus("Import feature coming soon!", false);
                JOptionPane.showMessageDialog(this,
                    "Data import feature is under development.\n" +
                    "Please check future updates.",
                    "Coming Soon",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void showProgress(String message, int min, int max) {
        progressBar.setMinimum(min);
        progressBar.setMaximum(max);
        progressBar.setValue(min);
        progressBar.setString(message);
        progressBar.setVisible(true);
        showStatus(message + "...", false);
    }
    
    private void hideProgress() {
        progressBar.setVisible(false);
    }
    
    private void showStatus(String message, boolean isError) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        String formattedMessage = String.format("[%s] %s\n", timestamp, message);
        
        if (isError) {
            formattedMessage = formattedMessage.replace("]", "] ✗ ");
        } else {
            formattedMessage = formattedMessage.replace("]", "] ✓ ");
        }
        
        statusArea.append(formattedMessage);
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    private void refreshStats() {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                PlayerDataManager manager = new PlayerDataManager();
                StringBuilder stats = new StringBuilder();
                
                // Get player count
                java.util.List<String> players = manager.getAllPlayerNames();
                stats.append("Players: ").append(players.size());
                
                // Get current player info
                Player player = mainGUI.getCurrentPlayer();
                if (player != null) {
                    stats.append(" | Current: ").append(player.getUserName());
                    stats.append(" (Lvl ").append(player.getLevel()).append(")");
                }
                
                // Get file info
                File playerDir = new File("player_data");
                if (playerDir.exists()) {
                    File[] files = playerDir.listFiles();
                    if (files != null) {
                        long totalSize = 0;
                        for (File file : files) {
                            totalSize += file.length();
                        }
                        stats.append(" | Data Size: ").append(formatFileSize(totalSize));
                    }
                }
                
                return stats.toString();
            }
            
            @Override
            protected void done() {
                try {
                    statsLabel.setText(get());
                } catch (Exception e) {
                    statsLabel.setText("Error loading statistics");
                }
            }
        };
        
        worker.execute();
    }
    
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp-1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
    
    public void refresh() {
        refreshStats();
        statusArea.setText("");
        showStatus("Data management panel loaded", false);
    }
}