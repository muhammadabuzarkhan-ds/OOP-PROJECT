public abstract class Game {
    // Attributes
    private String gameName;
    private int currentScore;
    private int timeLimit;
    private boolean isCompleted;
    private boolean isPaused;
    protected boolean isRunning;  
    
    // Constants for validation
    private static final int MAX_SCORE = 1000000;
    private static final int MAX_TIME_LIMIT = 86400; 
    
    // Constructor
    public Game(String gameName, int timeLimit) {
        try {
            setGameName(gameName);
            setTimeLimit(timeLimit);
            this.currentScore = 0;
            this.isCompleted = false;
            this.isPaused = false;
            this.isRunning = false;
        } catch (Exception e) {
            System.err.println(" Error initializing Game: " + e.getMessage());
            // Set safe defaults
            this.gameName = "Unnamed Game";
            this.timeLimit = 0;
            this.currentScore = 0;
            this.isCompleted = false;
            this.isPaused = false;
            this.isRunning = false;
        }
    }
    
    // Getters with null safety
    public String getGameName() { 
        return gameName != null ? gameName : "Unknown Game"; 
    }
    
    public int getCurrentScore() { 
        return currentScore; 
    }
    
    public int getTimeLimit() { 
        return timeLimit; 
    }
    
    public boolean isCompleted() { 
        return isCompleted; 
    }
    
    public boolean isPaused() { 
        return isPaused; 
    }
    
    public boolean isRunning() { 
        return isRunning; 
    }
    
    // Setters with comprehensive validation
    public void setGameName(String gameName) {
        try {
            if (gameName == null) {
                throw new IllegalArgumentException("Game name cannot be null");
            }
            String trimmed = gameName.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Game name cannot be empty");
            }
            if (trimmed.length() > 100) {
                System.err.println(" Game name too long, truncating to 100 characters");
                trimmed = trimmed.substring(0, 100);
            }
            this.gameName = trimmed;
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". Using default name.");
            this.gameName = "Game";
        } catch (Exception e) {
            System.err.println(" Unexpected error setting game name: " + e.getMessage());
            this.gameName = "Game";
        }
    }
    
    public void setCurrentScore(int currentScore) {
        try {
            if (currentScore < 0) {
                throw new IllegalArgumentException("Score cannot be negative");
            }
            if (currentScore > MAX_SCORE) {
                System.err.println(" Score exceeds maximum, setting to " + MAX_SCORE);
                this.currentScore = MAX_SCORE;
            } else {
                this.currentScore = currentScore;
            }
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". Score set to 0.");
            this.currentScore = 0;
        } catch (Exception e) {
            System.err.println(" Unexpected error setting score: " + e.getMessage());
            this.currentScore = 0;
        }
    }
    
    public void setTimeLimit(int timeLimit) {
        try {
            if (timeLimit < 0) {
                throw new IllegalArgumentException("Time limit cannot be negative");
            }
            if (timeLimit > MAX_TIME_LIMIT) {
                System.err.println(" Time limit too high, setting to " + MAX_TIME_LIMIT);
                this.timeLimit = MAX_TIME_LIMIT;
            } else {
                this.timeLimit = timeLimit;
            }
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". Time limit set to 0.");
            this.timeLimit = 0;
        } catch (Exception e) {
            System.err.println(" Unexpected error setting time limit: " + e.getMessage());
            this.timeLimit = 0;
        }
    }
    
    public void setCompleted(boolean isCompleted) {
        try {
            this.isCompleted = isCompleted;
        } catch (Exception e) {
            System.err.println(" Error setting completion status: " + e.getMessage());
        }
    }
    
    public void setPaused(boolean isPaused) {
        try {
            this.isPaused = isPaused;
        } catch (Exception e) {
            System.err.println(" Error setting pause status: " + e.getMessage());
        }
    }
    
    public void setRunning(boolean isRunning) {
        try {
            this.isRunning = isRunning;
        } catch (Exception e) {
            System.err.println(" Error setting running status: " + e.getMessage());
        }
    }
    
    // BEHAVIORS with exception handling
    
    public void updateScore(int points) {
        try {
            if (points < 0) {
                throw new IllegalArgumentException("Points to add cannot be negative");
            }
            
            // Check for overflow
            if (currentScore > MAX_SCORE - points) {
                System.err.println(" Score would overflow, setting to maximum");
                this.currentScore = MAX_SCORE;
            } else {
                this.currentScore += points;
            }
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Error updating score: " + e.getMessage());
        }
    }
    
    public boolean checkGameOver() {
        try {
            return isCompleted || (timeLimit > 0 && checkTimeExpired());
        } catch (Exception e) {
            System.err.println(" Error checking game over: " + e.getMessage());
            return false;
        }
    }
    
    // Abstract methods that must be implemented by child classes
    public abstract void initializeGame();
    public abstract void startGame();
    public abstract void pauseGame();
    public abstract void endGame();
    
    // Display game details with exception handling
    public void displayGameDetails() {
        try {
            System.out.println("=== GAME DETAILS ===");
            System.out.println("Game Name: " + (gameName != null ? gameName : "Unknown"));
            System.out.println("Current Score: " + currentScore);
            System.out.println("Time Limit: " + (timeLimit > 0 ? timeLimit + " seconds" : "No time limit"));
            System.out.println("Status: " + (isCompleted ? "Completed" : isPaused ? "Paused" : "In Progress"));
            System.out.println();
        } catch (Exception e) {
            System.err.println(" Error displaying game details: " + e.getMessage());
        }
    }
    
    // Placeholder for time checking with exception handling
    private boolean checkTimeExpired() {
        try {
            // This would be implemented with actual timer in real game
            return false;
        } catch (Exception e) {
            System.err.println(" Error checking time: " + e.getMessage());
            return false;
        }
    }
    
    // Common utility methods with exception handling
    public void resetGame() {
        try {
            this.currentScore = 0;
            this.isCompleted = false;
            this.isPaused = false;
            this.isRunning = false;
        } catch (Exception e) {
            System.err.println(" Error resetting game: " + e.getMessage());
        }
    }
    
    public void awardBonusPoints(int bonus) {
        try {
            if (bonus < 0) {
                throw new IllegalArgumentException("Bonus points cannot be negative");
            }
            if (bonus > MAX_SCORE) {
                System.err.println(" Bonus too large, capping at " + MAX_SCORE);
                bonus = MAX_SCORE;
            }
            updateScore(bonus);
            System.out.println(" Bonus awarded: +" + bonus + " points!");
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Error awarding bonus: " + e.getMessage());
        }
    }
    
    public boolean isHighScore(int threshold) {
        try {
            if (threshold < 0) {
                throw new IllegalArgumentException("Threshold cannot be negative");
            }
            return currentScore >= threshold;
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println(" Error checking high score: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public String toString() {
        try {
            return (gameName != null ? gameName : "Unknown Game") + 
                   " | Score: " + currentScore + 
                   " | Status: " + (isCompleted ? "Completed" : isPaused ? "Paused" : isRunning ? "Active" : "Not Started");
        } catch (Exception e) {
            System.err.println(" Error in toString: " + e.getMessage());
            return "Game [Error displaying details]";
        }
    }
}