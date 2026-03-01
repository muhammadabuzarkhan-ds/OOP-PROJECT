import java.util.Scanner;

public class Logicgame extends Game {
    // Attributes
    private String currentPuzzle;
    private String correctAnswer;
    private int hintsLeft;
    private boolean isSolved;
    private int puzzlesSolved;
    private int totalPuzzles;
    private boolean guiMode = false;
    
    // Constructor
    public Logicgame(String gameName, int timeLimit) {
        super(gameName, timeLimit);
        this.hintsLeft = 3; 
        this.isSolved = false;
        this.puzzlesSolved = 0;
        this.totalPuzzles = 5; // Default 5 puzzles per game
        loadPuzzle();
    }
    
    // Constructor with custom puzzle count
    public Logicgame(String gameName, int timeLimit, int totalPuzzles) {
        super(gameName, timeLimit);
        if (totalPuzzles <= 0) {
            throw new IllegalArgumentException("Total puzzles must be positive");
        }
        this.hintsLeft = 3;
        this.isSolved = false;
        this.puzzlesSolved = 0;
        this.totalPuzzles = totalPuzzles;
        loadPuzzle();
    }

    // Getters
    public String getCurrentPuzzle() {
        return currentPuzzle;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public int getHintsLeft() {
        return hintsLeft;
    }

    public boolean isSolved() {
        return isSolved;
    }

    public int getPuzzlesSolved() {
        return puzzlesSolved;
    }

    public int getTotalPuzzles() {
        return totalPuzzles;
    }
    
    // Setters with validation
    public void setCurrentPuzzle(String currentPuzzle) {
        if (currentPuzzle == null || currentPuzzle.trim().isEmpty()) {
            throw new IllegalArgumentException("Puzzle cannot be null or empty");
        }
        this.currentPuzzle = currentPuzzle;
    }

    public void setCorrectAnswer(String correctAnswer) {
        if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
            throw new IllegalArgumentException("Answer cannot be null or empty");
        }
        this.correctAnswer = correctAnswer;
    }

    public void setHintsLeft(int hintsLeft) {
        if (hintsLeft < 0) {
            throw new IllegalArgumentException("Hints left cannot be negative");
        }
        this.hintsLeft = hintsLeft;
    }

    public void setSolved(boolean isSolved) {
        this.isSolved = isSolved;
    }

    public void setPuzzlesSolved(int puzzlesSolved) {
        if (puzzlesSolved < 0) {
            throw new IllegalArgumentException("Puzzles solved cannot be negative");
        }
        if (puzzlesSolved > totalPuzzles) {
            throw new IllegalArgumentException("Puzzles solved cannot exceed total puzzles");
        }
        this.puzzlesSolved = puzzlesSolved;
    }

    public void setTotalPuzzles(int totalPuzzles) {
        if (totalPuzzles <= 0) {
            throw new IllegalArgumentException("Total puzzles must be positive");
        }
        this.totalPuzzles = totalPuzzles;
    }

    // Basic GUI mode toggle for integration with panels
    public void setGuiMode(boolean guiMode) {
        this.guiMode = guiMode;
    }

    public boolean isGuiMode() {
        return guiMode;
    }
    
    // Behaviors
    
    // Load a random logic puzzle
    public void loadPuzzle() {
        String[][] puzzles = {
            {"I speak without a mouth and hear without ears. I have no body, but I come alive with wind. What am I?", "echo"},
            {"The more you take, the more you leave behind. What am I?", "footsteps"},
            {"What has keys but can't open locks?", "piano"},
            {"What has a heart that doesn't beat?", "artichoke"},
            {"What can travel around the world while staying in a corner?", "stamp"},
            {"What has a head, a tail, but no body?", "coin"},
            {"The more of me you take, the more you leave behind. What am I?", "footsteps"},
            {"What comes once in a minute, twice in a moment, but never in a thousand years?", "m"},
            {"What has cities but no houses, forests but no trees, and rivers but no water?", "map"},
            {"What gets wet while drying?", "towel"}
        };
        
        int randomIndex = (int) (Math.random() * puzzles.length);
        currentPuzzle = puzzles[randomIndex][0];
        correctAnswer = puzzles[randomIndex][1];
        isSolved = false;
    }
    
    // Check if player's answer is correct
    public boolean checkAnswer(String playerAnswer) {
        if (playerAnswer == null || playerAnswer.trim().isEmpty()) {
            throw new IllegalArgumentException("Answer cannot be null or empty");
        }
        
        // Additional validation
        if (playerAnswer.length() > 100) {
            throw new IllegalArgumentException("Answer too long (max 100 characters)");
        }
        
        // Check for harmful characters (basic sanitization)
        if (!playerAnswer.matches("[a-zA-Z0-9\\s]+")) {
            System.out.println("  Warning: Answer contains special characters");
        }
        
        // Case-insensitive comparison, remove spaces
        String normalizedPlayerAnswer = playerAnswer.toLowerCase().trim().replaceAll("\\s+", "");
        String normalizedCorrectAnswer = correctAnswer.toLowerCase().trim().replaceAll("\\s+", "");
        
        boolean isCorrect = normalizedPlayerAnswer.equals(normalizedCorrectAnswer);
        
        if (isCorrect) {
            isSolved = true;
            puzzlesSolved++;
            updateScore(25); // 25 points per correct puzzle
            System.out.println(" Correct! +25 points");
            
            if (puzzlesSolved < totalPuzzles) {
                loadPuzzle(); // Load next puzzle
            } else {
                endGame(); // All puzzles solved
            }
        } else {
            System.out.println(" Incorrect answer. Try again!");
        }
        
        showResult(isCorrect);
        return isCorrect;
    }
    
    // Get a hint for the current puzzle
    public String getHint() {
        if (hintsLeft <= 0) {
            return "No  hints left!";
        }
        
        hintsLeft--;
        String hint = " ";
        
        // Generate hint based on answer length
        int answerLength = correctAnswer.length();
        hint = "Hint: The answer has " + answerLength + " letters";
        
        // First letter hint
        if (answerLength > 3) {
            hint += " and starts with '" + correctAnswer.charAt(0) + "'";
        }
        
        updateScore(-10); // Deduct 10 points for using hint
        System.out.println(" Hint used! -10 points");
        System.out.println("Hints left: " + hintsLeft);
        
        return hint;
    }
    
    // Display puzzle information
    public void displayPuzzleInfo() {
        System.out.println("\n=== LOGIC PUZZLE ===");
        System.out.println("Puzzle " + (puzzlesSolved + 1) + "/" + totalPuzzles);
        System.out.println("Hints available: " + hintsLeft);
        System.out.println("Time remaining: " + (getTimeLimit() > 0 ? getTimeLimit() + " seconds" : "No time limit"));
        System.out.println("===================");
    }
    
    // Show result feedback
    public void showResult(boolean isCorrect) {
        if (isCorrect) {
            System.out.println(" Great thinking! Puzzle solved!");
            System.out.println("Puzzles solved: " + puzzlesSolved + "/" + totalPuzzles);
        } else {
            System.out.println(" Think carefully... You can use a hint if needed!");
        }
    }
    
    // Calculate final score
    public void calculateScore() {
        int puzzleBonus = puzzlesSolved * 15;
        int hintPenalty = (3 - hintsLeft) * 10; // 10 points per hint used
        int timeBonus = (getTimeLimit() > 0 && !checkGameOver()) ? 75 : 0;
        
        int finalScore = getCurrentScore() + puzzleBonus - hintPenalty + timeBonus;
        setCurrentScore(Math.max(0, finalScore)); // Ensure score doesn't go negative
        
        System.out.println("======= LOGIC GAME RESULTS =======");
        System.out.println("Puzzles Solved: " + puzzlesSolved + "/" + totalPuzzles);
        System.out.println("Hints Used: " + (3 - hintsLeft));
        System.out.println("Final Score: " + getCurrentScore());
        System.out.println("===================================");
    }
    
    // NEW: Interactive gameplay method WITHOUT THREAD CONCEPTS
    public void playInteractive(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null");
        }
        
        System.out.println("\n🎮 HOW TO PLAY LOGIC GAME:");
        System.out.println("1. Read the puzzle and type your answer");
        System.out.println("2. Type 'hint' to get a hint (-10 points)");
        System.out.println("3. Type 'skip' to skip to next puzzle (no points)");
        System.out.println("4. Type 'quit' to end game early");
        System.out.println("5. You have " + getTimeLimit() + " seconds!");
        
        long startTime = System.currentTimeMillis();
        long timeout = getTimeLimit() > 0 ? getTimeLimit() * 1000L : Long.MAX_VALUE;
        
        try {
            while (!checkGameOver() && (System.currentTimeMillis() - startTime) < timeout) {
                displayPuzzleInfo();
                System.out.println("\n" + currentPuzzle);
                
                while (!isSolved && puzzlesSolved < totalPuzzles) {
                    try {
                        System.out.print("\nYour answer (or 'hint', 'skip', 'quit'): ");
                        String playerAnswer = scanner.nextLine().trim();
                        
                        if (playerAnswer == null || playerAnswer.isEmpty()) {
                            System.out.println("  Please enter a valid input.");
                            continue;
                        }
                        
                        if (playerAnswer.equalsIgnoreCase("quit")) {
                            System.out.println("Game ended by player.");
                            endGame();
                            return;
                        }
                        
                        if (playerAnswer.equalsIgnoreCase("hint")) {
                            String hint = getHint();
                            System.out.println(hint);
                            continue;
                        }
                        
                        if (playerAnswer.equalsIgnoreCase("skip")) {
                            skipPuzzle();
                            break;
                        }
                        
                        if (checkAnswer(playerAnswer)) {
                            break;
                        }
                        
                    } catch (IllegalArgumentException e) {
                        System.out.println("  Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("  An unexpected error occurred. Please try again.");
                        if (scanner.hasNextLine()) {
                            scanner.nextLine(); // Clear buffer
                        }
                    }
                }
                
                if (puzzlesSolved < totalPuzzles && !isCompleted()) {
                    System.out.println("\n═══════════════════════════════");
                    System.out.println("   Current Score: " + getCurrentScore());
                    System.out.println("   Puzzles Solved: " + puzzlesSolved + "/" + totalPuzzles);
                    System.out.println("   Hints Left: " + hintsLeft);
                    System.out.println("═══════════════════════════════");
                    
                    // Simple pause without Thread.sleep - using busy wait
                    System.out.print("Continuing");
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 100000; j++) {
                            // Busy wait
                        }
                        System.out.print(".");
                    }
                    System.out.println();
                }
            }
            
            // Timeout check
            if (getTimeLimit() > 0 && (System.currentTimeMillis() - startTime) >= timeout) {
                System.out.println("\n Time's up!");
            }
            
        } catch (Exception e) {
            System.out.println("  An unexpected error occurred in the game: " + e.getMessage());
        } finally {
            if (!isCompleted()) {
                endGame();
            }
        }
    }
    
    // Abstract method implementations
    
    @Override
    public void initializeGame() {
        System.out.println("Initializing Logic Game...");
        resetGame();
        hintsLeft = 3;
        puzzlesSolved = 0;
        loadPuzzle();
        System.out.println("Solve " + totalPuzzles + " logic puzzles!");
    }
    
    @Override
    public void startGame() {
        System.out.println("Logic Game Started!");
        setPaused(false);
        setRunning(true);
    }
    
    @Override
    public void pauseGame() {
        if (!isCompleted()) {
            setPaused(true);
            setRunning(false);
            System.out.println("Logic Game paused.");
        }
    }
    
    @Override
    public void endGame() {
        setCompleted(true);
        setRunning(false);
        calculateScore();
        System.out.println("Logic Game completed!");
    }
    
    @Override
    public boolean checkGameOver() {
        return isCompleted() || puzzlesSolved >= totalPuzzles;
    }
    
    // Skip current puzzle (for when player gets stuck)
    public void skipPuzzle() {
        if (puzzlesSolved < totalPuzzles) {
            System.out.println("Puzzle skipped! Loading next puzzle...");
            puzzlesSolved++; // Count as attempted but not solved
            if (puzzlesSolved < totalPuzzles) {
                loadPuzzle();
            } else {
                endGame();
            }
        } else {
            endGame();
        }
    }
    
    // Reset for new game
    public void resetLogicGame() {
        resetGame();
        hintsLeft = 3;
        puzzlesSolved = 0;
        isSolved = false;
        loadPuzzle();
    }
    
    // Display game statistics
    public void displayGameStats() {
        displayGameDetails();
        System.out.println("Logic Game Specific:");
        System.out.println("Puzzles Solved: " + puzzlesSolved + "/" + totalPuzzles);
        System.out.println("Current Puzzle: " + currentPuzzle);
        System.out.println("Hints Left: " + hintsLeft);
        System.out.println("Current Status: " + (isSolved ? "Puzzle Solved" : "Unsolved"));
    }
}