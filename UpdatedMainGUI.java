import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

/**
 * Updated MainGUI with GameTheme integration
 */
public class UpdatedMainGUI extends JFrame {
    private static UpdatedMainGUI instance;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GameManager gameManager;

    // Simple aliases so panels can keep using the old names
    public static final Color BACKGROUND_COLOR = GameTheme.BACKGROUND_COLOR;
    public static final Color PRIMARY_COLOR = GameTheme.PRIMARY_COLOR;
    public static final Color SECONDARY_COLOR = GameTheme.SECONDARY_COLOR;
    public static final Color ACCENT_COLOR = GameTheme.ACCENT_COLOR; // orange accent alias
    public static final Color WARNING_COLOR = GameTheme.WARNING_COLOR;
    public static final Color SUCCESS_COLOR = GameTheme.SUCCESS_COLOR;
    public static final Color DANGER_COLOR = GameTheme.DANGER_COLOR;
    public static final Color TEXT_COLOR = GameTheme.TEXT_PRIMARY;
    
    // Panel references
    private LoginPanel loginPanel;
    private MainMenuPanel mainMenuPanel;
    private GameSelectionPanel gameSelectionPanel;
    private PlayerProfilePanel playerProfilePanel;
    private GameHistoryPanel gameHistoryPanel;
    private LeaderboardPanel leaderboardPanel;
    private HighScoresPanel highScoresPanel;
    private SaveDataPanel saveDataPanel;
    private MathGamePanel mathGamePanel;
    private MemoryGamePanel memoryGamePanel;
    private LogicGamePanel logicGamePanel;
    
    private UpdatedMainGUI() {
        GameTheme.applyTheme();
        setupGameManager();
        initComponents();
        showLoginPanel();
    }
    
    public static UpdatedMainGUI getInstance() {
        if (instance == null) {
            instance = new UpdatedMainGUI();
        }
        return instance;
    }
    
    private void initComponents() {
        setTitle("SynABrain - Brain Training Games");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        GameTheme.centerOnScreen(this);
        
        // Setup CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(GameTheme.BACKGROUND_COLOR);
        
        // Initialize panels
        loginPanel = new LoginPanel(this);
        mainMenuPanel = new MainMenuPanel(this);
        gameSelectionPanel = new GameSelectionPanel(this);
        playerProfilePanel = new PlayerProfilePanel(this);
        gameHistoryPanel = new GameHistoryPanel(this);
        leaderboardPanel = new LeaderboardPanel(this);
        highScoresPanel = new HighScoresPanel(this);
        saveDataPanel = new SaveDataPanel(this);
        
        // Add panels to card layout
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(mainMenuPanel, "MAIN_MENU");
        mainPanel.add(gameSelectionPanel, "GAME_SELECTION");
        mainPanel.add(playerProfilePanel, "PLAYER_PROFILE");
        mainPanel.add(gameHistoryPanel, "GAME_HISTORY");
        mainPanel.add(leaderboardPanel, "LEADERBOARD");
        mainPanel.add(highScoresPanel, "HIGH_SCORES");
        mainPanel.add(saveDataPanel, "SAVE_DATA");
        
        setContentPane(mainPanel);
        
        // Handle window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
        
        // Set application icon
        try {
            ImageIcon icon = createAppIcon();
            if (icon != null) {
                setIconImage(icon.getImage());
            }
        } catch (Exception e) {
            System.err.println("Error setting icon: " + e.getMessage());
        }
    }
    
    private ImageIcon createAppIcon() {
        try {
            // Create a simple brain icon using graphics
            BufferedImage icon = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = icon.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw brain icon
            g2d.setColor(GameTheme.PRIMARY_COLOR);
            g2d.fillOval(10, 10, 44, 44);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            g2d.drawString("BRAIN", 18, 42);
            
            g2d.dispose();
            return new ImageIcon(icon);
        } catch (Exception e) {
            return null;
        }
    }
    
    private void setupGameManager() {
        gameManager = GameManager.getInstance();
        gameManager.setGUIMode(true);
    }
    
    // All panel navigation methods remain the same as original MainGUI
    public void showLoginPanel() {
        cardLayout.show(mainPanel, "LOGIN");
        loginPanel.refresh();
    }
    
    public void showMainMenuPanel() {
        cardLayout.show(mainPanel, "MAIN_MENU");
        mainMenuPanel.refresh();
    }
    
    public void showGameSelectionPanel() {
        cardLayout.show(mainPanel, "GAME_SELECTION");
        gameSelectionPanel.refresh();
    }
    
    public void showPlayerProfilePanel() {
        cardLayout.show(mainPanel, "PLAYER_PROFILE");
        playerProfilePanel.refresh();
    }
    
    public void showGameHistoryPanel() {
        cardLayout.show(mainPanel, "GAME_HISTORY");
        gameHistoryPanel.refresh();
    }
    
    public void showLeaderboardPanel() {
        cardLayout.show(mainPanel, "LEADERBOARD");
        leaderboardPanel.refresh();
    }
    
    public void showHighScoresPanel() {
        cardLayout.show(mainPanel, "HIGH_SCORES");
        highScoresPanel.refresh();
    }
    
    public void showSaveDataPanel() {
        cardLayout.show(mainPanel, "SAVE_DATA");
        saveDataPanel.refresh();
    }
    
    public void showMathGame() {
        if (mathGamePanel == null) {
            mathGamePanel = new MathGamePanel(this);
            mainPanel.add(mathGamePanel, "MATH_GAME");
        }
        cardLayout.show(mainPanel, "MATH_GAME");
        mathGamePanel.startNewGame();
    }
    
    public void showMemoryGame() {
        if (memoryGamePanel == null) {
            memoryGamePanel = new MemoryGamePanel(this);
            mainPanel.add(memoryGamePanel, "MEMORY_GAME");
        }
        cardLayout.show(mainPanel, "MEMORY_GAME");
        memoryGamePanel.startNewGame();
    }
    
    public void showLogicGame() {
        if (logicGamePanel == null) {
            logicGamePanel = new LogicGamePanel(this);
            mainPanel.add(logicGamePanel, "LOGIC_GAME");
        }
        cardLayout.show(mainPanel, "LOGIC_GAME");
        logicGamePanel.startNewGame();
    }
    
    public void returnToMainMenu() {
        showMainMenuPanel();
    }
    
    public void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "<html><b>Exit SynABrain?</b><br>Your progress will be saved automatically.</html>",
            "Exit Game",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            // Save current player
            if (gameManager.getCurrentPlayer() != null) {
                gameManager.getCurrentPlayer().forceSave();
            }
            
            // Shutdown game manager
            gameManager.shutdown();
            
            System.exit(0);
        }
    }
    
    // Getters remain the same
    public GameManager getGameManager() {
        return gameManager;
    }
    
    public Player getCurrentPlayer() {
        return gameManager.getCurrentPlayer();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UpdatedMainGUI gui = UpdatedMainGUI.getInstance();
            gui.setVisible(true);
        });
    }
}