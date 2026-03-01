public class GameManager {
    // Singleton instance
    private static GameManager instance;
    
    // Attributes
    private Player currentPlayer;
    private Game currentGame;
    private RewardSystem rewardSystem;
    private boolean isGameRunning;
    private int totalSessionScore;
    
    // File handling managers
    private PlayerDataManager playerDataManager;
    private GameHistoryManager historyManager;
    private boolean isGUIMode = false;
    
    // Arrays for storing game scores
    private String[] gameNames;
    private int[] gameScores;
    private int gameCount;
    
    // Game session tracking
    private long sessionStartTime;
    private long currentGameStartTime;
    
    // CRITICAL FIX: Shared scanner that never gets closed
    private java.util.Scanner sharedScanner;
    
    // Private constructor for Singleton pattern
    private GameManager() {
        this.currentPlayer = null;
        this.currentGame = null;
        this.rewardSystem = null;
        this.isGameRunning = false;
        this.totalSessionScore = 0;
        this.gameNames = new String[100];
        this.gameScores = new int[100];
        this.gameCount = 0;
        this.playerDataManager = new PlayerDataManager();
        this.historyManager = new GameHistoryManager();
        this.sessionStartTime = System.currentTimeMillis();
        this.sharedScanner = new java.util.Scanner(System.in);
    }
    
    // Singleton getInstance method
    public static GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }
    
    // Getters
    public Player getCurrentPlayer() { return currentPlayer; }
    public Game getCurrentGame() { return currentGame; }
    public RewardSystem getRewardSystem() { return rewardSystem; }
    public boolean isGameRunning() { return isGameRunning; }
    public int getTotalSessionScore() { return totalSessionScore; }
    public int getGameCount() { return gameCount; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public GameHistoryManager getHistoryManager() { return historyManager; }
    public java.util.Scanner getSharedScanner() { return sharedScanner; }
    
    // Setters with validation
    public void setCurrentPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        this.currentPlayer = player;
        this.rewardSystem = new RewardSystem(player);
        System.out.println("Player set: " + player.getUserName());
        
        // Auto-save player when set
        playerDataManager.savePlayer(player);
    }
    
    public void setCurrentGame(Game game) {
        this.currentGame = game;
    }
    
    public void setGameRunning(boolean isGameRunning) {
        this.isGameRunning = isGameRunning;
    }
    
   
    public Player createOrLoadPlayer(String username, boolean loadIfExists) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        
         Player player = null;
        
        // Try to load existing player
        if (loadIfExists) {
            player = playerDataManager.loadPlayer(username);
            if (player != null) {
                System.out.println("✅ Welcome back, " + username + "!");
                System.out.println("📊 Level: " + player.getLevel() + " | Coins: " + player.getCoins());
            }
        }
        
        // Create new player if not found
        if (player == null) {
            player = new Player();
            player.setUserName(username);
            playerDataManager.savePlayer(player);
            System.out.println(" New player created: " + username);
        }
        
        setCurrentPlayer(player);
        return player;
    }
    
    /**
     * Simplified create player (always creates new)
     */
    public void createPlayer(String username) {
        createOrLoadPlayer(username, false);
    }
    
    // Store a game score
    private void storeGameScore(String gameName, int score) {
        if (gameCount < gameNames.length) {
            gameNames[gameCount] = gameName;
            gameScores[gameCount] = score;
            gameCount++;
            totalSessionScore += score;
        } else {
            System.out.println("Cannot store more game scores. Array is full.");
        }
    }
    
    // Get score for a specific game
    public int getGameScore(String gameName) {
        for (int i = 0; i < gameCount; i++) {
            if (gameNames[i].equalsIgnoreCase(gameName)) {
                return gameScores[i];
            }
        }
        return 0;
    }
    
    // Get all game scores as array
    public String[] getAllGameScores() {
        String[] scores = new String[gameCount];
        for (int i = 0; i < gameCount; i++) {
            scores[i] = gameNames[i] + ": " + gameScores[i] + " points";
        }
        return scores;
    }
    
    // Start a specific game with interactive gameplay
    public void startGame(String gameType) {
        if (currentPlayer == null) {
            throw new IllegalStateException("No player is set. Please set a player first.");
        }
        
        if (isGameRunning) {
            endGame();
        }
        
        System.out.println("\n=== STARTING GAME: " + gameType.toUpperCase() + " ===");
        
        // Record game start time
        currentGameStartTime = System.currentTimeMillis();
        
        // Create appropriate game
        switch (gameType.toLowerCase()) {
            case "math":
                currentGame = new Mathgame("Math Challenge", 120);
                ((Mathgame)currentGame).setGuiMode(isGUIMode);
                break;
            case "memory":
                currentGame = new MemoryGame("Memory Challenge", 180);
                ((MemoryGame)currentGame).setGuiMode(isGUIMode);
                break;
            case "logic":
                currentGame = new Logicgame("Logic Challenge", 300);
                ((Logicgame)currentGame).setGuiMode(isGUIMode);
                break;
            default:
                throw new IllegalArgumentException("Unknown game type: " + gameType + 
                    ". Valid options: math, memory, logic");
        }
        
        isGameRunning = true;
        currentGame.initializeGame();
        currentGame.startGame();
        
        // CRITICAL CHANGE: Only call playInteractive in console mode
        if (!isGUIMode) {
            System.out.println("\n🎮 GAME STARTED! 🎮");
            System.out.println("Follow the instructions to play. Type 'quit' to exit the game.\n");
            
            // Start interactive gameplay with shared scanner
            switch (gameType.toLowerCase()) {
                case "math":
                    ((Mathgame)currentGame).playInteractive(sharedScanner);
                    break;
                case "memory":
                    ((MemoryGame)currentGame).playInteractive(sharedScanner);
                    break;
                case "logic":
                    ((Logicgame)currentGame).playInteractive(sharedScanner);
                    break;
            }
            
            endGame();
        } else {
            // GUI mode: Don't call playInteractive()
            // GUI will handle user input through its own event handlers
            System.out.println("✅ Game initialized for GUI mode");
        }
    }
    
    // End the current game with full data recording
    public void endGame() {
        if (currentGame == null) {
            System.out.println("No game is currently running.");
            return;
        }
        
        System.out.println("\n=== ENDING GAME ===");
        
        if (isGameRunning) {
            currentGame.endGame();
            
            // Calculate game duration
            long duration = (System.currentTimeMillis() - currentGameStartTime) / 1000;
            
            // Get final score and game info
            int finalScore = currentGame.getCurrentScore();
            String gameName = currentGame.getGameName();
            String gameType = getGameTypeFromName(gameName);
            
            // Check if new high score
            int previousHighScore = currentPlayer.getHighScore(gameType);
            boolean isNewHighScore = finalScore > previousHighScore;
            
            // Update player's high score
            currentPlayer.updateStats(finalScore, gameType);
            
            // Calculate rewards
            if (rewardSystem != null) {
                rewardSystem.calculateGameReward(finalScore, gameType);
            }
            
            // Record game in history
            GameRecord record = new GameRecord( currentPlayer.getUserName(), gameType, finalScore, System.currentTimeMillis(),  duration,
                currentPlayer.getLevel(),
                isNewHighScore,
                finalScore / 5, // coins earned
                finalScore / 10 // xp earned
            );
            
            // Add game-specific data
            addGameSpecificData(record, gameType);
            
            // Save to history
            historyManager.recordGame(record);
            
            // Store in session
            storeGameScore(gameName, finalScore);
            
            // Save player data
            currentPlayer.saveToFile();
            
            System.out.println("Final Score: " + finalScore);
            if (isNewHighScore) {
                System.out.println(" NEW HIGH SCORE! ");
            }
        }
        
        currentGame = null;
        isGameRunning = false;
        System.out.println("Game ended.\n");
    }
    
    /**
     * Add game-specific statistics to record
     */
    private void addGameSpecificData(GameRecord record, String gameType) {
        GameSpecificData data = record.getSpecificData();
        
        switch (gameType.toLowerCase()) {
            case "math":
                Mathgame mathGame = (Mathgame) currentGame;
                 data.setMathData( mathGame.getCorrectAnswers(), mathGame.getTotalQuestions()
                );
                break;
                
            case "memory":
                MemoryGame memoryGame = (MemoryGame) currentGame;
                data.setMemoryData(
                    memoryGame.getMatchedPairs(),
                    memoryGame.getAttempts()
                );
                break;
                
            case "logic":
                Logicgame logicGame = (Logicgame) currentGame;
                data.setLogicData(
                    logicGame.getPuzzlesSolved(),
                    3 - logicGame.getHintsLeft()
                );
                break;
                
            // AB Defender case has been removed
        }
    }
    
    // Switch to a different game
    public void switchToGame(String gameType) {
        System.out.println("\n=== SWITCHING GAMES ===");
        System.out.println("Switching from " + 
                          (currentGame != null ? currentGame.getGameName() : "no game") + 
                          " to " + gameType);
        
        endGame();
        startGame(gameType);
    }
    
    // Update player's score during gameplay
    public void updatePlayerScore(int points) {
        if (!isGameRunning || currentGame == null) {
            throw new IllegalStateException("Cannot update score - no game is running");
        }
        
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        
        currentGame.updateScore(points);
        System.out.println("Score updated: +" + points + " points");
        System.out.println("Current Score: " + currentGame.getCurrentScore());
    }
    
    // Show main menu
    public void showMainMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("1. Start New Game");
        System.out.println("2. View Player Profile");
        System.out.println("3. View Game Selection");
        System.out.println("4. View High Scores");
        System.out.println("5. View Session Scores");
        System.out.println("6. View Game History");
        System.out.println("7. Save Game Data");
        System.out.println("8. Load Player");
        System.out.println("9. Exit");
        System.out.println("=================\n");
        
        if (currentPlayer != null) {
            System.out.println("Current Player: " + currentPlayer.getUserName());
            System.out.println("Level: " + currentPlayer.getLevel() + 
                             " | Coins: " + currentPlayer.getCoins());
        }
    }
    
    // Show game selection information
    public void showGameSelectionInfo() {
        System.out.println("\n=== GAME SELECTION ===");
        System.out.println("Available Games:");
        System.out.println("1. Math Game - Solve equations quickly!");
        System.out.println("2. Memory Game - Find matching pairs!");
        System.out.println("3. Logic Game - Solve challenging puzzles!");
        System.out.println("\nSelect a game by entering its name or number.");
        
        if (currentPlayer != null) {
            System.out.println("\nYour High Scores:");
            System.out.println(" Math Game: " + currentPlayer.getMathHighScore());
            System.out.println(" Memory Game: " + currentPlayer.getMemoryHighScore());
            System.out.println(" Logic Game: " + currentPlayer.getLogicGameHighScore());
        }
    }
    
    // Show session scores
    public void showSessionScores() {
        System.out.println("\n=== SESSION SCORES ===");
        
        if (gameCount == 0) {
            System.out.println("No games played in this session.");
        } else {
            System.out.println("Games played in this session: " + gameCount);
            for (int i = 0; i < gameCount; i++) {
                System.out.println((i + 1) + ". " + gameNames[i] + ": " + 
                                 gameScores[i] + " points");
            }
            System.out.println("Total Session Score: " + totalSessionScore);
            
            // Session duration
            long sessionDuration = (System.currentTimeMillis() - sessionStartTime) / 1000;
            System.out.println("Session Duration: " + 
                (sessionDuration / 60) + " minutes");
        }
        System.out.println("=====================\n");
    }
    
    /**
     * Show complete game history for current player
     */
    public void showGameHistory() {
        if (currentPlayer == null) {
            System.out.println("No player logged in!");
            return;
        }
        
        historyManager.displayPlayerHistory(currentPlayer.getUserName());
    }
    
    /**
     * Show leaderboard
     */
    public void showLeaderboard(String gameType) {
        historyManager.displayLeaderboard(gameType, 10);
    }
    
    /**
     * Export player data and history
     */
    public void exportPlayerData() {
        if (currentPlayer == null) {
            System.out.println("No player to export!");
            return;
        }
        
        String filename = currentPlayer.getUserName() + "_history.txt";
        historyManager.exportHistoryToText(currentPlayer.getUserName(), filename);
    }
    
    // Pause current game
    public void pauseGame() {
        if (!isGameRunning || currentGame == null) {
            System.out.println("No game is running to pause.");
            return;
        }
        
        currentGame.pauseGame();
        System.out.println("Game paused.");
    }
    
    // Resume paused game
    public void resumeGame() {
        if (currentGame == null) {
            System.out.println("No game to resume.");
            return;
        }
        
        if (!currentGame.isPaused()) {
            System.out.println("Game is not paused.");
            return;
        }
        
        System.out.println("Resuming game...");
        currentGame.startGame();
    }
    
    // Reset game manager for new session
    public void resetSession() {
        endGame();
        
        // Clear all arrays
        for (int i = 0; i < gameCount; i++) {
            gameNames[i] = null;
            gameScores[i] = 0;
        }
        gameCount = 0;
        totalSessionScore = 0;
        sessionStartTime = System.currentTimeMillis();
        
        System.out.println("Session reset. All game scores cleared.");
    }
    
    // Display game manager status
    public void displayStatus() {
        System.out.println("\n=== GAME MANAGER STATUS ===");
        System.out.println("Game Running: " + (isGameRunning ? "Yes" : "No"));
        System.out.println("Current Player: " + 
                          (currentPlayer != null ? currentPlayer.getUserName() : "None"));
        System.out.println("Current Game: " + 
                          (currentGame != null ? currentGame.getGameName() : "None"));
        System.out.println("Games Played This Session: " + gameCount);
        System.out.println("Total Session Score: " + totalSessionScore);
        System.out.println("Total Games in History: " + 
                          historyManager.getTotalGamesPlayed());
        System.out.println("===========================\n");
    }
    
    // Display data statistics.
    public void showDataStatistics() {
        System.out.println("\n=== DATA MANAGEMENT ===");
        playerDataManager.displayDataStatistics();
        System.out.println("======================\n");
    }
    
    // Helper method to convert game name to type
    private String getGameTypeFromName(String gameName) {
        if (gameName.toLowerCase().contains("math")) return "math";
        if (gameName.toLowerCase().contains("memory")) return "memory";
        if (gameName.toLowerCase().contains("logic")) return "logic";
        return "unknown";
    }
    
    // Clean shutdown - close the scanner when application exits
    public void shutdown() {
        if (sharedScanner != null) {
            sharedScanner.close();
        }
    }
    
    // Prevent cloning for Singleton pattern
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Singleton cannot be cloned");
    }
    
    /**
     * NEW: Set GUI mode - prevents console I/O blocking
     * CRITICAL: Call this BEFORE starting any game from GUI
     * @param guiMode true for GUI, false for console
     */
    public void setGUIMode(boolean guiMode) {
        this.isGUIMode = guiMode;
        System.out.println("🖥️ Game Manager mode: " + (guiMode ? "GUI" : "Console"));
    }
    
    /**
     * NEW: Get current GUI mode status
     */
    public boolean isGUIMode() {
        return isGUIMode;
    }
    
    @SuppressWarnings("unchecked")
    public <T extends Game> T getCurrentGameAs(Class<T> gameClass) {
        if (currentGame == null) {
            return null;
        }
        if (gameClass.isInstance(currentGame)) {
            return (T) currentGame;
        }
        throw new ClassCastException("Current game is not of type " + gameClass.getSimpleName());
    }
}
