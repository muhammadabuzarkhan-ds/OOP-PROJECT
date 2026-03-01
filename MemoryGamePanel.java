import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Memory Game GUI Panel - Fixed Text Visibility
 */
public class MemoryGamePanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private MemoryGame memoryGame;
    private Timer flipBackTimer;
    private Timer gameTimer;
    
    // UI Components
    private JButton[][] cardButtons;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JLabel pairsLabel;
    private JLabel attemptsLabel;
    private JButton startButton;
    private JButton quitButton;
    private JButton pauseButton;
    
    // Game state
    private boolean isGameRunning = false;
    private int timeRemaining;
    private int gridSize = 4;
    
    // Card colors
    private final Color HIDDEN_COLOR = new Color(52, 152, 219);
    private final Color REVEALED_COLOR = Color.WHITE;
    private final Color MATCHED_COLOR = new Color(46, 204, 113);
    
    public MemoryGamePanel(UpdatedMainGUI mainGUI) {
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
        
        JLabel titleLabel = new JLabel("🧠 Memory Master", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        quitButton = createStyledButton("← Quit to Menu", UpdatedMainGUI.DANGER_COLOR);
        quitButton.addActionListener(e -> confirmQuit());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(quitButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Game Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        infoPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        timerLabel = createInfoLabel("Time: 180s", UpdatedMainGUI.WARNING_COLOR);
        scoreLabel = createInfoLabel("Score: 0", UpdatedMainGUI.SUCCESS_COLOR);
        pairsLabel = createInfoLabel("Pairs: 0/8", UpdatedMainGUI.SECONDARY_COLOR);
        attemptsLabel = createInfoLabel("Attempts: 0", UpdatedMainGUI.PRIMARY_COLOR);
        
        infoPanel.add(timerLabel);
        infoPanel.add(scoreLabel);
        infoPanel.add(pairsLabel);
        infoPanel.add(attemptsLabel);
        
        headerPanel.add(infoPanel, BorderLayout.EAST);
        
        // Game Board Panel
        JPanel boardPanel = new JPanel(new GridBagLayout());
        boardPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Initialize card buttons
        cardButtons = new JButton[gridSize][gridSize];
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                cardButtons[row][col] = createCardButton(row, col);
                gbc.gridx = col;
                gbc.gridy = row;
                boardPanel.add(cardButtons[row][col], gbc);
            }
        }
        
        // Center the board
        JPanel centeredPanel = new JPanel(new GridBagLayout());
        centeredPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        centeredPanel.add(boardPanel);
        
        add(centeredPanel, BorderLayout.CENTER);
        
        // Control Panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        startButton = createStyledButton("▶ Start New Game", UpdatedMainGUI.PRIMARY_COLOR);
        startButton.addActionListener(e -> startNewGame());
        
        pauseButton = createStyledButton("⏸ Pause", UpdatedMainGUI.WARNING_COLOR);
        pauseButton.addActionListener(e -> togglePause());
        pauseButton.setEnabled(false);
        
        JButton resetButton = createStyledButton("🔄 Reset Board", new Color(149, 165, 166));
        resetButton.addActionListener(e -> {
            // Ensure game logic is reset first, then refresh the UI
            if (memoryGame == null) {
                memoryGame = new MemoryGame("Memory Challenge", 180, gridSize);
                memoryGame.setGuiMode(true);
            }
            memoryGame.resetMemoryGame();
            resetBoard();
            updateGameInfo();
            setAllCardsEnabled(true);
        });
        
        controlPanel.add(startButton);
        controlPanel.add(pauseButton);
        controlPanel.add(resetButton);
        
        add(controlPanel, BorderLayout.SOUTH);
        
        // Setup timers
        flipBackTimer = new Timer(1000, e -> handleFlipBack());
        flipBackTimer.setRepeats(false);
        
        gameTimer = new Timer(1000, e -> updateTimer());
    }
    
    private JButton createCardButton(int row, int col) {
        JButton button = new JButton("?");
        button.setFont(new Font("Segoe UI", Font.BOLD, 24));
        button.setBackground(HIDDEN_COLOR);
        button.setForeground(Color.WHITE); // Keep hidden cards text white (on blue bg)
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        button.setPreferredSize(new Dimension(80, 80));
        button.setMinimumSize(new Dimension(80, 80));
        button.setMaximumSize(new Dimension(80, 80));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Store position
        button.putClientProperty("row", row);
        button.putClientProperty("col", col);
        
        button.addActionListener(e -> handleCardClick(button));
        
        return button;
    }
    
    private JLabel createInfoLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(color);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        return label;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        
        // --- IMPROVEMENT HERE: CHANGED TO BLACK FOR VISIBILITY ---
        button.setForeground(Color.BLACK); 
        // ---------------------------------------------------------
        
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    public void startNewGame() {
        // Ensure any existing timers or pending flips are stopped
        if (flipBackTimer != null) flipBackTimer.stop();
        if (gameTimer != null) gameTimer.stop();

        // Reset or create game model
        if (memoryGame == null) {
            memoryGame = new MemoryGame("Memory Challenge", 180, gridSize);
            memoryGame.setGuiMode(true);
        } else {
            memoryGame.resetMemoryGame();
        }

        // Initialize and start game model
        memoryGame.initializeGame();
        memoryGame.startGame();

        // Reset UI board from the fresh model
        resetBoard();
        updateGameInfo();

        // Enable all cards (fresh board has no matched cards)
        for (JButton[] row : cardButtons) {
            for (JButton button : row) {
                button.setEnabled(true);
            }
        }

        // Reset timers and state
        timeRemaining = memoryGame.getTimeLimit();
        updateTimerDisplay();
        isGameRunning = true;
        pauseButton.setEnabled(true);
        startButton.setEnabled(false);
        gameTimer.start();
    }
    
    private void resetBoard() {
        if (memoryGame == null) return;
        
        Card[][] board = memoryGame.getGameBoard();
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                Card card = board[row][col];
                JButton button = cardButtons[row][col];
                
                if (card != null) {
                    if (card.isMatched()) {
                        button.setText(card.getValue());
                        button.setBackground(MATCHED_COLOR);
                        button.setForeground(Color.WHITE); // Matched (Green) can stay white
                        button.setEnabled(false);
                    } else if (card.isRevealed()) {
                        button.setText(card.getValue());
                        button.setBackground(REVEALED_COLOR);
                        // IMPROVEMENT: Ensure text is dark on revealed (white) cards
                        button.setForeground(Color.DARK_GRAY); 
                    } else {
                        button.setText("?");
                        button.setBackground(HIDDEN_COLOR);
                        button.setForeground(Color.WHITE);
                    }
                }
            }
        }
    }
    
    private void handleCardClick(JButton button) {
        if (!isGameRunning || memoryGame == null || memoryGame.checkGameOver()) {
            return;
        }
        
        int row = (int) button.getClientProperty("row");
        int col = (int) button.getClientProperty("col");
        
        try {
            // Select card in game logic
            memoryGame.selectCard(row, col);
            
            // Update button appearance
            Card card = memoryGame.getCardAt(row, col);
            if (card != null && card.isRevealed()) {
                button.setText(card.getValue());
                button.setBackground(REVEALED_COLOR);
                // IMPROVEMENT: Dark text on revealed card
                button.setForeground(Color.DARK_GRAY);
            }
            
            // Check if two cards are selected
            if (memoryGame.hasTwoCardsSelected()) {
                // Disable all buttons temporarily
                setAllCardsEnabled(false);
                
                // Check for match
                boolean isMatch = memoryGame.checkMatch();
                
                if (isMatch) {
                    // Update matched cards immediately
                    updateMatchedCards();
                    
                    // Update game info
                    updateGameInfo();
                    
                    // Check if game is complete
                    if (memoryGame.isBoardCompleted()) {
                        endGame();
                        return;
                    }
                    
                    // Re-enable cards
                    setAllCardsEnabled(true);
                } else {
                    // Wait then flip back
                    flipBackTimer.start();
                }
            }
            
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage(), "Game Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleFlipBack() {
        if (memoryGame != null) {
            memoryGame.flipCardsBack();
            resetBoard();
            setAllCardsEnabled(true);
        }
    }
    
    private void updateMatchedCards() {
        if (memoryGame == null) return;
        
        Card[][] board = memoryGame.getGameBoard();
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                Card card = board[row][col];
                JButton button = cardButtons[row][col];
                
                if (card != null && card.isMatched()) {
                    button.setText(card.getValue());
                    button.setBackground(MATCHED_COLOR);
                    button.setForeground(Color.WHITE);
                    button.setEnabled(false);
                }
            }
        }
    }
    
    private void setAllCardsEnabled(boolean enabled) {
        if (cardButtons == null) return;
        
        for (JButton[] row : cardButtons) {
            for (JButton button : row) {
                // Only enable if card is not matched
                int rowIdx = (int) button.getClientProperty("row");
                int colIdx = (int) button.getClientProperty("col");
                Card card = memoryGame.getCardAt(rowIdx, colIdx);
                
                if (card == null || !card.isMatched()) {
                    button.setEnabled(enabled);
                }
            }
        }
    }
    
    private void togglePause() {
        if (!isGameRunning) return;
        
        if (memoryGame.isPaused()) {
            // Resume game
            memoryGame.startGame();
            pauseButton.setText("⏸ Pause");
            setAllCardsEnabled(true);
            gameTimer.start();
        } else {
            // Pause game
            memoryGame.pauseGame();
            pauseButton.setText("▶ Resume");
            setAllCardsEnabled(false);
            gameTimer.stop();
        }
    }
    
    private void updateTimer() {
        if (timeRemaining > 0) {
            timeRemaining--;
            updateTimerDisplay();
        } else {
            endGame();
        }
    }
    
    private void updateTimerDisplay() {
        timerLabel.setText("Time: " + timeRemaining + "s");
        
        // Color coding for time
        if (timeRemaining < 30) {
            timerLabel.setForeground(UpdatedMainGUI.DANGER_COLOR);
        } else if (timeRemaining < 60) {
            timerLabel.setForeground(UpdatedMainGUI.WARNING_COLOR);
        } else {
            timerLabel.setForeground(new Color(241, 196, 15));
        }
    }
    
    private void updateGameInfo() {
        if (memoryGame == null) return;
        
        scoreLabel.setText("Score: " + memoryGame.getCurrentScore());
        pairsLabel.setText("Pairs: " + memoryGame.getMatchedPairs() + "/" + memoryGame.getTotalPairs());
        attemptsLabel.setText("Attempts: " + memoryGame.getAttempts());
    }
    
    private void endGame() {
        isGameRunning = false;
        gameTimer.stop();
        flipBackTimer.stop();
        
        if (memoryGame != null) {
            memoryGame.endGame();
            
            // Update player stats
            Player player = mainGUI.getCurrentPlayer();
            if (player != null) {
                player.updateStats(memoryGame.getCurrentScore(), "memory");
                player.forceSave();
            }
            
            // Show results
            String result = String.format(
                "<html><center><h2>Memory Game Complete!</h2>" +
                "<p>Final Score: <b>%d</b></p>" +
                "<p>Pairs Matched: %d/%d</p>" +
                "<p>Total Attempts: %d</p>" +
                "<p>Efficiency: %.1f%%</p>" +
                "<p>Time Remaining: %d seconds</p>",
                memoryGame.getCurrentScore(),
                memoryGame.getMatchedPairs(),
                memoryGame.getTotalPairs(),
                memoryGame.getAttempts(),
                memoryGame.getAttempts() > 0 ? 
                    (memoryGame.getMatchedPairs() * 100.0 / memoryGame.getAttempts()) : 0,
                timeRemaining
            );
            
            showMessage(result, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        }
        
        // Reset UI
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        pauseButton.setText("⏸ Pause");
    }
    
    private void confirmQuit() {
        if (isGameRunning) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Quit current game? Progress will be lost.",
                "Quit Game",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (choice == JOptionPane.YES_OPTION) {
                isGameRunning = false;
                if (gameTimer != null) gameTimer.stop();
                if (flipBackTimer != null) flipBackTimer.stop();
                mainGUI.returnToMainMenu();
            }
        } else {
            mainGUI.returnToMainMenu();
        }
    }
    
    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(
            this,
            message,
            title,
            messageType
        );
    }
}