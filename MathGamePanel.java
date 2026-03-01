import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Math Game GUI Panel
 */
public class MathGamePanel extends JPanel {
    private UpdatedMainGUI mainGUI;
    private Mathgame mathGame;
    private Timer gameTimer;
    
    // UI Components
    private JLabel equationLabel;
    private JTextField answerField;
    private JButton submitButton;
    private JButton pauseButton;
    private JButton quitButton;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JLabel progressLabel;
    private JLabel accuracyLabel;
    private JProgressBar progressBar;
    
    // Game state
    private boolean isGameRunning = false;
    private int timeRemaining;
    
    public MathGamePanel(UpdatedMainGUI mainGUI) {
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
        
        JLabel titleLabel = new JLabel(" Math Challenge", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
        
        // FIXED: Quit button will now have dark text
        quitButton = createStyledButton("← Quit to Menu", UpdatedMainGUI.DANGER_COLOR);
        quitButton.addActionListener(e -> confirmQuit());
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(quitButton, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Game Info Panel (top right)
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        infoPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        timerLabel = createInfoLabel("Time: 120s", UpdatedMainGUI.WARNING_COLOR);
        scoreLabel = createInfoLabel("Score: 0", UpdatedMainGUI.SUCCESS_COLOR);
        progressLabel = createInfoLabel("Question: 0/10", UpdatedMainGUI.SECONDARY_COLOR);
        accuracyLabel = createInfoLabel("Accuracy: 0%", UpdatedMainGUI.PRIMARY_COLOR);
        
        infoPanel.add(timerLabel);
        infoPanel.add(scoreLabel);
        infoPanel.add(progressLabel);
        infoPanel.add(accuracyLabel);
        
        headerPanel.add(infoPanel, BorderLayout.EAST);
        
        // Main Game Panel
        JPanel gamePanel = new JPanel(new GridBagLayout());
        gamePanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Equation Display
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        equationLabel = new JLabel("Press Start to begin!", SwingConstants.CENTER);
        equationLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        equationLabel.setForeground(UpdatedMainGUI.TEXT_COLOR);
        equationLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 3),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        equationLabel.setOpaque(true);
        equationLabel.setBackground(Color.WHITE);
        gamePanel.add(equationLabel, gbc);
        
        // Progress Bar
        gbc.gridy = 1;
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        progressBar.setForeground(UpdatedMainGUI.PRIMARY_COLOR);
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
        answerField = new JTextField(10);
        answerField.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        answerField.setHorizontalAlignment(JTextField.CENTER);
        answerField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UpdatedMainGUI.SECONDARY_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        answerField.setEnabled(false);
        answerField.addActionListener(e -> submitAnswer());
        gamePanel.add(answerField, gbc);
        
        // Control Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(UpdatedMainGUI.BACKGROUND_COLOR);
        
        // FIXED: All buttons below now use the updated createStyledButton method
        submitButton = createStyledButton("Submit Answer", UpdatedMainGUI.SUCCESS_COLOR);
        submitButton.addActionListener(e -> submitAnswer());
        submitButton.setEnabled(false);
        
        pauseButton = createStyledButton("⏸ Pause", UpdatedMainGUI.WARNING_COLOR);
        pauseButton.addActionListener(e -> togglePause());
        
        JButton startButton = createStyledButton("▶ Start Game", UpdatedMainGUI.PRIMARY_COLOR);
        startButton.addActionListener(e -> startNewGame());
        
        buttonPanel.add(startButton);
        buttonPanel.add(submitButton);
        buttonPanel.add(pauseButton);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gamePanel.add(buttonPanel, gbc);
        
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
    
    // === IMPROVED METHOD TO FIX VISIBILITY ===
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        // Slightly increased font size for better readability
        button.setFont(new Font("Segoe UI", Font.BOLD, 16)); 
        button.setBackground(color);
        
        // CHANGED: Use Black (or very dark gray) text instead of White
        // This makes the text visible on light-colored buttons
        button.setForeground(new Color(20, 20, 20)); 
        
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Darken the background slightly on hover, keeping text black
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
        if (mathGame == null) {
            mathGame = new Mathgame("Math Challenge", 120);
            mathGame.setGuiMode(true);
        } else {
            mathGame.resetMathGame();
        }
        
        mathGame.initializeGame();
        mathGame.startGame();
        
        // Generate first equation
        mathGame.generateNewEquation();
        
        // Update UI
        updateEquationDisplay();
        scoreLabel.setText("Score: " + mathGame.getCurrentScore());
        progressLabel.setText("Question: " + mathGame.getCurrentEquationNumber() + "/10");
        accuracyLabel.setText("Accuracy: " + mathGame.getAccuracyPercentage() + "%");
        progressBar.setValue(mathGame.getProgressPercentage());
        
        // Enable controls
        answerField.setEnabled(true);
        submitButton.setEnabled(true);
        pauseButton.setText("⏸ Pause");
        answerField.requestFocus();
        
        // Start timer
        timeRemaining = mathGame.getTimeLimit();
        updateTimerDisplay();
        isGameRunning = true;
        gameTimer.start();
    }
    
    private void updateEquationDisplay() {
        if (mathGame != null && mathGame.hasCurrentEquation()) {
            equationLabel.setText(mathGame.getCurrentEquationString());
        }
    }
    
    private void submitAnswer() {
        if (!isGameRunning || mathGame == null) {
            return;
        }

        // Allow submitting the current answer even if the game reports it's over
        // (permits submitting the final question answer when answered before time)
        if (mathGame.checkGameOver() && (mathGame.getCurrentEquationString() == null || mathGame.getCurrentEquationString().isEmpty())) {
            return;
        }
        
        try {
            String answerText = answerField.getText().trim();
            if (answerText.isEmpty()) {
                showMessage("Please enter an answer!", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int answer = Integer.parseInt(answerText);
            boolean isCorrect = mathGame.validateAnswer(answer);
            
            // Visual feedback
            if (isCorrect) {
                equationLabel.setBackground(new Color(220, 255, 220));
                equationLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UpdatedMainGUI.SUCCESS_COLOR, 3),
                    BorderFactory.createEmptyBorder(30, 50, 30, 50)
                ));
            } else {
                equationLabel.setBackground(new Color(255, 220, 220));
                equationLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UpdatedMainGUI.DANGER_COLOR, 3),
                    BorderFactory.createEmptyBorder(30, 50, 30, 50)
                ));
            }
            
            // Update UI
            scoreLabel.setText("Score: " + mathGame.getCurrentScore());
            progressLabel.setText("Question: " + mathGame.getCurrentEquationNumber() + "/10");
            accuracyLabel.setText("Accuracy: " + mathGame.getAccuracyPercentage() + "%");
            progressBar.setValue(mathGame.getProgressPercentage());
            
            // Clear field
            answerField.setText("");
            
            // Reset background after delay
            Timer resetTimer = new Timer(500, e -> {
                equationLabel.setBackground(Color.WHITE);
                equationLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UpdatedMainGUI.PRIMARY_COLOR, 3),
                    BorderFactory.createEmptyBorder(30, 50, 30, 50)
                ));
                
                // Generate next equation if game not over
                if (!mathGame.checkGameOver()) {
                    mathGame.generateNewEquation();
                    updateEquationDisplay();
                    answerField.requestFocus();
                } else {
                    endGame();
                }
            });
            resetTimer.setRepeats(false);
            resetTimer.start();
            
        } catch (NumberFormatException e) {
            showMessage("Please enter a valid number!", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            answerField.selectAll();
            answerField.requestFocus();
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage(), "Game Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void togglePause() {
        if (!isGameRunning) return;
        
        if (mathGame.isPaused()) {
            // Resume game
            mathGame.startGame();
            pauseButton.setText("⏸ Pause");
            answerField.setEnabled(true);
            submitButton.setEnabled(true);
            gameTimer.start();
        } else {
            // Pause game
            mathGame.pauseGame();
            pauseButton.setText("▶ Resume");
            answerField.setEnabled(false);
            submitButton.setEnabled(false);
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
    
    private void endGame() {
        isGameRunning = false;
        gameTimer.stop();
        
        if (mathGame != null) {
            mathGame.endGame();
            
            // Update player stats
            Player player = mainGUI.getCurrentPlayer();
            if (player != null) {
                player.updateStats(mathGame.getCurrentScore(), "math");
                player.forceSave();
            }
            
            // Show results
            String result = String.format(
                "<html><center><h2>Math Game Complete!</h2>" +
                "<p>Final Score: <b>%d</b></p>" +
                "<p>Correct Answers: %d/%d</p>" +
                "<p>Accuracy: %d%%</p>" +
                "<p>Time Remaining: %d seconds</p>",
                mathGame.getCurrentScore(),
                mathGame.getCorrectAnswers(),
                mathGame.getTotalQuestions(),
                mathGame.getAccuracyPercentage(),
                timeRemaining
            );
            
            showMessage(result, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        }
        
        // Reset UI
        equationLabel.setText("Press Start to play again!");
        answerField.setEnabled(false);
        submitButton.setEnabled(false);
        pauseButton.setEnabled(false);
        answerField.setText("");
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