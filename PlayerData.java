// 

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * PlayerData - Serializable class for storing player information
 * This class is designed specifically for binary file I/O
 */
public class PlayerData implements Serializable {
    private static final long serialVersionUID = 1L; // For version control
    
    // Player attributes
    private String userName;
    private int level;
    private int xp;
    private int coins;
    
    // Game high scores (AB Defender removed)
    private int mathHighScore;
    private int memoryHighScore;
    private int logicGameHighScore;
    
    // Achievements
    private List<String> achievements;
    
    // Metadata
    private long lastPlayed; // Timestamp
    private long createdDate; // When account was created
    private int totalGamesPlayed;
    
    /**
     * Full constructor for PlayerData
     */
        /**
     * Full constructor for PlayerData
     */
    public PlayerData(String userName, int level, int xp, int coins,
                     int mathHighScore, int memoryHighScore, 
                     int logicGameHighScore,
                     List<String> achievements, long lastPlayed) {
        this.userName = userName;
        this.level = level;
        this.xp = xp;
        this.coins = coins;
        this.mathHighScore = mathHighScore;
        this.memoryHighScore = memoryHighScore;
        this.logicGameHighScore = logicGameHighScore;
        this.achievements = new ArrayList<>(achievements);
        this.lastPlayed = lastPlayed;
        this.createdDate = System.currentTimeMillis();
        this.totalGamesPlayed = 0;
    }
    /**
     * Minimal constructor for new players
     */
    public PlayerData(String userName) {
        this(userName, 1, 0, 100, 0, 0, 0, new ArrayList<>(), 
             System.currentTimeMillis());
    }
    
    // Getters
    public String getUserName() { return userName; }
    public int getLevel() { return level; }
    public int getXp() { return xp; }
    public int getCoins() { return coins; }
    public int getMathHighScore() { return mathHighScore; }
    public int getMemoryHighScore() { return memoryHighScore; }
    public int getLogicGameHighScore() { return logicGameHighScore; }
    public List<String> getAchievements() { return new ArrayList<>(achievements); }
    public long getLastPlayed() { return lastPlayed; }
    public long getCreatedDate() { return createdDate; }
    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    
    // Setters
    public void setLevel(int level) { this.level = level; }
    public void setXp(int xp) { this.xp = xp; }
    public void setCoins(int coins) { this.coins = coins; }
    public void setMathHighScore(int score) { this.mathHighScore = score; }
    public void setMemoryHighScore(int score) { this.memoryHighScore = score; }
    public void setLogicGameHighScore(int score) { this.logicGameHighScore = score; }
    public void setLastPlayed(long timestamp) { this.lastPlayed = timestamp; }
    public void incrementGamesPlayed() { this.totalGamesPlayed++; }
    
    /**
     * Add an achievement if not already unlocked
     */
    public boolean addAchievement(String achievement) {
        if (!achievements.contains(achievement)) {
            achievements.add(achievement);
            return true;
        }
        return false;
    }
    
    /**
     * Get total high score across all games
     */
    public int getTotalHighScore() {
        return mathHighScore + memoryHighScore + logicGameHighScore;
    }
    
    /**
     * Get days since account creation
     */
    public long getDaysSinceCreation() {
        long diff = System.currentTimeMillis() - createdDate;
        return diff / (1000 * 60 * 60 * 24);
    }
    
    /**
     * Get days since last played
     */
    public long getDaysSinceLastPlayed() {
        long diff = System.currentTimeMillis() - lastPlayed;
        return diff / (1000 * 60 * 60 * 24);
    }
    
    @Override
    public String toString() {
        return String.format("PlayerData[%s, Level:%d, Coins:%d, Games:%d]",
            userName, level, coins, totalGamesPlayed);
    }
}
