import javax.swing.*;
import java.awt.*;

/**
 * Game selection panel with game descriptions and high scores
 */
public class GameSelectionPanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private JButton backButton;
    private JPanel gamesPanel;
    
    public GameSelectionPanel(UpdatedMainGUI mainGUI) {
        this.mainGUI = mainGUI;
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("Select a Game", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        
        backButton = createStyledButton("← Back to Menu", UpdatedMainGUI.SECONDARY_COLOR);
        backButton.addActionListener(e -> mainGUI.showMainMenuPanel());
        titlePanel.add(backButton, BorderLayout.WEST);
        
        add(titlePanel, BorderLayout.NORTH);
        
        // Games Panel
        gamesPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        gamesPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // Create game cards
        createGameCard(" Math Challenge", "Math Game", 
            "Test your mental math skills with quick arithmetic problems. " +
            "Solve equations as fast as you can to earn maximum points!",
            "Features:\n• Addition, subtraction, multiplication\n• 10 questions per game\n• Time bonuses available\n• Score based on speed and accuracy",
            new Color(41, 128, 185));
        
        createGameCard(" Memory Master", "Memory Game",
            "Challenge your memory with matching pairs. " +
            "Find all matching cards in the shortest time with fewest attempts!",
            "Features:\n• 4x4 grid (8 pairs)\n• Visual memory training\n• Efficiency bonus system\n• Progressive difficulty",
            new Color(146, 204, 113));
        
        createGameCard("🧩 Logic Puzzles", "Logic Game",
            "Solve challenging riddles and logic problems. " +
            "Use hints wisely and think critically to solve puzzles!",
            "Features:\n• Various puzzle types\n• Hint system (-10 points)\n• Puzzle skip option\n• High score tracking",
            new Color(155, 89, 182));
        
        add(gamesPanel, BorderLayout.CENTER);
    }
    
    private void createGameCard(String title, String gameType, String description, String features, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.pink);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 23),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(color);
        card.add(titleLabel, BorderLayout.NORTH);
        
        // Description
        JTextArea descArea = new JTextArea(description);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descArea.setForeground(UpdatedMainGUI.TEXT_COLOR);
        descArea.setBackground(Color.PINK);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        descScroll.setPreferredSize(new Dimension(250, 80));
        card.add(descScroll, BorderLayout.CENTER);
        
        // Features
        JTextArea featuresArea = new JTextArea(features);
        featuresArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        featuresArea.setForeground(Color.DARK_GRAY);
        featuresArea.setBackground(new Color(245, 245, 245));
        featuresArea.setLineWrap(true);
        featuresArea.setWrapStyleWord(true);
        featuresArea.setEditable(false);
        featuresArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane featuresScroll = new JScrollPane(featuresArea);
        featuresScroll.setBorder(BorderFactory.createTitledBorder("Features"));
        featuresScroll.setPreferredSize(new Dimension(250, 100));
        
        // High Score Panel
        JPanel scorePanel = new JPanel(new BorderLayout());
        scorePanel.setBackground(Color.pink);
        
        JLabel scoreLabel = new JLabel("Your High Score: Loading...");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        scoreLabel.setForeground(color);
        scorePanel.add(scoreLabel, BorderLayout.CENTER);
        
        JButton playButton = createStyledButton("Play " + gameType, color);
        playButton.addActionListener(e -> startGame(gameType, scoreLabel));
        scorePanel.add(playButton, BorderLayout.SOUTH);
        
        // Store references for refresh
        scorePanel.putClientProperty("gameType", gameType);
        scorePanel.putClientProperty("scoreLabel", scoreLabel);
        
        // Bottom panel with features and score
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.add(featuresScroll, BorderLayout.CENTER);
        bottomPanel.add(scorePanel, BorderLayout.SOUTH);
        
        card.add(bottomPanel, BorderLayout.SOUTH);
        
        gamesPanel.add(card);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.PINK);
        button.setFocusPainted(false);
        button.setContentAreaFilled(true); 
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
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
    
    private void startGame(String gameType, JLabel scoreLabel) {
        // Update score label before starting
        updateHighScore(gameType, scoreLabel);
        
        switch (gameType) {
            case "Math Game":
                mainGUI.showMathGame();
                break;
            case "Memory Game":
                mainGUI.showMemoryGame();
                break;
            case "Logic Game":
                mainGUI.showLogicGame();
                break;
        }
    }
    
    private void updateHighScore(String gameType, JLabel scoreLabel) {
        Player player = mainGUI.getCurrentPlayer();
        if (player != null) {
            int highScore = player.getHighScore(gameType.toLowerCase().replace(" ", ""));
            scoreLabel.setText("Your High Score: " + highScore);
        }
    }
    
    public void refresh() {
        // Update all high scores
        for (Component comp : gamesPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel card = (JPanel) comp;
                Component bottom = ((BorderLayout) card.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
                if (bottom instanceof JPanel) {
                    JPanel bottomPanel = (JPanel) bottom;
                    Component scorePanel = ((BorderLayout) bottomPanel.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
                    if (scorePanel instanceof JPanel) {
                        JPanel sp = (JPanel) scorePanel;
                        String gameType = (String) sp.getClientProperty("gameType");
                        JLabel scoreLabel = (JLabel) sp.getClientProperty("scoreLabel");
                        if (gameType != null && scoreLabel != null) {
                            updateHighScore(gameType, scoreLabel);
                        }
                    }
                }
            }
        }
    }
}