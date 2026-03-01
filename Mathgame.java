// 
import java.util.Scanner;

public class Mathgame extends Game {
    // Attributes
    private int currentEquationAnswer;
    private int playerAnswer;
    private int correctAnswers;
    private int totalQuestions;
    private int currentEquationNumber;
    
    // NEW: GUI-compatible equation storage
    private String currentEquationString;
    private int operand1;
    private int operand2;
    private String operatorSymbol;
    private boolean guiMode = false;
    
    // Constructor
    public Mathgame(String gameName, int timeLimit) {
        super(gameName, timeLimit);
        this.correctAnswers = 0;
        this.totalQuestions = 10; 
        this.currentEquationNumber = 0;
        this.currentEquationAnswer = 0;
        this.playerAnswer = 0;
        this.currentEquationString = "";
        this.operatorSymbol = "";
    }
    
    // Constructor with custom question count 
    public Mathgame(String gameName, int timeLimit, int totalQuestions) {
        super(gameName, timeLimit);
        if (totalQuestions <= 0) {
            throw new IllegalArgumentException("Total questions must be positive");
        }
        this.correctAnswers = 0;
        this.totalQuestions = totalQuestions;
        this.currentEquationNumber = 0;
        this.currentEquationAnswer = 0;
        this.playerAnswer = 0;
        this.currentEquationString = "";
        this.operatorSymbol = "";
    }

    // NEW: GUI mode setter
    public void setGuiMode(boolean guiMode) {
        this.guiMode = guiMode;
    }
    
    public boolean isGuiMode() {
        return guiMode;
    }
    
    // Getters
    public int getCurrentEquationAnswer() {
        return currentEquationAnswer;
    }

    public int getPlayerAnswer() {
        return playerAnswer;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCurrentEquationNumber() {
        return currentEquationNumber;
    }
    
    // NEW: GUI-compatible getters
    public String getCurrentEquationString() {
        return currentEquationString;
    }
    
    public int getOperand1() {
        return operand1;
    }
    
    public int getOperand2() {
        return operand2;
    }
    
    public String getOperatorSymbol() {
        return operatorSymbol;
    }
    
    // NEW: Get formatted equation with custom format
    public String getFormattedEquation(String format) {
        // format examples: "simple" -> "5 + 3 = ?"
        //                  "formal" -> "What is 5 + 3?"
        switch (format.toLowerCase()) {
            case "simple":
                return currentEquationString;
            case "formal":
                return "What is " + operand1 + " " + operatorSymbol + " " + operand2 + "?";
            case "parts":
                return operand1 + " " + operatorSymbol + " " + operand2;
            default:
                return currentEquationString;
        }
    }
    
    // NEW: Check if equation is ready (useful for GUI)
    public boolean hasCurrentEquation() {
        return !currentEquationString.isEmpty() && currentEquationAnswer != 0;
    }
    
    // Setters 
    public void setCurrentEquationAnswer(int currentEquationAnswer) {
        this.currentEquationAnswer = currentEquationAnswer;
    }

    public void setPlayerAnswer(int playerAnswer) {
        this.playerAnswer = playerAnswer;
    }

    public void setCorrectAnswers(int correctAnswers) {
        if (correctAnswers < 0) {
            throw new IllegalArgumentException("Correct answers cannot be negative");
        }
        if (correctAnswers > totalQuestions) {
            throw new IllegalArgumentException("Correct answers cannot exceed total questions");
        }
        this.correctAnswers = correctAnswers;
    }

    public void setTotalQuestions(int totalQuestions) {
        if (totalQuestions <= 0) {
            throw new IllegalArgumentException("Total questions must be positive");
        }
        this.totalQuestions = totalQuestions;
    }

    public void setCurrentEquationNumber(int currentEquationNumber) {
        if (currentEquationNumber < 0 || currentEquationNumber > totalQuestions) {
            throw new IllegalArgumentException("Invalid equation number");
        }
        this.currentEquationNumber = currentEquationNumber;
    }

    // Behaviors 
    
    // MODIFIED: Generate equation and store for GUI
    public void generateNewEquation() {
        if (currentEquationNumber >= totalQuestions) {
            endGame();
            return;
        }
        
        try {
            currentEquationNumber++;
            int num1 = (int) (Math.random() * 10) + 1; 
            int num2 = (int) (Math.random() * 10) + 1; 
            int operation = (int) (Math.random() * 3); 
            
            // Validate operation range
            if (operation < 0 || operation > 2) {
                operation = 0; // Default to addition
            }
            
            // Store operands for GUI access
            operand1 = num1;
            operand2 = num2;
            
            switch (operation) {
                case 0: // Addition
                    // Check for integer overflow
                    if ((long)num1 + (long)num2 > Integer.MAX_VALUE) {
                        num1 = 5; num2 = 5; // Default safe values
                    }
                    operatorSymbol = "+";
                    currentEquationAnswer = num1 + num2;
                    currentEquationString = num1 + " + " + num2 + " = ?";
                    break;
                    
                case 1: // Subtraction
                    // Ensure positive result
                    if (num1 < num2) {
                        int temp = num1;
                        num1 = num2;
                        num2 = temp;
                        operand1 = num1;
                        operand2 = num2;
                    }
                    operatorSymbol = "-";
                    currentEquationAnswer = num1 - num2;
                    currentEquationString = num1 + " - " + num2 + " = ?";
                    break;
                    
                case 2: // Multiplication
                    // Check for integer overflow
                    if ((long)num1 * (long)num2 > Integer.MAX_VALUE) {
                        num1 = 5; num2 = 5; // Default safe values
                    }
                    operatorSymbol = "×";
                    currentEquationAnswer = num1 * num2;
                    currentEquationString = num1 + " × " + num2 + " = ?";
                    break;
            }
            
            // Only print in console mode
            if (!guiMode) {
                System.out.println("\n     QUESTION " + currentEquationNumber + "/" + totalQuestions);
                System.out.println("   " + currentEquationString);
            }
            
        } catch (ArithmeticException e) {
            System.out.println("⚠️ Math error. Generating new equation...");
            currentEquationNumber--; // Don't count this attempt
            generateNewEquation(); // Try again
        } catch (Exception e) {
            System.out.println("⚠️ Error generating equation: " + e.getMessage());
            endGame();
        }
    }
    
    // Validate player's answer
    public boolean validateAnswer(int answer) {
        // Check for integer overflow/underflow
        if (answer == Integer.MIN_VALUE || answer == Integer.MAX_VALUE) {
            if (!guiMode) {
                System.out.println("⚠️ Warning: Answer value is at integer limits.");
            }
        }
        
        this.playerAnswer = answer;
        boolean isCorrect = (playerAnswer == currentEquationAnswer);
        
        if (isCorrect) {
            // Prevent counting more correct answers than total questions
            if (correctAnswers < totalQuestions) {
                correctAnswers++;
                updateScore(10);
                if (!guiMode) {
                    System.out.println("✅ Correct! +10 points");
                }
            } else {
                // Already reached max correct answers; ignore extra increments
                if (!guiMode) {
                    System.out.println("✅ Correct! (already reached max questions)");
                }
            }
        } else {
            if (!guiMode) {
                System.out.println("❌ Incorrect. The answer was: " + currentEquationAnswer);
            }
        }
        
        if (!guiMode) {
            showFeedback(isCorrect);
        }
        return isCorrect;
    }
    
    // Show feedback to player
    public void showFeedback(boolean isCorrect) {
        if (isCorrect) {
            System.out.println("🎉 Great job! Keep going!");
        } else {
            System.out.println("💪 Try the next one!");
        }
    }
    
    // NEW: Get accuracy percentage (useful for GUI progress bars)
    public int getAccuracyPercentage() {
        if (totalQuestions <= 0) return 0;
        int effectiveCorrect = Math.max(0, Math.min(correctAnswers, totalQuestions));
        return (effectiveCorrect * 100) / totalQuestions;
    }
    
    // NEW: Get progress percentage (useful for GUI progress bars)
    public int getProgressPercentage() {
        return (currentEquationNumber * 100) / totalQuestions;
    }
    
    // Calculate final score
    public void calculateScore() {
        int accuracy = (correctAnswers * 100) / totalQuestions;
        int timeBonus = 0;
        
        // Add time bonus if within time limit
        if (getTimeLimit() > 0 && !checkGameOver()) {
            timeBonus = 50;
            updateScore(timeBonus);
        }
        
        if (!guiMode) {
            System.out.println("======= GAME OVER =======");
            System.out.println("Correct Answers: " + correctAnswers + "/" + totalQuestions);
            System.out.println("Accuracy: " + accuracy + "%");
            System.out.println("Final Score: " + getCurrentScore());
            System.out.println("=========================");
        }
    }
    
    // Console mode gameplay
    public void playInteractive(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null");
        }
        
        System.out.println("\n🎮 HOW TO PLAY MATH GAME:");
        System.out.println("1. Solve each math equation");
        System.out.println("2. Type your answer as a number");
        System.out.println("3. Type 'quit' to end game early");
        System.out.println("4. You have " + getTimeLimit() + " seconds!");
        
        long startTime = System.currentTimeMillis();
        long timeout = getTimeLimit() > 0 ? getTimeLimit() * 1000L : Long.MAX_VALUE;
        int maxInvalidAttempts = 3;
        int invalidAttempts = 0;
        
        try {
            while (!checkGameOver() && (System.currentTimeMillis() - startTime) < timeout && invalidAttempts < maxInvalidAttempts) {
                generateNewEquation();
                if (isCompleted()) break;
                
                boolean validAnswer = false;
                while (!validAnswer && invalidAttempts < maxInvalidAttempts) {
                    try {
                        System.out.print("\nYour answer: ");
                        String input = scanner.nextLine().trim();
                        
                        if (input == null || input.isEmpty()) {
                            System.out.println("⚠️ Please enter a value.");
                            invalidAttempts++;
                            continue;
                        }
                        
                        if (input.equalsIgnoreCase("quit")) {
                            System.out.println("Game ended by player.");
                            endGame();
                            return;
                        }
                        
                        // Input validation
                        if (!input.matches("-?\\d+")) {
                            System.out.println("❌ Please enter a valid integer number.");
                            invalidAttempts++;
                            continue;
                        }
                        
                        // Range check for reasonable answers
                        int playerAnswer = Integer.parseInt(input);
                        if (playerAnswer < -1000 || playerAnswer > 1000) {
                            System.out.println("⚠️ Answer seems unrealistic. Check your calculation.");
                        }
                        
                        validateAnswer(playerAnswer);
                        validAnswer = true;
                        invalidAttempts = 0; // Reset invalid attempts counter
                        
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Please enter a valid number!");
                        invalidAttempts++;
                    } catch (IllegalArgumentException e) {
                        System.out.println("⚠️ Error: " + e.getMessage());
                        invalidAttempts++;
                    } catch (Exception e) {
                        System.out.println("⚠️ An unexpected error occurred: " + e.getMessage());
                        invalidAttempts++;
                        if (scanner.hasNextLine()) {
                            scanner.nextLine(); // Clear buffer
                        }
                    }
                }
                
                if (invalidAttempts >= maxInvalidAttempts) {
                    System.out.println("⚠️ Too many invalid inputs. Moving to next question.");
                    invalidAttempts = 0;
                    continue;
                }
                
                // Show progress
                System.out.println("\n╔═══════════════════════════════╗");
                System.out.println("   Current Score: " + getCurrentScore());
                System.out.println("   Correct: " + correctAnswers + "/" + currentEquationNumber);
                System.out.println("╚═══════════════════════════════╝");
                
                // Brief pause without Thread.sleep
                System.out.print("Loading next question");
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 50000; j++) {
                        // Busy wait
                    }
                    System.out.print(".");
                }
                System.out.println();
            }
            
            // Timeout check
            if (getTimeLimit() > 0 && (System.currentTimeMillis() - startTime) >= timeout) {
                System.out.println("\n⏰ Time's up!");
            }
            
        } catch (Exception e) {
            System.out.println("⚠️ An unexpected error occurred in the game: " + e.getMessage());
        } finally {
            if (!isCompleted()) {
                endGame();
            }
        }
    }
    
    // Abstract method implementations
    
    @Override
    public void initializeGame() {
        if (!guiMode) {
            System.out.println("Initializing Math Game...");
            System.out.println("You have " + (getTimeLimit() > 0 ? getTimeLimit() + " seconds" : "no time limit"));
        }
        resetGame();
    }
    
    @Override
    public void startGame() {
        if (!guiMode) {
            System.out.println("Starting Math Game!");
            System.out.println("Solve the equations as quickly as you can!");
        }
        setPaused(false);
        setRunning(true);
    }
    
    @Override
    public void pauseGame() {
        if (!isCompleted()) {
            setPaused(true);
            setRunning(false);
            if (!guiMode) {
                System.out.println("Math Game paused.");
            }
        }
    }
    
    @Override
    public void endGame() {
        setCompleted(true);
        setRunning(false);
        calculateScore();
        if (!guiMode) {
            System.out.println("Math Game ended. Final score: " + getCurrentScore());
        }
    }
    
    // Override checkGameOver for MathGame
    @Override
    public boolean checkGameOver() {
        // Consider game over only when we've progressed past the last question.
        // Using '>' allows the player to answer the final (N-th) question.
        return isCompleted() || currentEquationNumber > totalQuestions;
    }
    
    // Helper method to reset game 
    public void resetMathGame() {
        resetGame();
        correctAnswers = 0;
        currentEquationNumber = 0;
        currentEquationAnswer = 0;
        playerAnswer = 0;
        currentEquationString = "";
        operatorSymbol = "";
    }
    
    // Display math game details
    public void displayMathGameDetails() {
        displayGameDetails();
        System.out.println("Math Game Specific:");
        System.out.println("Questions: " + currentEquationNumber + "/" + totalQuestions);
        System.out.println("Correct Answers: " + correctAnswers);
        System.out.println("Current Answer: " + currentEquationAnswer);
    }
}