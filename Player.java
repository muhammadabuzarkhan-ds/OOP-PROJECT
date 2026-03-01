// 

import java.util.ArrayList;
import java.util.List;

/**
 * Enhanced Player class with comprehensive exception handling
 */
public class Player {
    // Constants for validation
    private static final int MAX_LEVEL = 1000;
    private static final int MAX_XP = 1000000;
    private static final int MAX_COINS = 10000000;
    private static final int MAX_SCORE = 1000000;
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_ACHIEVEMENTS = 1000;
    
    // Attributes
    private String userName;
    private int level;
    private int Xp;
    private int Coins;
    private int MathHighScore;
    private int MemoryHighScore;
    private int logicGameHighScore;  // ABdefenderHighScore removed
    private List<String> unlockedAchievements;
    
    // File handling integration
    private PlayerDataManager dataManager;
    private boolean autoSaveEnabled;
    
    // Constructor with exception handling
    public Player() {
        try {
            this.userName = "Player";
            this.level = 1;
            this.Xp = 0;
            this.Coins = 100;
            this.MathHighScore = 0;
            this.MemoryHighScore = 0;
            this.logicGameHighScore = 0;  
            this.unlockedAchievements = new ArrayList<>();
            this.dataManager = new PlayerDataManager();
            this.autoSaveEnabled = true;
        } catch (Exception e) {
            System.err.println(" Critical error in Player constructor: " + e.getMessage());
            initializeDefaults();
        }
    }
    
    // Overloaded Constructor with validation
    public Player(String userName, int level, int Xp, int Coins, int MathHighScore, 
                  int MemoryHighScore, int logicGameHighScore) { 
        try {
            this.unlockedAchievements = new ArrayList<>();
            this.dataManager = new PlayerDataManager();
            this.autoSaveEnabled = true;
            
            setUserName(userName);
            setLevel(level);
            setXp(Xp);
            setCoins(Coins);
            setMathHighScore(MathHighScore);
            setMemoryHighScore(MemoryHighScore);
            setLogicGameHighScore(logicGameHighScore);
        } catch (Exception e) {
            System.err.println(" Error in Player constructor: " + e.getMessage());
            initializeDefaults();
        }
    }
    
    // Initialize safe defaults
    private void initializeDefaults() {
        try {
            this.userName = "Player";
            this.level = 1;
            this.Xp = 0;
            this.Coins = 100;
            this.MathHighScore = 0;
            this.MemoryHighScore = 0;
            this.logicGameHighScore = 0;
            if (this.unlockedAchievements == null) {
                this.unlockedAchievements = new ArrayList<>();
            }
            if (this.dataManager == null) {
                this.dataManager = new PlayerDataManager();
            }
            this.autoSaveEnabled = true;
        } catch (Exception e) {
            System.err.println(" Critical error initializing defaults: " + e.getMessage());
        }
    }

    // Safe Getters
    public String getUserName() { 
        return userName != null ? userName : "Player"; 
    }
    
    public int getLevel() { 
        return level; 
    }
    
    public int getXp() { 
        return Xp; 
    }
    
    public int getCoins() { 
        return Coins; 
    }
    
    public int getMathHighScore() { 
        return MathHighScore; 
    }
    
    public int getMemoryHighScore() { 
        return MemoryHighScore; 
    }
    
    public int getLogicGameHighScore() { 
        return logicGameHighScore; 
    }
    
    public List<String> getUnlockedAchievements() { 
        try {
            if (unlockedAchievements == null) {
                unlockedAchievements = new ArrayList<>();
            }
            return new ArrayList<>(unlockedAchievements);
        } catch (Exception e) {
            System.err.println(" Error getting achievements: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public boolean isAutoSaveEnabled() { 
        return autoSaveEnabled; 
    }

    // Setters with comprehensive validation
    public void setUserName(String userName) {
        try {
            if (userName == null) {
                throw new IllegalArgumentException("Username cannot be null");
            }
            String trimmed = userName.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be empty");
            }
            if (trimmed.length() > MAX_USERNAME_LENGTH) {
                System.err.println(" Username too long, truncating to " + MAX_USERNAME_LENGTH);
                trimmed = trimmed.substring(0, MAX_USERNAME_LENGTH);
            }
            // Remove invalid characters
            trimmed = trimmed.replaceAll("[^a-zA-Z0-9_-]", "");
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Username contains only invalid characters");
            }
            this.userName = trimmed;
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". Using default 'Player'");
            this.userName = "Player";
        } catch (Exception e) {
            System.err.println(" Unexpected error setting username: " + e.getMessage());
            this.userName = "Player";
        }
    }

    public void setLevel(int level) {
        try {
            if (level < 1) {
                throw new IllegalArgumentException("Level must be at least 1");
            }
            if (level > MAX_LEVEL) {
                System.err.println(" Level exceeds maximum, setting to " + MAX_LEVEL);
                this.level = MAX_LEVEL;
            } else {
                this.level = level;
            }
            autoSave();
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". Level set to 1.");
            this.level = 1;
        } catch (Exception e) {
            System.err.println(" Error setting level: " + e.getMessage());
            this.level = Math.max(1, this.level);
        }
    }

    public void setXp(int Xp) {
        try {
            if (Xp < 0) {
                throw new IllegalArgumentException("XP cannot be negative");
            }
            if (Xp > MAX_XP) {
                System.err.println(" XP exceeds maximum, setting to " + MAX_XP);
                this.Xp = MAX_XP;
            } else {
                this.Xp = Xp;
            }
            autoSave();
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". XP set to 0.");
            this.Xp = 0;
        } catch (Exception e) {
            System.err.println(" Error setting XP: " + e.getMessage());
            this.Xp = Math.max(0, this.Xp);
        }
    }

    public void setCoins(int Coins) {
        try {
            if (Coins < 0) {
                throw new IllegalArgumentException("Coins cannot be negative");
            }
            if (Coins > MAX_COINS) {
                System.err.println(" Coins exceed maximum, setting to " + MAX_COINS);
                this.Coins = MAX_COINS;
            } else {
                this.Coins = Coins;
            }
            autoSave();
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage() + ". Coins set to 0.");
            this.Coins = 0;
        } catch (Exception e) {
            System.err.println(" Error setting coins: " + e.getMessage());
            this.Coins = Math.max(0, this.Coins);
        }
    }

    public void setMathHighScore(int MathHighScore) {
        try {
            if (MathHighScore < 0) {
                throw new IllegalArgumentException("High score cannot be negative");
            }
            if (MathHighScore > MAX_SCORE) {
                System.err.println(" Score exceeds maximum, setting to " + MAX_SCORE);
                this.MathHighScore = MAX_SCORE;
            } else {
                this.MathHighScore = MathHighScore;
            }
            autoSave();
        } catch (Exception e) {
            System.err.println(" Error setting Math high score: " + e.getMessage());
            this.MathHighScore = Math.max(0, this.MathHighScore);
        }
    }

    public void setMemoryHighScore(int MemoryHighScore) {
        try {
            if (MemoryHighScore < 0) {
                throw new IllegalArgumentException("High score cannot be negative");
            }
            if (MemoryHighScore > MAX_SCORE) {
                System.err.println(" Score exceeds maximum, setting to " + MAX_SCORE);
                this.MemoryHighScore = MAX_SCORE;
            } else {
                this.MemoryHighScore = MemoryHighScore;
            }
            autoSave();
        } catch (Exception e) {
            System.err.println(" Error setting Memory high score: " + e.getMessage());
            this.MemoryHighScore = Math.max(0, this.MemoryHighScore);
        }
    }

    public void setLogicGameHighScore(int logicGameHighScore) {
        try {
            if (logicGameHighScore < 0) {
                throw new IllegalArgumentException("High score cannot be negative");
            }
            if (logicGameHighScore > MAX_SCORE) {
                System.err.println(" Score exceeds maximum, setting to " + MAX_SCORE);
                this.logicGameHighScore = MAX_SCORE;
            } else {
                this.logicGameHighScore = logicGameHighScore;
            }
            autoSave();
        } catch (Exception e) {
            System.err.println(" Error setting Logic high score: " + e.getMessage());
            this.logicGameHighScore = Math.max(0, this.logicGameHighScore);
        }
    }
    
    public void setAutoSaveEnabled(boolean enabled) {
        try {
            this.autoSaveEnabled = enabled;
        } catch (Exception e) {
            System.err.println(" Error setting auto-save: " + e.getMessage());
        }
    }

    // Behaviors with exception handling
    public void updateStats(int Score, String GameType) {
        try {
            if (Score < 0) {
                throw new IllegalArgumentException("Score cannot be negative");
            }
            if (GameType == null || GameType.trim().isEmpty()) {
                throw new IllegalArgumentException("Game type cannot be null or empty");
            }
            
            String gameTypeLower = GameType.toLowerCase().trim();
            
            switch (gameTypeLower) {
                case "math":
                    if (Score > MathHighScore) {
                        MathHighScore = Math.min(Score, MAX_SCORE);
                        System.out.println(" NEW MATH HIGH SCORE: " + MathHighScore);
                    }
                    break;
                case "memory":
                    if (Score > MemoryHighScore) {
                        MemoryHighScore = Math.min(Score, MAX_SCORE);
                        System.out.println(" NEW MEMORY HIGH SCORE: " + MemoryHighScore);
                    }
                    break;
                case "logic":
                    if (Score > logicGameHighScore) {
                        logicGameHighScore = Math.min(Score, MAX_SCORE);
                        System.out.println(" NEW LOGIC HIGH SCORE: " + logicGameHighScore);
                    }
                    break;
                default:
                    System.err.println(" Unknown game type: " + GameType);
                    return;
            }
            
            addExperience(Math.max(0, Score / 10));
            AddCoins(Math.max(0, Score / 5));
            autoSave();
            
        } catch (IllegalArgumentException e) {
            System.err.println(" " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Error updating stats: " + e.getMessage());
        }
    }
    
    public void addExperience(int experience) {
        try {
            if (experience < 0) {
                System.err.println(" Experience cannot be negative, ignoring");
                return;
            }
            
            // Check for overflow
            if (Xp > MAX_XP - experience) {
                Xp = MAX_XP;
            } else {
                this.Xp += experience;
            }
            
            // Check for level up safely
            int maxIterations = 100; // Prevent infinite loop
            int iterations = 0;
            while (this.Xp >= level * 100 && iterations < maxIterations) {
                levelup();
                iterations++;
            }
            
            autoSave();
        } catch (Exception e) {
            System.err.println(" Error adding experience: " + e.getMessage());
        }
    }
    
    public void levelup() {
        try {
            if (level >= MAX_LEVEL) {
                System.out.println(" You've reached maximum level!");
                return;
            }
            
            level++;
            int bonusCoins = Math.min(level * 50, MAX_COINS / 10);
            
            // Safe coin addition
            if (Coins > MAX_COINS - bonusCoins) {
                Coins = MAX_COINS;
            } else {
                Coins += bonusCoins;
            }
            
            Xp = Math.max(0, Xp - ((level - 1) * 100));
            
            if (level % 5 == 0) {
                addAchievement("Level " + level + " Master");
            }
            
            System.out.println("⬆ Level Up! You are now level " + level + "!");
            System.out.println(" Received " + bonusCoins + " bonus coins!");
            
            autoSave();
        } catch (Exception e) {
            System.err.println(" Error during level up: " + e.getMessage());
        }
    }
    
    public int getHighScore(String gameType) {
        try {
            if (gameType == null || gameType.trim().isEmpty()) {
                System.err.println(" Invalid game type");
                return 0;
            }
            
            switch (gameType.toLowerCase().trim()) {
                case "math":
                    return MathHighScore;
                case "memory":
                    return MemoryHighScore;
                case "logic":
                    return logicGameHighScore;
                default:
                    System.err.println(" Unknown game type: " + gameType);
                    return 0;
            }
        } catch (Exception e) {
            System.err.println(" Error getting high score: " + e.getMessage());
            return 0;
        }
    }
    
    public void AddCoins(int amount) {
        try {
            if (amount < 0) {
                System.err.println(" Cannot add negative coins");
                return;
            }
            
            // Check for overflow
            if (Coins > MAX_COINS - amount) {
                Coins = MAX_COINS;
                System.out.println(" Maximum coins reached!");
            } else {
                Coins += amount;
            }
            autoSave();
        } catch (Exception e) {
            System.err.println(" Error adding coins: " + e.getMessage());
        }
    }
    
    public boolean spendCoins(int amount) {
        try {
            if (amount < 0) {
                System.err.println(" Cannot spend negative coins");
                return false;
            }
            if (Coins >= amount) {
                Coins -= amount;
                autoSave();
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println(" Error spending coins: " + e.getMessage());
            return false;
        }
    }
    
    public void addAchievement(String achievement) {
        try {
            if (achievement == null || achievement.trim().isEmpty()) {
                System.err.println(" Invalid achievement name");
                return;
            }
            
            if (unlockedAchievements == null) {
                unlockedAchievements = new ArrayList<>();
            }
            
            if (unlockedAchievements.size() >= MAX_ACHIEVEMENTS) {
                System.err.println(" Maximum achievements reached");
                return;
            }
            
            String trimmed = achievement.trim();
            if (!unlockedAchievements.contains(trimmed)) {
                unlockedAchievements.add(trimmed);
                AddCoins(50);
                System.out.println(" Achievement Unlocked: " + trimmed + " (+50 coins)");
                autoSave();
            }
        } catch (Exception e) {
            System.err.println(" Error adding achievement: " + e.getMessage());
        }
    }
    
    // File operations with exception handling
    public boolean saveToFile() {
        try {
            if (dataManager == null) {
                dataManager = new PlayerDataManager();
            }
            return dataManager.savePlayer(this);
        } catch (Exception e) {
            System.err.println(" Error saving to file: " + e.getMessage());
            return false;
        }
    }
    
    public static Player loadFromFile(String username) {
        try {
            if (username == null || username.trim().isEmpty()) {
                System.err.println(" Invalid username for loading");
                return null;
            }
            PlayerDataManager manager = new PlayerDataManager();
            return manager.loadPlayer(username);
        } catch (Exception e) {
            System.err.println(" Error loading from file: " + e.getMessage());
            return null;
        }
    }
    
    private void autoSave() {
        try {
            if (autoSaveEnabled && dataManager != null) {
                dataManager.savePlayer(this);
            }
        } catch (Exception e) {
            System.err.println(" Auto-save failed: " + e.getMessage());
        }
    }
    
    public void forceSave() {
        try {
            if (dataManager == null) {
                dataManager = new PlayerDataManager();
            }
            if (dataManager.savePlayer(this)) {
                System.out.println(" Player data saved successfully!");
            } else {
                System.out.println(" Failed to save player data!");
            }
        } catch (Exception e) {
            System.err.println(" Error during force save: " + e.getMessage());
        }
    }
    
    public static boolean playerExists(String username) {
        try {
            if (username == null || username.trim().isEmpty()) {
                return false;
            }
            PlayerDataManager manager = new PlayerDataManager();
            return manager.playerExists(username);
        } catch (Exception e) {
            System.err.println(" Error checking if player exists: " + e.getMessage());
            return false;
        }
    }
    
    public static List<String> getAllSavedPlayers() {
        try {
            PlayerDataManager manager = new PlayerDataManager();
            return manager.getAllPlayerNames();
        } catch (Exception e) {
            System.err.println(" Error getting saved players: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public boolean deleteSavedData() {
        try {
            if (dataManager == null) {
                dataManager = new PlayerDataManager();
            }
            return dataManager.deletePlayer(this.userName);
        } catch (Exception e) {
            System.err.println(" Error deleting saved data: " + e.getMessage());
            return false;
        }
    }
    
    public void DisplayPlayerGUI() {
        try {
            System.out.println("\n=== PLAYER PROFILE ===");
            System.out.println(" Username: " + (userName != null ? userName : "Unknown"));
            System.out.println(" Level: " + level);
            System.out.println(" XP: " + Xp + "/" + (level * 100));
            System.out.println(" Coins: " + Coins);
            System.out.println("\n High Scores:");
            System.out.println("    Math Game: " + MathHighScore);
            System.out.println("    Memory Game: " + MemoryHighScore);
            System.out.println("    Logic Game: " + logicGameHighScore);
            
            if (unlockedAchievements != null && !unlockedAchievements.isEmpty()) {
                System.out.println("\n Achievements: " + unlockedAchievements.size());
                for (String achievement : unlockedAchievements) {
                    System.out.println("   ✓ " + achievement);
                }
            } else {
                System.out.println("\n Achievements: 0");
            }
            System.out.println("======================\n");
        } catch (Exception e) {
            System.err.println(" Error displaying player profile: " + e.getMessage());
        }
    }
    
    public int getTotalHighScore() {
        try {
            return MathHighScore + MemoryHighScore + logicGameHighScore;
        } catch (Exception e) {
            System.err.println(" Error calculating total high score: " + e.getMessage());
            return 0;
        }
    }
    
    public double getCompletionPercentage() {
        try {
            if (unlockedAchievements == null) {
                return 0.0;
            }
            int achievementsCount = unlockedAchievements.size();
            int maxAchievements = 20;
            return (achievementsCount * 100.0) / maxAchievements;
        } catch (Exception e) {
            System.err.println(" Error calculating completion: " + e.getMessage());
            return 0.0;
        }
    }
    
    @Override
    public String toString() {
        try {
            return (userName != null ? userName : "Unknown") + 
                   " (Level " + level + ", " + Coins + " coins)";
        } catch (Exception e) {
            System.err.println(" Error in toString: " + e.getMessage());
            return "Player [Error]";
        }
    }
}
