// 

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * GameRecord - Serializable class representing a single game session
 * Used for tracking game history and statistics
 */
public class GameRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Game information
    private String playerName;
    private String gameType;
    private int score;
    private long timestamp;
    private long duration; // in seconds
    
    // Additional statistics
    private int level; // Player level at time of game
    private boolean isNewHighScore;
    private int coinsEarned;
    private int xpEarned;
    
    // Game-specific data
    private GameSpecificData specificData;
    
    /**
     * Full constructor for GameRecord
     */
    public GameRecord(String playerName, String gameType, int score,
                     long timestamp, long duration, int level,
                     boolean isNewHighScore, int coinsEarned, int xpEarned) {
        this.playerName = playerName;
        this.gameType = gameType;
        this.score = score;
        this.timestamp = timestamp;
        this.duration = duration;
        this.level = level;
        this.isNewHighScore = isNewHighScore;
        this.coinsEarned = coinsEarned;
        this.xpEarned = xpEarned;
        this.specificData = new GameSpecificData();
    }
    
    /**
     * Simplified constructor
     */
    public GameRecord(String playerName, String gameType, int score) {
        this(playerName, gameType, score, System.currentTimeMillis(),
             0, 1, false, 0, 0);
    }
    
    // Getters
    public String getPlayerName() { return playerName; }
    public String getGameType() { return gameType; }
    public int getScore() { return score; }
    public long getTimestamp() { return timestamp; }
    public long getDuration() { return duration; }
    public int getLevel() { return level; }
    public boolean isNewHighScore() { return isNewHighScore; }
    public int getCoinsEarned() { return coinsEarned; }
    public int getXpEarned() { return xpEarned; }
    public GameSpecificData getSpecificData() { return specificData; }
    
    // Setters
    public void setDuration(long duration) { this.duration = duration; }
    public void setNewHighScore(boolean isNewHighScore) { 
        this.isNewHighScore = isNewHighScore; 
    }
    public void setCoinsEarned(int coins) { this.coinsEarned = coins; }
    public void setXpEarned(int xp) { this.xpEarned = xp; }
    
    /**
     * Get formatted date string
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date(timestamp));
    }
    
    /**
     * Get formatted duration string
     */
    public String getFormattedDuration() {
        long minutes = duration / 60;
        long seconds = duration % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    /**
     * Get game type emoji
     */
    public String getGameEmoji() {
        switch (gameType.toLowerCase()) {
            case "math": return "🧮";
            case "memory": return "🧠";
            case "logic": return "🧩";
            default: return "🎮";
        }
    }
    
    @Override
    public String toString() {
        return String.format("%s %s - Score: %d%s [%s]",
            getGameEmoji(),
            gameType,
            score,
            isNewHighScore ? " 🏆 NEW HIGH!" : "",
            getFormattedDate()
        );
    }
    
    /**
     * Get detailed string representation
     */
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Game Type: ").append(gameType).append("\n");
        sb.append("Player: ").append(playerName).append("\n");
        sb.append("Score: ").append(score);
        if (isNewHighScore) sb.append(" 🏆 (NEW HIGH SCORE!)");
        sb.append("\n");
        sb.append("Date: ").append(getFormattedDate()).append("\n");
        sb.append("Duration: ").append(getFormattedDuration()).append("\n");
        sb.append("Player Level: ").append(level).append("\n");
        sb.append("Coins Earned: ").append(coinsEarned).append("\n");
        sb.append("XP Earned: ").append(xpEarned).append("\n");
        
        if (specificData != null && specificData.hasData()) {
            sb.append("\nGame Details:\n");
            sb.append(specificData.toString());
        }
        
        return sb.toString();
    }
}

/**
 * GameSpecificData - Stores game-specific statistics
 */
class GameSpecificData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Math Game data
    private int correctAnswers;
    private int totalQuestions;
    
    // Memory Game data
    private int pairsMatched;
    private int totalAttempts;
    
    // Logic Game data
    private int puzzlesSolved;
    private int hintsUsed;
    
    // AB Defender data REMOVED
    // private int pathogensDestroyed;
    // private int finalHealth;
    // private int wavesCompleted;
    
    public GameSpecificData() {
        this.correctAnswers = 0;
        this.totalQuestions = 0;
        this.pairsMatched = 0;
        this.totalAttempts = 0;
        this.puzzlesSolved = 0;
        this.hintsUsed = 0;
        // AB Defender fields removed
    }
    
    // Math Game setters
    public void setMathData(int correct, int total) {
        this.correctAnswers = correct;
        this.totalQuestions = total;
    }
    
    // Memory Game setters
    public void setMemoryData(int matched, int attempts) {
        this.pairsMatched = matched;
        this.totalAttempts = attempts;
    }
    
    // Logic Game setters
    public void setLogicData(int solved, int hints) {
        this.puzzlesSolved = solved;
        this.hintsUsed = hints;
    }
    
    // AB Defender setters REMOVED
    // public void setABDefenderData(int destroyed, int health, int waves) {
    //     this.pathogensDestroyed = destroyed;
    //     this.finalHealth = health;
    //     this.wavesCompleted = waves;
    // }
    
    // Getters
    public int getCorrectAnswers() { return correctAnswers; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getPairsMatched() { return pairsMatched; }
    public int getTotalAttempts() { return totalAttempts; }
    public int getPuzzlesSolved() { return puzzlesSolved; }
    public int getHintsUsed() { return hintsUsed; }
    
    /**
     * Check if this object has any data
     */
    public boolean hasData() {
        return correctAnswers > 0 || pairsMatched > 0 || puzzlesSolved > 0;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        if (totalQuestions > 0) {
            sb.append(String.format("  Correct Answers: %d/%d (%.1f%%)\n",
                correctAnswers, totalQuestions,
                (correctAnswers * 100.0 / totalQuestions)));
        }
        
        if (totalAttempts > 0) {
            sb.append(String.format("  Pairs Matched: %d | Attempts: %d | Efficiency: %.1f%%\n",
                pairsMatched, totalAttempts,
                (pairsMatched * 100.0 / totalAttempts)));
        }
        
        if (puzzlesSolved > 0) {
            sb.append(String.format("  Puzzles Solved: %d | Hints Used: %d\n",
                puzzlesSolved, hintsUsed));
        }
        
        // AB Defender section removed
        
        return sb.toString();
    }
}
