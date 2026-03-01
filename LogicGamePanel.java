import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.Timer;

/**
 * Logic Game GUI Panel
 */
public class LogicGamePanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private Logicgame logicGame;
    private Timer gameTimer;
    
    // UI Components
    private JLabel puzzleLabel;
    private JTextField answerField;
    private JButton submitButton;
    private JButton hintButton;
    private JButton skipButton;
    private JButton pauseButton;
    private JButton quitButton;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JLabel puzzleLabel2;
    private JLabel hintsLabel;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    
    // Game state
    private boolean isGameRunning = false;
    private int timeRemaining;
    
    public LogicGamePanel(UpdatedMainGUI mainGUI) {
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
        
        JLabel titleLabel = new JLabel(" Logic Puzzles", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        quitButton = createStyledButton("← Quit to Menu", UpdatedMainGUI.DANGER_COLOR);
        quitButton.addActionListener(e -> confirmQuit());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(quitButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Game Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        infoPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        timerLabel = createInfoLabel("Time: 300s", UpdatedMainGUI.WARNING_COLOR);
        scoreLabel = createInfoLabel("Score: 0", UpdatedMainGUI.SUCCESS_COLOR);
        puzzleLabel2 = createInfoLabel("Puzzle: 0/5", UpdatedMainGUI.SECONDARY_COLOR);
        hintsLabel = createInfoLabel("Hints: 3", UpdatedMainGUI.PRIMARY_COLOR);
        statusLabel = createInfoLabel("Status: Ready", new Color(155, 89, 182));
        
        infoPanel.add(timerLabel);
        infoPanel.add(scoreLabel);
        infoPanel.add(puzzleLabel2);
        infoPanel.add(hintsLabel);
        infoPanel.add(statusLabel);
        
        headerPanel.add(infoPanel, BorderLayout.EAST);
        
        // Main Game Panel
        JPanel gamePanel = new JPanel(new GridBagLayout());
        gamePanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Puzzle Display
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        puzzleLabel = new JLabel("Press Start to begin!", SwingConstants.CENTER);
        puzzleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        puzzleLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        puzzleLabel.setBorder(BorderFactory.createCompoundBorder(
              BorderFactory.createLineBorder(new Color(155, 89, 182), 3),
              BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        puzzleLabel.setOpaque(true);
        puzzleLabel.setBackground(Color.BLACK);
        puzzleLabel.setPreferredSize(new Dimension(600, 150));
        gamePanel.add(puzzleLabel, gbc);
        
        // Progress Bar
        gbc.gridy = 1;
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        progressBar.setForeground(new Color(155, 89, 182));
        progressBar.setBackground(new Color(230, 230, 230));
        gamePanel.add(progressBar, gbc);
        
        // Answer Input
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel answerPrompt = new JLabel("Your Answer:");
        answerPrompt.setFont(new Font("Segoe UI", Font.BOLD, 18));
        answerPrompt.setForeground(UpdatedMainGUI.TEXT_COLOR);
        gamePanel.add(answerPrompt, gbc);
        
        gbc.gridx = 1;
        answerField = new JTextField(20);
        answerField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        answerField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SECONDARY_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        answerField.setEnabled(false);
        answerField.addActionListener(e -> submitAnswer());
        gamePanel.add(answerField, gbc);
        
        // Hint Display
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel hintDisplay = new JLabel("Use hints wisely (-10 points each)", SwingConstants.CENTER);
        hintDisplay.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        hintDisplay.setForeground(UpdatedMainGUI.TEXT_COLOR);
        gamePanel.add(hintDisplay, gbc);
        
        // Control Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        JButton startButton = createStyledButton("▶ Start Game", new Color(155, 89, 182));
        startButton.addActionListener(e -> startNewGame());
        
        submitButton = createStyledButton("Submit Answer", UpdatedMainGUI.SUCCESS_COLOR);
        submitButton.addActionListener(e -> submitAnswer());
        submitButton.setEnabled(false);
        
        hintButton = createStyledButton("💡 Get Hint", UpdatedMainGUI.WARNING_COLOR);
        hintButton.addActionListener(e -> getHint());
        hintButton.setEnabled(false);
        
        skipButton = createStyledButton("⏭ Skip Puzzle", new Color(149, 165, 166));
        skipButton.addActionListener(e -> skipPuzzle());
        skipButton.setEnabled(false);
        
        pauseButton = createStyledButton("⏸ Pause", UpdatedMainGUI.WARNING_COLOR);
        pauseButton.addActionListener(e -> togglePause());
        pauseButton.setEnabled(false);
        
        buttonPanel.add(startButton);
        buttonPanel.add(submitButton);
        buttonPanel.add(hintButton);
        buttonPanel.add(skipButton);
        buttonPanel.add(pauseButton);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gamePanel.add(buttonPanel, gbc);
        
        // Instructions Panel
        JPanel instructionsPanel = new JPanel(new BorderLayout(10, 10));
        instructionsPanel.setBackground(new Color(245, 245, 245));
        instructionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SECONDARY_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel instructionsTitle = new JLabel("ℹ How to Play:");
        instructionsTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        instructionsTitle.setForeground(UpdatedMainGUI.TEXT_COLOR);
        
        JTextArea instructionsText = new JTextArea(
            "1. Read the puzzle carefully\n" +
            "2. Type your answer in the box\n" +
            "3. Use hints if stuck (-10 points)\n" +
            "4. Skip puzzle if too difficult (no points)\n" +
            "5. Solve all 5 puzzles to complete the game"
        );
        instructionsText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        instructionsText.setBackground(new Color(245, 245, 245));
        instructionsText.setEditable(false);
        instructionsText.setLineWrap(true);
        instructionsText.setWrapStyleWord(true);
        
        instructionsPanel.add(instructionsTitle, BorderLayout.NORTH);
        instructionsPanel.add(instructionsText, BorderLayout.CENTER);
        
        gbc.gridy = 5;
        gamePanel.add(instructionsPanel, gbc);
        
        add(gamePanel, BorderLayout.CENTER);
        
        // Timer setup
        gameTimer = new Timer(1000, e -> updateTimer());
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
        button.setForeground(Color.BLUE);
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
        if (logicGame == null) {
            logicGame = new Logicgame("Logic Challenge", 300);
        } else {
            logicGame.resetLogicGame();
        }
        
        logicGame.initializeGame();
        logicGame.startGame();
        
        // Load first puzzle
        logicGame.loadPuzzle();
        
        // Update UI
        updatePuzzleDisplay();
        scoreLabel.setText("Score: " + logicGame.getCurrentScore());
        puzzleLabel2.setText("Puzzle: " + (logicGame.getPuzzlesSolved() + 1) + "/5");
        hintsLabel.setText("Hints: " + logicGame.getHintsLeft());
        statusLabel.setText("Status: Playing");
        progressBar.setValue((logicGame.getPuzzlesSolved() * 100) / 5);
        
        // Enable controls
        answerField.setEnabled(true);
        submitButton.setEnabled(true);
        hintButton.setEnabled(true);
        skipButton.setEnabled(true);
        pauseButton.setEnabled(true);
        pauseButton.setText("⏸ Pause");
        answerField.requestFocus();
        
        // Start timer
        timeRemaining = logicGame.getTimeLimit();
        updateTimerDisplay();
        isGameRunning = true;
        gameTimer.start();
    }
    
    private void updatePuzzleDisplay() {
        if (logicGame != null) {
            String puzzle = logicGame.getCurrentPuzzle();
            if (puzzle != null) {
                puzzleLabel.setText("<html><center>" + puzzle + "</center></html>");
            }
        }
    }
    
    private void submitAnswer() {
        if (!isGameRunning || logicGame == null || logicGame.checkGameOver()) {
            return;
        }
        
        try {
            String answer = answerField.getText().trim();
            if (answer.isEmpty()) {
                showMessage("Please enter an answer!", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            boolean isCorrect = logicGame.checkAnswer(answer);
            
            // Visual feedback
            if (isCorrect) {
                puzzleLabel.setBackground(new Color(220, 255, 220));
                puzzleLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UpdatedMainGUI.SUCCESS_COLOR, 3),
                    BorderFactory.createEmptyBorder(30, 50, 30, 50)
                ));
                statusLabel.setText("Status: Correct!");
            } else {
                puzzleLabel.setBackground(new Color(255, 220, 220));
                puzzleLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UpdatedMainGUI.DANGER_COLOR, 3),
                    BorderFactory.createEmptyBorder(30, 50, 30, 50)
                ));
                statusLabel.setText("Status: Incorrect");
            }
            
            // Update UI
            scoreLabel.setText("Score: " + logicGame.getCurrentScore());
            puzzleLabel2.setText("Puzzle: " + (logicGame.getPuzzlesSolved() + 1) + "/5");
            hintsLabel.setText("Hints: " + logicGame.getHintsLeft());
            progressBar.setValue((logicGame.getPuzzlesSolved() * 100) / 5);
            
            // Clear field
            answerField.setText("");
            
            // Reset background after delay
            Timer resetTimer = new Timer(1500, e -> {
                puzzleLabel.setBackground(Color.WHITE);
                puzzleLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(155, 89, 182), 3),
                      BorderFactory.createEmptyBorder(30, 50, 30, 50)
                ));
                
                // Check if game is over
                if (logicGame.checkGameOver()) {
                    endGame();
                } else {
                    // Update puzzle if needed
                    if (!logicGame.isSolved()) {
                        updatePuzzleDisplay();
                    } else {
                        // Load next puzzle
                        logicGame.loadPuzzle();
                        updatePuzzleDisplay();
                        statusLabel.setText("Status: Next Puzzle");
                    }
                    answerField.requestFocus();
                }
            });
            resetTimer.setRepeats(false);
            resetTimer.start();
            
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage(), "Game Error", JOptionPane.ERROR_MESSAGE);
            answerField.selectAll();
            answerField.requestFocus();
        }
    }
    
    private void getHint() {
        if (!isGameRunning || logicGame == null || logicGame.checkGameOver()) {
            return;
        }
        
        String hint = logicGame.getHint();
        
        // Show hint in a dialog
        JOptionPane.showMessageDialog(this,
            hint,
            "Hint (-10 points)",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Update UI
        scoreLabel.setText("Score: " + logicGame.getCurrentScore());
        hintsLabel.setText("Hints: " + logicGame.getHintsLeft());
        statusLabel.setText("Status: Hint Used");
        
        answerField.requestFocus();
    }
    
    private void skipPuzzle() {
        if (!isGameRunning || logicGame == null || logicGame.checkGameOver()) {
            return;
        }
        
        int choice = JOptionPane.showConfirmDialog(this,
            "Skip current puzzle?\nYou won't earn points for this puzzle.",
            "Skip Puzzle",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            logicGame.skipPuzzle();
            
            // Update UI
            puzzleLabel2.setText("Puzzle: " + (logicGame.getPuzzlesSolved() + 1) + "/5");
            progressBar.setValue((logicGame.getPuzzlesSolved() * 100) / 5);
            statusLabel.setText("Status: Skipped");
            
            if (logicGame.checkGameOver()) {
                endGame();
            } else {
                updatePuzzleDisplay();
                answerField.setText("");
                answerField.requestFocus();
            }
        }
    }
    
    private void togglePause() {
        if (!isGameRunning) return;
        
        if (logicGame.isPaused()) {
            // Resume game
            logicGame.startGame();
            pauseButton.setText("⏸ Pause");
            answerField.setEnabled(true);
            submitButton.setEnabled(true);
            hintButton.setEnabled(true);
            skipButton.setEnabled(true);
            gameTimer.start();
            statusLabel.setText("Status: Playing");
        } else {
            // Pause game
            logicGame.pauseGame();
            pauseButton.setText("▶ Resume");
            answerField.setEnabled(false);
            submitButton.setEnabled(false);
            hintButton.setEnabled(false);
            skipButton.setEnabled(false);
            gameTimer.stop();
            statusLabel.setText("Status: Paused");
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
        } else if (timeRemaining < 120) {
            timerLabel.setForeground(new Color(241, 196, 15));
        } else {
            timerLabel.setForeground(new Color(52, 152, 219));
        }
    }
    
    private void endGame() {
        isGameRunning = false;
        gameTimer.stop();
        
        if (logicGame != null) {
            logicGame.endGame();
            
            // Update player stats
            Player player = mainGUI.getCurrentPlayer();
            if (player != null) {
                player.updateStats(logicGame.getCurrentScore(), "logic");
                player.forceSave();
            }
            
            // Show results
            String result = String.format(
                "<html><center><h2>Logic Game Complete!</h2>" +
                "<p>Final Score: <b>%d</b></p>" +
                "<p>Puzzles Solved: %d/%d</p>" +
                "<p>Hints Used: %d</p>" +
                "<p>Time Remaining: %d seconds</p>",
                logicGame.getCurrentScore(),
                logicGame.getPuzzlesSolved(),
                logicGame.getTotalPuzzles(),
                3 - logicGame.getHintsLeft(),
                timeRemaining
            );
            
            showMessage(result, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        }
        
        // Reset UI
        puzzleLabel.setText("Press Start to play again!");
        answerField.setEnabled(false);
        submitButton.setEnabled(false);
        hintButton.setEnabled(false);
        skipButton.setEnabled(false);
        pauseButton.setEnabled(false);
        answerField.setText("");
        statusLabel.setText("Status: Game Over");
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