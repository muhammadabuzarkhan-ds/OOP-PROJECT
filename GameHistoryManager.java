import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class GameHistoryManager {
    private static final String HISTORY_FILE = "game_history.dat";
    private static final String HISTORY_DIR = "game_data";
    private static final int MAX_HISTORY_ENTRIES = 1000;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB limit
    
    // Ensure directory exists
    static {
        ensureDirectoryExists();
    }
    
    private static void ensureDirectoryExists() {
        try {
            File dir = new File(HISTORY_DIR);
            if (!dir.exists()) {
                if (dir.mkdirs()) {
                    System.out.println(" Created game data directory: " + HISTORY_DIR);
                } else {
                    System.err.println(" Failed to create game data directory");
                }
            }
        } catch (SecurityException e) {
            System.err.println(" Security error creating directory: " + e.getMessage());
        }
    }
    
    public void recordGame(GameRecord record) {
        if (record == null) {
            System.err.println(" Cannot record null game");
            return;
        }
        
        // Validate record data
        try {
            if (record.getPlayerName() == null || record.getPlayerName().trim().isEmpty()) {
                System.err.println(" Invalid player name in game record");
                return;
            }
            if (record.getGameType() == null || record.getGameType().trim().isEmpty()) {
                System.err.println(" Invalid game type in game record");
                return;
            }
            if (record.getScore() < 0) {
                System.err.println(" Negative score in game record");
                return;
            }
        } catch (Exception e) {
            System.err.println(" Error validating game record: " + e.getMessage());
            return;
        }
        
        try {
            List<GameRecord> history = loadHistory();
            
            // Add new record
            history.add(record);
            
            // Keep only recent records if too many
            if (history.size() > MAX_HISTORY_ENTRIES) {
                history = history.subList(
                    history.size() - MAX_HISTORY_ENTRIES, 
                    history.size()
                );
            }
            
            // Save updated history
            saveHistory(history);
            
            System.out.println(" Game recorded in history");
            
        } catch (IOException e) {
            System.err.println(" Error recording game: " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Unexpected error recording game: " + e.getMessage());
        }
    }
    
    // Load all game history with proper exception handling
    public List<GameRecord> loadHistory() throws IOException {
        File file = new File(HISTORY_DIR, HISTORY_FILE);
        
        if (!file.exists()) {
            return new ArrayList<>();
        }
        
        // Validate file size before reading
        if (file.length() > MAX_FILE_SIZE) {
            System.err.println(" History file too large (" + file.length() + " bytes). Creating backup and starting fresh.");
            createBackup(file);
            return new ArrayList<>();
        }
        
        List<GameRecord> history = new ArrayList<>();
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            
            int count = ois.readInt();
            
            // Validate count is reasonable
            if (count < 0 || count > MAX_HISTORY_ENTRIES * 2) {
                System.err.println(" Invalid game count in history file: " + count);
                throw new IOException("Corrupted history file");
            }
            
            for (int i = 0; i < count; i++) {
                try {
                    GameRecord record = (GameRecord) ois.readObject();
                    if (record != null) {
                        history.add(record);
                    }
                } catch (ClassNotFoundException e) {
                    System.err.println(" Error reading game record #" + (i+1) + ": " + e.getMessage());
                    // Skip this record but continue reading
                } catch (Exception e) {
                    System.err.println(" Error processing game record #" + (i+1) + ": " + e.getMessage());
                }
            }
            
        } catch (EOFException e) {
            // Normal end of file - return what was successfully read
            System.out.println("ℹ End of history file reached");
        } catch (StreamCorruptedException e) {
            System.err.println(" History file is corrupted. Creating backup and starting fresh.");
            createBackup(file);
            history = new ArrayList<>();
        } catch (InvalidClassException e) {
            System.err.println(" Invalid class in history file: " + e.getMessage());
            createBackup(file);
            history = new ArrayList<>();
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("invalid stream header")) {
                System.err.println(" History file is corrupted or empty");
                createBackup(file);
                history = new ArrayList<>();
            } else {
                throw e; // Re-throw other IOExceptions
            }
        }
        
        return history;
    }
    
    // Save game history to file with backup
    private void saveHistory(List<GameRecord> history) throws IOException {
        File file = new File(HISTORY_DIR, HISTORY_FILE);
        File tempFile = new File(HISTORY_DIR, HISTORY_FILE + ".tmp");
        
        // Save to temporary file first
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(tempFile)))) {
            
            oos.writeInt(history.size());
            
            for (GameRecord record : history) {
                if (record != null) {
                    oos.writeObject(record);
                }
            }
            
            oos.flush();
        } catch (NotSerializableException e) {
            System.err.println(" GameRecord is not serializable: " + e.getMessage());
            throw new IOException("Serialization error: " + e.getMessage());
        } catch (IOException e) {
            // Delete temp file if save fails
            if (tempFile.exists()) {
                tempFile.delete();
            }
            throw e;
        }
        
        // Create backup of existing file
        if (file.exists()) {
            createBackup(file);
        }
        
        // Rename temp file to main file
        if (!tempFile.renameTo(file)) {
            throw new IOException("Failed to rename temporary file");
        }
    }
    
    private void createBackup(File originalFile) {
        if (!originalFile.exists()) {
            return;
        }
        
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File backupFile = new File(HISTORY_DIR, HISTORY_FILE + ".backup_" + timestamp);
            
            try (FileInputStream fis = new FileInputStream(originalFile);
                 FileOutputStream fos = new FileOutputStream(backupFile)) {
                
                byte[] buffer = new byte[4096];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
                System.out.println(" Backup created: " + backupFile.getName());
            }
            
            // Keep only last 5 backups
            cleanupOldBackups(5);
            
        } catch (IOException e) {
            System.err.println(" Could not create backup: " + e.getMessage());
        }
    }
    
    private void cleanupOldBackups(int keepCount) {
        File dir = new File(HISTORY_DIR);
        File[] backupFiles = dir.listFiles((d, name) -> name.startsWith(HISTORY_FILE + ".backup_"));
        
        if (backupFiles != null && backupFiles.length > keepCount) {
            // Sort by last modified (oldest first)
            java.util.Arrays.sort(backupFiles, (f1, f2) -> Long.compare(f1.lastModified(), f2.lastModified()));
            
            // Delete oldest backups
            for (int i = 0; i < backupFiles.length - keepCount; i++) {
                if (backupFiles[i].delete()) {
                    System.out.println("🗑️ Deleted old backup: " + backupFiles[i].getName());
                }
            }
        }
    }
    
    public List<GameRecord> getPlayerHistory(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.err.println(" Invalid username");
            return new ArrayList<>();
        }
        
        List<GameRecord> playerHistory = new ArrayList<>();
        
        try {
            List<GameRecord> allHistory = loadHistory();
            
            for (GameRecord record : allHistory) {
                if (record != null && username.equalsIgnoreCase(record.getPlayerName())) {
                    playerHistory.add(record);
                }
            }
            
        } catch (IOException e) {
            System.err.println(" Error loading player history: " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Unexpected error loading player history: " + e.getMessage());
        }
        
        return playerHistory;
    }
    

public List<GameRecord> getGameTypeHistory(String username, String gameType) {
    if (username == null || username.trim().isEmpty()) {
        System.err.println(" Invalid username");
        return new ArrayList<>();
    }
    
    if (gameType == null || gameType.trim().isEmpty()) {
        System.err.println(" Invalid game type");
        return new ArrayList<>();
    }
    
    List<GameRecord> typeHistory = new ArrayList<>();
    
    try {
        List<GameRecord> allHistory = loadHistory();
        
        for (GameRecord record : allHistory) {
            if (record != null && 
                username.equalsIgnoreCase(record.getPlayerName()) &&
                gameType.equalsIgnoreCase(record.getGameType())) {
                typeHistory.add(record);
            }
        }
        
    } catch (IOException e) {
        System.err.println(" Error loading game type history: " + e.getMessage());
    }
    
    return typeHistory;
}
    
    public PlayerStatistics calculateStatistics(String username) {
        List<GameRecord> playerHistory = getPlayerHistory(username);
        
        if (playerHistory.isEmpty()) {
            return new PlayerStatistics(username, 0, 0, 0, 0, 0, 0, 0);
        }
        
        try {
            int totalGames = playerHistory.size();
            int totalScore = 0;
            int mathGames = 0, memoryGames = 0, logicGames = 0, abGames = 0;
            
            for (GameRecord record : playerHistory) {
                if (record != null) {
                    int score = record.getScore();
                    if (score < 0) {
                        System.err.println(" Negative score found for " + username + ": " + score);
                        score = 0;
                    }
                    totalScore += score;
                    
                    String gameType = record.getGameType();
                    if (gameType != null) {
                        switch (gameType.toLowerCase()) {
                            case "math": mathGames++; break;
                            case "memory": memoryGames++; break;
                            case "logic": logicGames++; break;
                            case "abdefender": abGames++; break;
                        }
                    }
                }
            }
            
            int avgScore = totalGames > 0 ? totalScore / totalGames : 0;
            
            return new PlayerStatistics(username, totalGames, totalScore, avgScore,
                mathGames, memoryGames, logicGames, abGames);
        } catch (Exception e) {
            System.err.println(" Error calculating statistics: " + e.getMessage());
            return new PlayerStatistics(username, 0, 0, 0, 0, 0, 0, 0);
        }
    }
    
    public void displayPlayerHistory(String username) {
        System.out.println("\n=== GAME HISTORY FOR " + username.toUpperCase() + " ===");
        
        try {
            List<GameRecord> history = getPlayerHistory(username);
            
            if (history.isEmpty()) {
                System.out.println("No games played yet!");
            } else {
                System.out.println("Total Games: " + history.size());
                System.out.println("\nRecent Games (last 10):");
                
                int start = Math.max(0, history.size() - 10);
                for (int i = start; i < history.size(); i++) {
                    GameRecord record = history.get(i);
                    if (record != null) {
                        System.out.println((i + 1) + ". " + record.toString());
                    }
                }
                
                PlayerStatistics stats = calculateStatistics(username);
                System.out.println("\nStatistics:");
                System.out.println(stats.toString());
            }
        } catch (Exception e) {
            System.err.println(" Error displaying history: " + e.getMessage());
        }
        
        System.out.println("================================\n");
    }
    
    public void exportHistoryToText(String username, String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            System.err.println(" Invalid filename");
            return;
        }
        
        List<GameRecord> history = getPlayerHistory(username);
        
        if (history.isEmpty()) {
            System.out.println("ℹNo history to export for " + username);
            return;
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("GAME HISTORY FOR: " + username);
            writer.println("Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new Date()));
            writer.println("=" .repeat(60));
            writer.println();
            
            int gameCount = 1;
            for (GameRecord record : history) {
                if (record != null) {
                    writer.println("Game #" + gameCount++);
                    writer.println(record.toDetailedString());
                    writer.println("-".repeat(60));
                }
            }
            
            PlayerStatistics stats = calculateStatistics(username);
            writer.println();
            writer.println("SUMMARY STATISTICS:");
            writer.println(stats.toDetailedString());
            
            System.out.println(" History exported to: " + filename);
            
        } catch (IOException e) {
            System.err.println(" Error exporting history: " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Unexpected error exporting history: " + e.getMessage());
        }
    }
    
    public void clearHistory() {
        File file = new File(HISTORY_DIR, HISTORY_FILE);
        
        if (file.exists()) {
            try {
                // Create final backup before deletion
                createBackup(file);
                
                if (file.delete()) {
                    System.out.println(" History cleared successfully");
                } else {
                    System.err.println(" Failed to clear history file");
                }
            } catch (SecurityException e) {
                System.err.println(" Security error clearing history: " + e.getMessage());
            }
        } else {
            System.out.println("ℹ No history file found");
        }
    }
    
    public int getTotalGamesPlayed() {
        try {
            return loadHistory().size();
        } catch (IOException e) {
            System.err.println(" Error counting total games: " + e.getMessage());
            return 0;
        }
    }
    
    public List<LeaderboardEntry> getLeaderboard(String gameType, int limit) {
        if (gameType == null || gameType.trim().isEmpty()) {
            System.err.println(" Invalid game type");
            return new ArrayList<>();
        }
        
        if (limit <= 0) {
            limit = 10; // Default limit
        }
        
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        
        try {
            List<GameRecord> allHistory = loadHistory();
            
            for (GameRecord record : allHistory) {
                if (record != null && gameType.equalsIgnoreCase(record.getGameType())) {
                    String player = record.getPlayerName();
                    int score = record.getScore();
                    
                    if (score < 0) {
                        continue; // Skip negative scores
                    }
                    
                    boolean found = false;
                    for (LeaderboardEntry entry : leaderboard) {
                        if (entry.getPlayerName().equals(player)) {
                            if (score > entry.getScore()) {
                                entry.setScore(score);
                            }
                            found = true;
                            break;
                        }
                    }
                    
                    if (!found) {
                        leaderboard.add(new LeaderboardEntry(player, score, gameType));
                    }
                }
            }
            
            // Sort by score (descending)
            leaderboard.sort((a, b) -> b.getScore() - a.getScore());
            
            // Limit results
            if (leaderboard.size() > limit) {
                leaderboard = leaderboard.subList(0, limit);
            }
            
        } catch (IOException e) {
            System.err.println(" Error loading leaderboard: " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Unexpected error loading leaderboard: " + e.getMessage());
        }
        
        return leaderboard;
    }
    
    public void displayLeaderboard(String gameType, int limit) {
        System.out.println("\n=== " + gameType.toUpperCase() + " LEADERBOARD ===");
        
        try {
            List<LeaderboardEntry> leaderboard = getLeaderboard(gameType, limit);
            
            if (leaderboard.isEmpty()) {
                System.out.println("No games played yet for " + gameType);
            } else {
                System.out.println("Rank | Player          | Score");
                System.out.println("-----|-----------------|-------");
                
                for (int i = 0; i < leaderboard.size(); i++) {
                    LeaderboardEntry entry = leaderboard.get(i);
                    System.out.printf("%4d | %-15s | %6d\n", 
                        i + 1, entry.getPlayerName(), entry.getScore());
                }
            }
        } catch (Exception e) {
            System.err.println(" Error displaying leaderboard: " + e.getMessage());
        }
        
        System.out.println("================================\n");
    }
    
    // Validate file integrity
    public boolean validateHistoryFile() {
        File file = new File(HISTORY_DIR, HISTORY_FILE);
        
        if (!file.exists()) {
            return true; // No file is valid
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            
            int count = ois.readInt();
            if (count < 0 || count > MAX_HISTORY_ENTRIES * 2) {
                return false;
            }
            
            for (int i = 0; i < count; i++) {
                Object obj = ois.readObject();
                if (!(obj instanceof GameRecord)) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

class PlayerStatistics {
    private String playerName;
    private int totalGames;
    private int totalScore;
    private int averageScore;
    private int mathGames;
    private int memoryGames;
    private int logicGames;
    private int abdefenderGames;
    
    public PlayerStatistics(String playerName, int totalGames, int totalScore,
                          int averageScore, int mathGames, int memoryGames,
                          int logicGames, int abdefenderGames) {
        this.playerName = playerName;
        this.totalGames = Math.max(0, totalGames);
        this.totalScore = Math.max(0, totalScore);
        this.averageScore = Math.max(0, averageScore);
        this.mathGames = Math.max(0, mathGames);
        this.memoryGames = Math.max(0, memoryGames);
        this.logicGames = Math.max(0, logicGames);
        this.abdefenderGames = Math.max(0, abdefenderGames);
    }
    
    @Override
    public String toString() {
        return String.format(
            "Total: %d games | Avg Score: %d | Math: %d | Memory: %d | Logic: %d | AB: %d",
            totalGames, averageScore, mathGames, memoryGames, logicGames, abdefenderGames
        );
    }
    
    public String toDetailedString() {
        return String.format(
            "Player: %s\n" +
            "Total Games: %d\n" +
            "Total Score: %d\n" +
            "Average Score: %d\n" +
            "Math Games: %d\n" +
            "Memory Games: %d\n" +
            "Logic Games: %d\n" +
            "AB Defender Games: %d",
            playerName, totalGames, totalScore, averageScore,
            mathGames, memoryGames, logicGames, abdefenderGames
        );
    }
}

class LeaderboardEntry {
    private String playerName;
    private int score;
    @SuppressWarnings("unused")
    private String gameType;
    
    public LeaderboardEntry(String playerName, int score, String gameType) {
        this.playerName = playerName;
        this.score = Math.max(0, score);
        this.gameType = gameType;
    }
    
    public String getPlayerName() { return playerName; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = Math.max(0, score); }
}