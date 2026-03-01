import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Player profile and statistics panel
 * FIXED: Visibility issues for buttons and table text
 */
public class PlayerProfilePanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JLabel playerNameLabel;
    private JLabel levelLabel;
    private JLabel xpLabel;
    private JLabel coinsLabel;
    private JProgressBar xpProgressBar;
    private JLabel totalHighScoreLabel;
    private JLabel gamesPlayedLabel;
    private JLabel achievementsCountLabel;
    private JTextArea achievementsArea;
    private JTable highScoresTable;
    private JButton backButton;
    private JButton refreshButton;
    private JButton editProfileButton;
    
    public PlayerProfilePanel(UpdatedMainGUI mainGUI) {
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
        
        JLabel titleLabel = new JLabel("📊 Player Profile", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        backButton = createStyledButton("← Back to Menu", UpdatedMainGUI.SECONDARY_COLOR);
        backButton.addActionListener(e -> mainGUI.showMainMenuPanel());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Left Panel - Basic Info
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints leftGbc = new GridBagConstraints();
        leftGbc.insets = new Insets(5, 5, 5, 5);
        leftGbc.anchor = GridBagConstraints.WEST;
        
        // Player Name
        leftGbc.gridx = 0;
        leftGbc.gridy = 0;
        leftGbc.gridwidth = 2;
        playerNameLabel = new JLabel("Player: Loading...");
        playerNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        playerNameLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        leftPanel.add(playerNameLabel, leftGbc);
        
        // Level
        leftGbc.gridy = 1;
        leftGbc.gridwidth = 1;
        levelLabel = createInfoRow("Level:", "1", leftPanel, leftGbc);
        
        // XP
        leftGbc.gridy = 2;
        xpLabel = createInfoRow("XP:", "0/100", leftPanel, leftGbc);
        
        // XP Progress Bar
        leftGbc.gridx = 1;
        leftGbc.gridy = 3;
        leftGbc.fill = GridBagConstraints.HORIZONTAL;
        xpProgressBar = new JProgressBar(0, 100);
        xpProgressBar.setValue(0);
        xpProgressBar.setStringPainted(true);
        xpProgressBar.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        xpProgressBar.setForeground(UpdatedMainGUI.SUCCESS_COLOR);
        xpProgressBar.setBackground(new Color(230, 230, 230));
        leftPanel.add(xpProgressBar, leftGbc);
        
        // Coins
        leftGbc.gridx = 0;
        leftGbc.gridy = 4;
        leftGbc.fill = GridBagConstraints.NONE;
        coinsLabel = createInfoRow("Coins:", "100", leftPanel, leftGbc);
        
        // Total High Score
        leftGbc.gridy = 5;
        totalHighScoreLabel = createInfoRow("Total High Score:", "0", leftPanel, leftGbc);
        
        // Games Played
        leftGbc.gridy = 6;
        gamesPlayedLabel = createInfoRow("Games Played:", "0", leftPanel, leftGbc);
        
        // Achievements Count
        leftGbc.gridy = 7;
        achievementsCountLabel = createInfoRow("Achievements:", "0", leftPanel, leftGbc);
        
        // Control Buttons
        leftGbc.gridx = 0;
        leftGbc.gridy = 8;
        leftGbc.gridwidth = 2;
        leftGbc.fill = GridBagConstraints.HORIZONTAL;
        
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        refreshButton = createSmallButton("🔄 Refresh", UpdatedMainGUI.SECONDARY_COLOR);
        refreshButton.addActionListener(e -> refresh());
        
        editProfileButton = createSmallButton("✏ Edit Profile", UpdatedMainGUI.WARNING_COLOR);
        editProfileButton.addActionListener(e -> editProfile());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(editProfileButton);
        leftPanel.add(buttonPanel, leftGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        contentPanel.add(leftPanel, gbc);
        
        // Right Panel - High Scores and Achievements
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        rightPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // High Scores Table Panel
        JPanel scoresPanel = new JPanel(new BorderLayout(10, 10));
        scoresPanel.setBackground(Color.WHITE);
        scoresPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SUCCESS_COLOR, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel scoresTitle = new JLabel("🏆 High Scores");
        scoresTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        scoresTitle.setForeground(UpdatedMainGUI.SUCCESS_COLOR);
        scoresPanel.add(scoresTitle, BorderLayout.NORTH);
        
        // High Scores Table
        String[] columnNames = {"Game", "High Score", "Last Played"};
        Object[][] data = {
            {"Math Game", "0", "Never"},
            {"Memory Game", "0", "Never"},
            {"Logic Game", "0", "Never"}
        };
        
        DefaultTableModel tableModel = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        highScoresTable = new JTable(tableModel);
        highScoresTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        highScoresTable.setRowHeight(30);
        
        // --- FIXED: Darker text for Table Body ---
        highScoresTable.setForeground(Color.BLACK); 
        highScoresTable.setSelectionForeground(Color.WHITE);
        highScoresTable.setSelectionBackground(UpdatedMainGUI.PRIMARY_COLOR);
        
        // --- FIXED: Darker text for Table Header ---
        JTableHeader header = highScoresTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(UpdatedMainGUI.SUCCESS_COLOR);
        header.setForeground(Color.BLACK); // Changed to BLACK for visibility
        
        highScoresTable.setFillsViewportHeight(true);
        highScoresTable.setShowGrid(true);
        highScoresTable.setGridColor(new Color(200, 200, 200));
        
        JScrollPane tableScroll = new JScrollPane(highScoresTable);
        scoresPanel.add(tableScroll, BorderLayout.CENTER);
        
        // Achievements Panel
        JPanel achievementsPanel = new JPanel(new BorderLayout(10, 10));
        achievementsPanel.setBackground(Color.WHITE);
        achievementsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.WARNING_COLOR, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel achievementsTitle = new JLabel("🎖 Achievements");
        achievementsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        achievementsTitle.setForeground(UpdatedMainGUI.WARNING_COLOR);
        achievementsPanel.add(achievementsTitle, BorderLayout.NORTH);
        
        achievementsArea = new JTextArea();
        achievementsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        achievementsArea.setBackground(Color.WHITE);
        achievementsArea.setForeground(Color.BLACK); // Ensure text is black
        achievementsArea.setEditable(false);
        achievementsArea.setLineWrap(true);
        achievementsArea.setWrapStyleWord(true);
        
        JScrollPane achievementsScroll = new JScrollPane(achievementsArea);
        achievementsScroll.setBorder(null);
        achievementsPanel.add(achievementsScroll, BorderLayout.CENTER);
        
        rightPanel.add(scoresPanel);
        rightPanel.add(achievementsPanel);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        contentPanel.add(rightPanel, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        refresh();
    }
    
    private JLabel createInfoRow(String label, String value, JPanel panel, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelComp.setForeground(UpdatedMainGUI.TEXT_COLOR);
        panel.add(labelComp, gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        valueComp.setForeground(UpdatedMainGUI.TEXT_COLOR);
        panel.add(valueComp, gbc);
        
        return valueComp;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        // --- FIXED: Changed from Color.PINK to Color.BLACK for visibility ---
        button.setForeground(Color.BLACK); 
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
    
    private JButton createSmallButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setBackground(color);
        // --- FIXED: Changed from Color.WHITE to Color.BLACK for visibility ---
        button.setForeground(Color.BLACK);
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
    
    public void refresh() {
        Player player = mainGUI.getCurrentPlayer();
        
        if (player != null) {
            // Basic Info
            playerNameLabel.setText("Player: " + player.getUserName());
            levelLabel.setText(String.valueOf(player.getLevel()));
            
            int xpNeeded = player.getLevel() * 100;
            xpLabel.setText(player.getXp() + "/" + xpNeeded);
            
            int xpPercentage = (xpNeeded > 0) ? (player.getXp() * 100) / xpNeeded : 0;
            xpProgressBar.setValue(xpPercentage);
            xpProgressBar.setString(xpPercentage + "%");
            
            coinsLabel.setText(String.valueOf(player.getCoins()));
            totalHighScoreLabel.setText(String.valueOf(player.getTotalHighScore()));
            
            // Get games played from data manager
            PlayerDataManager manager = new PlayerDataManager();
            int gamesPlayed = manager.getAllPlayerNames().size(); // Simplified
            gamesPlayedLabel.setText(String.valueOf(gamesPlayed));
            
            // Achievements
            java.util.List<String> achievements = player.getUnlockedAchievements();
            achievementsCountLabel.setText(achievements.size() + " unlocked");
            
            // Update achievements text
            StringBuilder achievementsText = new StringBuilder();
            if (achievements.isEmpty()) {
                achievementsText.append("No achievements unlocked yet.\n");
                achievementsText.append("Play games to earn achievements!");
            } else {
                for (String achievement : achievements) {
                    achievementsText.append("✓ ").append(achievement).append("\n");
                }
            }
            achievementsArea.setText(achievementsText.toString());
            
            // Update high scores table
            DefaultTableModel model = (DefaultTableModel) highScoresTable.getModel();
            model.setValueAt(player.getMathHighScore(), 0, 1);
            model.setValueAt(player.getMemoryHighScore(), 1, 1);
            model.setValueAt(player.getLogicGameHighScore(), 2, 1);
            
            // Update last played dates
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String today = sdf.format(new Date());
            model.setValueAt(today, 0, 2);
            model.setValueAt(today, 1, 2);
            model.setValueAt(today, 2, 2);
            
        } else {
            playerNameLabel.setText("No player logged in");
            levelLabel.setText("-");
            xpLabel.setText("-/-");
            xpProgressBar.setValue(0);
            coinsLabel.setText("-");
            totalHighScoreLabel.setText("-");
            gamesPlayedLabel.setText("-");
            achievementsCountLabel.setText("-");
            achievementsArea.setText("Please login to view achievements.");
            
            DefaultTableModel model = (DefaultTableModel) highScoresTable.getModel();
            for (int i = 0; i < 3; i++) {
                model.setValueAt("-", i, 1);
                model.setValueAt("-", i, 2);
            }
        }
    }
    
    private void editProfile() {
        Player player = mainGUI.getCurrentPlayer();
        if (player == null) {
            JOptionPane.showMessageDialog(this,
                "No player logged in!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create edit dialog
        JPanel editPanel = new JPanel(new GridBagLayout());
        editPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        editPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(player.getUserName(), 20);
        editPanel.add(usernameField, gbc);
        
        // Auto-save toggle
        gbc.gridx = 0;
        gbc.gridy = 1;
        editPanel.add(new JLabel("Auto-save:"), gbc);
        
        gbc.gridx = 1;
        JCheckBox autoSaveCheck = new JCheckBox("Enabled", player.isAutoSaveEnabled());
        editPanel.add(autoSaveCheck, gbc);
        
        int result = JOptionPane.showConfirmDialog(this,
            editPanel,
            "Edit Player Profile",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String newUsername = usernameField.getText().trim();
            if (!newUsername.isEmpty() && !newUsername.equals(player.getUserName())) {
                player.setUserName(newUsername);
                player.forceSave();
            }
            
            player.setAutoSaveEnabled(autoSaveCheck.isSelected());
            
            JOptionPane.showMessageDialog(this,
                "Profile updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            refresh();
        }
    }
}