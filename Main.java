
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static GameManager gameManager;
    private static Scanner scanner;
    
    // ANSI color codes for better visual experience
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String PURPLE = "\u001B[35m";
    private static final String RED = "\u001B[31m";
    private static final String BOLD = "\u001B[1m";
    
    public static void main(String[] args) {
        try {
            // Initialize system quietly
            initializeSystemQuietly();
            
            // Clear screen (works on most terminals)
            clearScreen();
            
            // Show welcome banner
            displayWelcomeBanner();
            
            // Login/Create player
            handlePlayerLogin();
            
            // Main game loop
            boolean running = true;
            while (running) {
                try {
                    clearScreen();
                    showMainMenuEnhanced();
                    
                    System.out.print(CYAN + "\n Enter your choice (1-9): " + RESET);
                    
                    if (!scanner.hasNextLine()) {
                        handleScannerError();
                        continue;
                    }
                    
                    String choice = scanner.nextLine().trim();
                    
                    switch (choice) {
                        case "1": // Start New Game
                            handleGameSelection();
                            break;
                            
                        case "2": // View Player Profile
                            handlePlayerProfile();
                            break;
                            
                        case "3": // View Game Selection
                            showGameSelectionEnhanced();
                            break;
                            
                        case "4": // View High Scores
                            handleHighScores();
                            break;
                            
                        case "5": // View Session Scores
                            showSessionScoresEnhanced();
                            break;
                            
                        case "6": // View Game History
                            handleGameHistory();
                            break;
                            
                        case "7": // Save Game Data
                            handleSaveData();
                            break;
                            
                        case "8": // Load Player
                            handleLoadPlayer();
                            break;
                            
                        case "9": // Exit
                            running = handleExit();
                            break;
                            
                        default:
                            System.out.println(RED + "\n❌ Invalid choice. Please enter a number 1-9." + RESET);
                            pauseForUser();
                    }
                    
                    if (running && !choice.equals("9")) {
                        pauseForUser();
                    }
                    
                } catch (NoSuchElementException e) {
                    System.err.println(RED + "\n Input stream closed unexpectedly" + RESET);
                    handleScannerError();
                } catch (IllegalStateException e) {
                    System.err.println(RED + "\n Scanner in invalid state" + RESET);
                    handleScannerError();
                } catch (Exception e) {
                    System.err.println(RED + "\n Unexpected error: " + e.getMessage() + RESET);
                    pauseForUser();
                }
            }
            
            // Proper shutdown
            gameManager.shutdown();
            clearScreen();
            displayExitBanner();
            
        } catch (Exception e) {
            System.err.println(RED + "\n Fatal error: " + e.getMessage() + RESET);
            e.printStackTrace();
        }
    }
    
    /**
     * Initialize system with minimal output
     */
    private static void initializeSystemQuietly() {
        // Redirect system messages temporarily
        java.io.PrintStream originalErr = System.err;
        java.io.ByteArrayOutputStream suppressOutput = new java.io.ByteArrayOutputStream();
        System.setErr(new java.io.PrintStream(suppressOutput));
        
        try {
            gameManager = GameManager.getInstance();
            scanner = gameManager.getSharedScanner();
        } finally {
            // Restore error stream
            System.setErr(originalErr);
        }
    }
    
    /**
     * Clear screen for better UX
     */
    private static void clearScreen() {
        try {
            // Works on most terminals
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } catch (Exception e) {
            // Fallback: print several newlines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    /**
     * Pause and wait for user to press Enter
     */
    private static void pauseForUser() {
        System.out.print(YELLOW + "\n Press Enter to continue..." + RESET);
        try {
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        } catch (Exception e) {
            // Ignore
        }
    }
    
    /**
     * Enhanced welcome banner
     */
    private static void displayWelcomeBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                                                       ║");
        System.out.println("║             SynABrain GAME SYSTEM                 ║");
        System.out.println("║                                                       ║");
        System.out.println("║      Train Your Brain Through Fun Games!             ║");
        System.out.println("║                                                       ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println(RESET);
        
        System.out.println(GREEN + "   🧮 Math Challenge    🧠 Memory Master" + RESET);
        System.out.println(GREEN + "   🧩 Logic Puzzles" + RESET);
        System.out.println();
    }
    
    /**
     * Enhanced exit banner
     */
    private static void displayExitBanner() {
        System.out.println(PURPLE + BOLD);
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                                                       ║");
        System.out.println("║                THANK YOU FOR PLAYING!                 ║");
        System.out.println("║                                                       ║");
        System.out.println("║           Your progress has been saved                ║");
        System.out.println("║              See you next time!                       ║");
        System.out.println("║                                                       ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }
    
    /**
     * Handle scanner errors gracefully
     */
    private static void handleScannerError() {
        System.out.println(YELLOW + "\n Input error detected. Attempting to recover..." + RESET);
        
        try {
            if (gameManager != null) {
                scanner = gameManager.getSharedScanner();
                System.out.println(GREEN + " Scanner recovered successfully!" + RESET);
            } else {
                System.out.println(RED + " Cannot recover scanner. Exiting..." + RESET);
                System.exit(1);
            }
        } catch (Exception e) {
            System.err.println(RED + " Failed to recover scanner: " + e.getMessage() + RESET);
            System.exit(1);
        }
    }
    
    /**
     * Enhanced player login
     */
    private static void handlePlayerLogin() {
        System.out.println(CYAN + BOLD + "\n╔═══ 🎮 PLAYER LOGIN ═══╗" + RESET);
        System.out.println();
        
        // Show existing players in a cleaner format
        List<String> savedPlayers = Player.getAllSavedPlayers();
        if (!savedPlayers.isEmpty()) {
            System.out.println(GREEN + " Existing Players:" + RESET);
            for (int i = 0; i < Math.min(savedPlayers.size(), 5); i++) {
                System.out.println(YELLOW + "   " + (i + 1) + ". " + savedPlayers.get(i) + RESET);
            }
            if (savedPlayers.size() > 5) {
                System.out.println(YELLOW + "   ... and " + (savedPlayers.size() - 5) + " more" + RESET);
            }
            System.out.println();
        }
        
        System.out.println(BLUE + " Tips:" + RESET);
        System.out.println("   • Enter an existing name to continue your progress");
        System.out.println("   • Enter a new name to create a fresh account");
        System.out.println();
        
        System.out.print(CYAN + " Enter username: " + RESET);
        
        try {
            if (!scanner.hasNextLine()) {
                handleScannerError();
                return;
            }
            
            String username = scanner.nextLine().trim();
            
            if (username.isEmpty()) {
                System.out.println(YELLOW + "\n Invalid username. Using default 'Player'" + RESET);
                username = "Player";
            }
            
            System.out.println(YELLOW + "\n Loading player data..." + RESET);
            
            // Suppress file handling messages during load
            java.io.PrintStream originalOut = System.out;
            java.io.ByteArrayOutputStream suppressOutput = new java.io.ByteArrayOutputStream();
            System.setOut(new java.io.PrintStream(suppressOutput));
            
            try {
                gameManager.createOrLoadPlayer(username, true);
            } finally {
                System.setOut(originalOut);
            }
            
            // Show success message
            Player currentPlayer = gameManager.getCurrentPlayer();
            if (currentPlayer != null) {
                boolean isNewPlayer = currentPlayer.getLevel() == 1 && currentPlayer.getXp() == 0;
                
                if (isNewPlayer) {
                    System.out.println(GREEN + "\n Welcome to SynABrain, " + username + "!" + RESET);
                    System.out.println(CYAN + "   Your adventure begins now! " + RESET);
                } else {
                    System.out.println(GREEN + "\n Welcome back, " + username + "!" + RESET);
                    System.out.println(CYAN + "    Level: " + YELLOW + currentPlayer.getLevel() +   CYAN + " |  Coins: " + YELLOW + currentPlayer.getCoins() + RESET);
                }
            }
            
            System.out.println();
            pauseForUser();
            
        } catch (NoSuchElementException e) {
            System.err.println(RED + "\n Input error during login" + RESET);
            handleScannerError();
        }
    }
    
    /**
     * Enhanced main menu
     */
    private static void showMainMenuEnhanced() {
        Player currentPlayer = gameManager.getCurrentPlayer();
        
        System.out.println(CYAN + BOLD);
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                    MAIN MENU                      ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println(RESET);
        
        if (currentPlayer != null) {
            System.out.println(GREEN + " Player: " + BOLD + currentPlayer.getUserName() + RESET);
            System.out.println(YELLOW + " Level: " + currentPlayer.getLevel() +  " |  Coins: " + currentPlayer.getCoins() +  " |  XP: " + currentPlayer.getXp() + "/" + (currentPlayer.getLevel() * 100) + RESET);
            System.out.println();
        }
        
        System.out.println(CYAN + " ACTIONS:" + RESET);
        System.out.println(GREEN + "   1. " + RESET + " Start New Game");
        System.out.println(GREEN + "   2. " + RESET + " View Player Profile");
        System.out.println(GREEN + "   3. " + RESET + " View Game Selection");
        System.out.println(GREEN + "   4. " + RESET + " View High Scores");
        System.out.println(GREEN + "   5. " + RESET + " View Session Scores");
        System.out.println();
        
        System.out.println(BLUE + " DATA MANAGEMENT:" + RESET);
        System.out.println(GREEN + "   6. " + RESET + " View Game History");
        System.out.println(GREEN + "   7. " + RESET + " Save Game Data");
        System.out.println(GREEN + "   8. " + RESET + " Load Different Player");
        System.out.println();
        
        System.out.println(RED + "   9. " + RESET + " Exit Game");
        System.out.println();
    }
    
    /**
     * Enhanced game selection
     */
    private static void showGameSelectionEnhanced() {
        clearScreen();
        System.out.println(PURPLE + BOLD);
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                  GAME SELECTION                   ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println(RESET);
        
        Player currentPlayer = gameManager.getCurrentPlayer();
        
        System.out.println(GREEN + "\n Available Games:\n" + RESET);
        
        System.out.println(CYAN + "1.  MATH CHALLENGE" + RESET);
        System.out.println("   Quick mental math problems");
        System.out.println("   • Improves calculation speed");
        System.out.println("   • 10 questions per game");
        if (currentPlayer != null) {
            System.out.println(YELLOW + "    Your High Score: " + currentPlayer.getMathHighScore() + RESET);
        }
        System.out.println();
        
        System.out.println(CYAN + "2. MEMORY MASTER" + RESET);
        System.out.println("   Find matching pairs of cards");
        System.out.println("   • Enhances memory & focus");
        System.out.println("   • 4x4 grid (8 pairs)");
        if (currentPlayer != null) {
            System.out.println(YELLOW + "    Your High Score: " + currentPlayer.getMemoryHighScore() + RESET);
        }
        System.out.println();
        
        System.out.println(CYAN + "3.  LOGIC PUZZLES" + RESET);
        System.out.println("   Solve challenging riddles");
        System.out.println("   • Develops critical thinking");
        System.out.println("   • 5 puzzles with hints");
        if (currentPlayer != null) {
            System.out.println(YELLOW + "    Your High Score: " + currentPlayer.getLogicGameHighScore() + RESET);
        }
        System.out.println();
    }
    
    /**
     * Handle game selection with enhanced UI
     */
    private static void handleGameSelection() {
        try {
            showGameSelectionEnhanced();
            
            System.out.print(CYAN + "\n Enter game choice (math/memory/logic): " + RESET);
            
            if (!scanner.hasNextLine()) {
                handleScannerError();
                return;
            }
            
            String gameChoice = scanner.nextLine().toLowerCase().trim();
            
            if (gameChoice.isEmpty()) {
                System.out.println(RED + "\n No game selected." + RESET);
                return;
            }
            
            System.out.println(YELLOW + "\n Starting " + gameChoice + "..." + RESET);
            
            try {
                gameManager.startGame(gameChoice);
            } catch (Exception e) {
                System.out.println(RED + "\n Error: " + e.getMessage() + RESET);
                System.out.println(CYAN + "Valid options: math, memory, logic" + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error in game selection: " + e.getMessage() + RESET);
        }
    }
    
    /**
     * Enhanced session scores display
     */
    private static void showSessionScoresEnhanced() {
        clearScreen();
        System.out.println(BLUE + BOLD);
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║               SESSION SCORES                      ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println(RESET);
        
        if (gameManager.getGameCount() == 0) {
            System.out.println(YELLOW + "\n No games played in this session yet!" + RESET);
            System.out.println(CYAN + "   Start playing to see your scores here.\n" + RESET);
        } else {
            System.out.println(GREEN + "\n🎮 Games played this session: " + gameManager.getGameCount() + RESET);
            System.out.println();
            
            String[] scores = gameManager.getAllGameScores();
            for (int i = 0; i < scores.length; i++) {
                System.out.println(YELLOW + "   " + (i + 1) + ". " + scores[i] + RESET);
            }
            
            System.out.println();
            System.out.println(CYAN + " Total Session Score: " + BOLD + 
                             gameManager.getTotalSessionScore() + RESET);
        }
        System.out.println();
    }
    
    /**
     * Enhanced player profile
     */
    private static void handlePlayerProfile() {
        try {
            clearScreen();
            if (gameManager.getCurrentPlayer() != null) {
                Player player = gameManager.getCurrentPlayer();
                
                System.out.println(PURPLE + BOLD);
                System.out.println("╔═══════════════════════════════════════════════════════╗");
                System.out.println("║               PLAYER PROFILE                      ║");
                System.out.println("╚═══════════════════════════════════════════════════════╝");
                System.out.println(RESET);
                
                System.out.println(CYAN + "\n Username: " + BOLD + player.getUserName() + RESET);
                System.out.println(GREEN + " Level: " + YELLOW + player.getLevel() + RESET);
                
                // XP Progress Bar
                int xpProgress = (int)((player.getXp() * 100.0) / (player.getLevel() * 100));
                System.out.print(GREEN + " XP: " + YELLOW + player.getXp() + "/" + (player.getLevel() * 100) + RESET);
                System.out.println(CYAN + " [" + getProgressBar(xpProgress, 20) + "] " + xpProgress + "%" + RESET);
                
                System.out.println(GREEN + " Coins: " + YELLOW + player.getCoins() + RESET);
                System.out.println();
                
                System.out.println(BLUE + " HIGH SCORES:" + RESET);
                System.out.println(YELLOW + "    Math Game: " + player.getMathHighScore() + RESET);
                System.out.println(YELLOW + "    Memory Game: " + player.getMemoryHighScore() + RESET);
                System.out.println(YELLOW + "    Logic Game: " + player.getLogicGameHighScore() + RESET);
                System.out.println();
                
                List<String> achievements = player.getUnlockedAchievements();
                if (!achievements.isEmpty()) {
                    System.out.println(GREEN + " ACHIEVEMENTS (" + achievements.size() + "):" + RESET);
                    for (int i = 0; i < Math.min(achievements.size(), 5); i++) {
                        System.out.println(CYAN + "   ✓ " + achievements.get(i) + RESET);
                    }
                    if (achievements.size() > 5) {
                        System.out.println(YELLOW + "   ... and " + (achievements.size() - 5) + " more" + RESET);
                    }
                } else {
                    System.out.println(YELLOW + " No achievements yet - keep playing!" + RESET);
                }
                System.out.println();
                
                System.out.println(BLUE + " AUTO-SAVE: " + 
                                 (player.isAutoSaveEnabled() ? GREEN + "Enabled ✓" : RED + "Disabled ✗") + RESET);
                System.out.println();
            } else {
                System.out.println(RED + "\n No player created yet!" + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error displaying profile: " + e.getMessage() + RESET);
        }
    }
    
    /**
     * Create a progress bar string
     */
    private static String getProgressBar(int percentage, int length) {
        int filled = (percentage * length) / 100;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < length; i++) {
            if (i < filled) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        return bar.toString();
    }
    
    private static void handleHighScores() {
        try {
            clearScreen();
            if (gameManager.getCurrentPlayer() != null) {
                Player player = gameManager.getCurrentPlayer();
                
                System.out.println(YELLOW + BOLD);
                System.out.println("╔═══════════════════════════════════════════════════════╗");
                System.out.println("║                YOUR HIGH SCORES                   ║");
                System.out.println("╚═══════════════════════════════════════════════════════╝");
                System.out.println(RESET);
                
                System.out.println(CYAN + "\n Math Game: " + YELLOW + player.getMathHighScore() + RESET);
                System.out.println(CYAN + " Memory Game: " + YELLOW + player.getMemoryHighScore() + RESET);
                System.out.println(CYAN + " Logic Game: " + YELLOW + player.getLogicGameHighScore() + RESET);
                System.out.println();
                
                System.out.print(GREEN + "\n View leaderboards? (y/n): " + RESET);
                
                if (scanner.hasNextLine()) {
                    String choice = scanner.nextLine().trim().toLowerCase();
                    if (choice.equals("y") || choice.equals("yes")) {
                        handleLeaderboards();
                    }
                }
            } else {
                System.out.println(RED + "\n No player logged in!" + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error displaying high scores: " + e.getMessage() + RESET);
        }
    }
    
    private static void handleLeaderboards() {
        try {
            clearScreen();
            System.out.println(YELLOW + BOLD);
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║                  LEADERBOARDS                     ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println(RESET);
            
            System.out.println(GREEN + "\n1. " + RESET + " Math Game");
            System.out.println(GREEN + "2. " + RESET + " Memory Game");
            System.out.println(GREEN + "3. " + RESET + " Logic Game");
            System.out.print(CYAN + "\nSelect (1-3): " + RESET);
            
            if (!scanner.hasNextLine()) {
                handleScannerError();
                return;
            }
            
            String choice = scanner.nextLine().trim();
            System.out.println();
            
            switch (choice) {
                case "1": 
                    gameManager.showLeaderboard("math"); 
                    break;
                case "2": 
                    gameManager.showLeaderboard("memory"); 
                    break;
                case "3": 
                    gameManager.showLeaderboard("logic"); 
                    break;
                default:
                    System.out.println(RED + "Invalid choice!" + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error displaying leaderboards: " + e.getMessage() + RESET);
        }
    }
    
    private static void handleGameHistory() {
        try {
            if (gameManager.getCurrentPlayer() == null) {
                System.out.println(RED + "\n No player logged in!" + RESET);
                return;
            }
            
            clearScreen();
            System.out.println(BLUE + BOLD);
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║               GAME HISTORY OPTIONS                ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println(RESET);
            
            System.out.println(GREEN + "\n1. " + RESET + " View complete history");
            System.out.println(GREEN + "2. " + RESET + " View specific game type");
            System.out.println(GREEN + "3. " + RESET + " Export history to file");
            System.out.print(CYAN + "\nSelect (1-3): " + RESET);
            
            if (!scanner.hasNextLine()) {
                handleScannerError();
                return;
            }
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    gameManager.showGameHistory();
                    break;
                    
                case "2":
                    System.out.print(CYAN + "\nEnter game type (math/memory/logic): " + RESET);
                    if (scanner.hasNextLine()) {
                        String gameType = scanner.nextLine().trim();
                        List<GameRecord> history = gameManager.getHistoryManager()
                            .getGameTypeHistory(
                                gameManager.getCurrentPlayer().getUserName(), 
                                gameType
                            );
                        
                        if (history.isEmpty()) {
                            System.out.println(YELLOW + "\n No games found for " + gameType + RESET);
                        } else {
                            System.out.println(GREEN + "\n═══ " + gameType.toUpperCase() + " HISTORY ═══" + RESET);
                            for (GameRecord record : history) {
                                System.out.println(CYAN + record.toString() + RESET);
                            }
                        }
                    }
                    break;
                    
                case "3":
                    gameManager.exportPlayerData();
                    break;
                    
                default:
                    System.out.println(RED + "\n Invalid choice!" + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error handling game history: " + e.getMessage() + RESET);
        }
    }
    
    private static void handleSaveData() {
        try {
            if (gameManager.getCurrentPlayer() == null) {
                System.out.println(RED + "\n No player to save!" + RESET);
                return;
            }
            
            clearScreen();
            System.out.println(PURPLE + BOLD);
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║                SAVE DATA OPTIONS                  ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println(RESET);
            
            System.out.println(GREEN + "\n1. " + RESET + " Save player data now");
            System.out.println(GREEN + "2. " + RESET + " View data statistics");
            System.out.println(GREEN + "3. " + RESET + " Toggle auto-save");
            System.out.print(CYAN + "\nSelect (1-3): " + RESET);
            
            if (!scanner.hasNextLine()) {
                handleScannerError();
                return;
            }
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    System.out.println(YELLOW + "\n Saving player data..." + RESET);
                    gameManager.getCurrentPlayer().forceSave();
                    break;
                    
                case "2":
                    System.out.println();
                    gameManager.showDataStatistics();
                    break;
                    
                case "3":
                    boolean current = gameManager.getCurrentPlayer().isAutoSaveEnabled();
                    gameManager.getCurrentPlayer().setAutoSaveEnabled(!current);
                    if (!current) {
                        System.out.println(GREEN + "\n Auto-save enabled" + RESET);
                    } else {
                        System.out.println(YELLOW + "\n Auto-save disabled" + RESET);
                    }
                    break;
                    
                default:
                    System.out.println(RED + "\n Invalid choice!" + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error handling save data: " + e.getMessage() + RESET);
        }
    }
    
    private static void handleLoadPlayer() {
        try {
            clearScreen();
            System.out.println(CYAN + BOLD);
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║                LOAD PLAYER                        ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println(RESET);
            
            List<String> savedPlayers = Player.getAllSavedPlayers();
            if (savedPlayers.isEmpty()) {
                System.out.println(YELLOW + "\n No saved players found!" + RESET);
                return;
            }
            
            System.out.println(GREEN + "\n Available players:\n" + RESET);
            for (int i = 0; i < savedPlayers.size(); i++) {
                System.out.println(YELLOW + "   " + (i + 1) + ". " + savedPlayers.get(i) + RESET);
            }
            
            System.out.print(CYAN + "\n Enter username to load: " + RESET);
            
            if (!scanner.hasNextLine()) {
                handleScannerError();
                return;
            }
            
            String username = scanner.nextLine().trim();
            
            if (username.isEmpty()) {
                System.out.println(RED + "\n No username entered" + RESET);
                return;
            }
            
            System.out.println(YELLOW + "\n Loading player data..." + RESET);
            
            Player loadedPlayer = Player.loadFromFile(username);
            if (loadedPlayer != null) {
                gameManager.setCurrentPlayer(loadedPlayer);
                System.out.println(GREEN + "\n Player loaded successfully!" + RESET);
                System.out.println(CYAN + "   Welcome back, " + username + "!" + RESET);
            } else {
                System.out.println(RED + "\n Could not load player: " + username + RESET);
            }
        } catch (Exception e) {
            System.err.println(RED + "\n Error loading player: " + e.getMessage() + RESET);
        }
    }
    
    private static boolean handleExit() {
        try {
            clearScreen();
            System.out.println(RED + BOLD);
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║               EXIT GAME SYSTEM                    ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println(RESET);
            
            System.out.print(YELLOW + "\n Are you sure you want to exit? (y/n): " + RESET);
            
            if (!scanner.hasNextLine()) {
                return false;
            }
            
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (confirm.equals("y") || confirm.equals("yes")) {
                // Save current player
                if (gameManager.getCurrentPlayer() != null) {
                    System.out.println(YELLOW + "\n Saving player data..." + RESET);
                    gameManager.getCurrentPlayer().forceSave();
                    System.out.println(GREEN + " Player data saved" + RESET);
                }
                
                // Display final session stats
                if (gameManager.getGameCount() > 0) {
                    System.out.println(CYAN + "\n Session Summary:" + RESET);
                    System.out.println(GREEN + "   Games Played: " + gameManager.getGameCount() + RESET);
                    System.out.println(GREEN + "   Total Score: " + gameManager.getTotalSessionScore() + RESET);
                    System.out.println();
                }
                
                System.out.println(PURPLE + "\n Thank you for playing!" + RESET);
                return false; // Exit the loop
            }
            
            return true; // Continue the loop
            
        } catch (Exception e) {
            System.err.println(RED + "\n Error during exit: " + e.getMessage() + RESET);
            return false; // Exit on error
        }
    }
}
