import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainMenuPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JLabel welcomeLabel;
    private JLabel statsLabel;
    
    public MainMenuPanel(UpdatedMainGUI mainGUI) {
        this.mainGUI = mainGUI;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        welcomeLabel = new JLabel("", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statsLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        
        headerPanel.add(welcomeLabel, BorderLayout.NORTH);
        headerPanel.add(statsLabel, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.SOUTH);
        
        // Main Menu Panel
        JPanel menuPanel = new JPanel(new GridLayout(3, 3, 20, 20));
        menuPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // Create menu buttons
        String[] menuItems = {
            "Start Game", " Player Profile", " High Scores",
            " Game History", " Leaderboards", " Save Data",
            " Switch Player", " Help", " Exit"
        };
        
        // Alternate orange (accent) and green (success) for visual pop
        Color[] buttonColors = new Color[menuItems.length];
        for (int i = 0; i < menuItems.length; i++) {
            if (i == 0) {
                // Start should stand out as orange
                buttonColors[i] = UpdatedMainGUI.ACCENT_COLOR;
            } else if (i == menuItems.length - 1) {
                // Exit should be danger (red)
                buttonColors[i] = UpdatedMainGUI.DANGER_COLOR;
            } else {
                buttonColors[i] = (i % 2 == 0) ? UpdatedMainGUI.ACCENT_COLOR : UpdatedMainGUI.SUCCESS_COLOR;
            }
        }
        
        for (int i = 0; i < menuItems.length; i++) {
            JButton button = createMenuButton(menuItems[i], buttonColors[i]);
            final int index = i;
            button.addActionListener((ActionEvent e) -> handleMenuSelection(index));
            menuPanel.add(button);
        }
        
        add(menuPanel, BorderLayout.CENTER);
        
        // Footer Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        JLabel sessionLabel = new JLabel("Session Games: 0 | Total Score: 0");
        sessionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sessionLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        footerPanel.add(sessionLabel);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JButton createMenuButton(String text, Color color) {
    JButton button = new JButton("<html><center>" + text.replace(" ", "<br>") + "</center></html>") {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            if (getModel().isPressed()) {
                fill = color.darker();
            } else if (getModel().isRollover()) {
                fill = color.brighter();
            } else {
                fill = color;
            }

            // Draw rounded background
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            g2.dispose();

            // Let the button draw its text and focus border (but not background)
            super.paintComponent(g);
        }
    };

    // Draw background ourselves so disable default background painting
    button.setContentAreaFilled(false);
    button.setOpaque(false);
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
    button.setForeground(Color.black);
    button.setFont(new Font("Segoe UI", Font.BOLD, 26));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    Dimension size = new Dimension(180, 120);
    button.setPreferredSize(size);
    button.setMinimumSize(size);
    button.setMaximumSize(size);

    return button;
}

    
    private void handleMenuSelection(int index) {
        switch (index) {
            case 0: // Start Game
                mainGUI.showGameSelectionPanel();
                break;
            case 1: // Player Profile
                mainGUI.showPlayerProfilePanel();
                break;
            case 2: // High Scores
                mainGUI.showHighScoresPanel();
                break;
            case 3: // Game History
                mainGUI.showGameHistoryPanel();
                break;
            case 4: // Leaderboards
                mainGUI.showLeaderboardPanel();
                break;
            case 5: // Save Data
                mainGUI.showSaveDataPanel();
                break;
            case 6: // Switch Player
                int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Switch to different player?\nCurrent progress will be saved.",
                    "Switch Player",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );
                if (choice == JOptionPane.YES_OPTION) {
                    mainGUI.showLoginPanel();
                }
                break;
            case 7: // Help
                showHelpDialog();
                break;
            case 8: // Exit
                mainGUI.confirmExit();
                break;
        }
    }
    
    private void showHelpDialog() {
        String helpText = """
            <html>
            <h2>SynABrain - Help & Instructions</h2>
            <p><b>Available Games:</b></p>
            <ul>
                <li><b>Math Game:</b> Solve arithmetic equations quickly</li>
                <li><b>Memory Game:</b> Find matching pairs of cards</li>
                <li><b>Logic Game:</b> Solve challenging puzzles</li>
            </ul>
            <p><b>Player Progression:</b></p>
            <ul>
                <li>Earn XP to level up</li>
                <li>Collect coins for achievements</li>
                <li>Unlock achievements for special bonuses</li>
            </ul>
            <p><b>Data Management:</b></p>
            <ul>
                <li>Auto-save is enabled by default</li>
                <li>Manual save available in Save Data menu</li>
                <li>View detailed game history and statistics</li>
            </ul>
            <p><b>Tips:</b></p>
            <ul>
                <li>Complete games quickly for time bonuses</li>
                <li>Maintain streaks for bonus rewards</li>
                <li>Check leaderboards to compete with others</li>
            </ul>
            </html>
            """;
        
        JOptionPane.showMessageDialog(
            this,
            helpText,
            "Help & Instructions",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    public void refresh() {
        Player player = mainGUI.getCurrentPlayer();
        GameManager manager = mainGUI.getGameManager();
        
        if (player != null) {
            welcomeLabel.setText("Welcome, " + player.getUserName() + "!");
            statsLabel.setText(String.format(
                "Level: %d | Coins: %d | XP: %d/%d | Total High Score: %d",
                player.getLevel(),
                player.getCoins(),
                player.getXp(),
                player.getLevel() * 100,
                player.getTotalHighScore()
            ));
        } else {
            welcomeLabel.setText("No Player Logged In");
            statsLabel.setText("Please login or create a player");
        }
        
        // Update session stats in footer
        JPanel footer = (JPanel) getComponent(2);
        JLabel sessionLabel = (JLabel) ((JPanel) footer.getComponent(0)).getComponent(0);
        sessionLabel.setText(String.format(
            "Session Games: %d | Total Score: %d",
            manager.getGameCount(),
            manager.getTotalSessionScore()
        ));
    }
}