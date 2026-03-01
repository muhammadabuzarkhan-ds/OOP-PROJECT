// 

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDataManager {
    private static final String PLAYERS_FILE = "players.dat";
    private static final String PLAYERS_DIR = "player_data";
    private static final String BACKUP_PREFIX = "players_backup_";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB limit
    
    static {
        ensureDirectoryExists();
    }
    
    private static void ensureDirectoryExists() {
        try {
            File dir = new File(PLAYERS_DIR);
            if (!dir.exists()) {
                if (dir.mkdirs()) {
                    System.out.println(" Created player data directory: " + PLAYERS_DIR);
                } else {
                    System.err.println(" Failed to create player data directory");
                }
            }
        } catch (SecurityException e) {
            System.err.println(" Security error creating directory: " + e.getMessage());
        }
    }
    
    public boolean savePlayer(Player player) {
        if (player == null) {
            System.err.println(" Cannot save null player");
            return false;
        }
        
        // Validate player data
        try {
            if (player.getUserName() == null || player.getUserName().trim().isEmpty()) {
                System.err.println(" Invalid player username");
                return false;
            }
            if (player.getLevel() < 1) {
                System.err.println(" Invalid player level: " + player.getLevel());
                return false;
            }
            if (player.getCoins() < 0) {
                System.err.println(" Negative coins: " + player.getCoins());
                return false;
            }
        } catch (Exception e) {
            System.err.println(" Error validating player data: " + e.getMessage());
            return false;
        }
        try {
            List<PlayerData> allPlayers = loadAllPlayers();
            
            // Convert current player to PlayerData
            PlayerData playerData = convertToPlayerData(player);
            
            // Update or add player
            boolean found = false;
            for (int i = 0; i < allPlayers.size(); i++) {
                if (allPlayers.get(i).getUserName().equals(player.getUserName())) {
                    allPlayers.set(i, playerData);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                allPlayers.add(playerData);
            }
            
            // Save all players back to file
            saveAllPlayers(allPlayers);
            
            System.out.println(" Player data saved successfully!");
            return true;
            
        } catch (IOException e) {
            System.err.println(" Error saving player: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println(" Unexpected error saving player: " + e.getMessage());
            return false;
        }
    }
    
    public Player loadPlayer(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.err.println(" Invalid username");
            return null;
        }
        
        try {
            List<PlayerData> allPlayers = loadAllPlayers();
            
            String searchName = username.trim();
            for (PlayerData pd : allPlayers) {
                if (pd.getUserName().equalsIgnoreCase(searchName)) {
                    Player player = convertToPlayer(pd);
                    System.out.println(" Player data loaded successfully!");
                    return player;
                }
            }
            
            System.out.println(" No saved data found for: " + username);
            return null;
            
        } catch (IOException e) {
            System.err.println(" Error loading player: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println(" Unexpected error loading player: " + e.getMessage());
            return null;
        }
    }
    
    private List<PlayerData> loadAllPlayers() throws IOException {
        File file = new File(PLAYERS_DIR, PLAYERS_FILE);
        
        if (!file.exists()) {
            return new ArrayList<>();
        }
        
        // Validate file size before reading
        if (file.length() > MAX_FILE_SIZE) {
            System.err.println(" Player data file too large (" + file.length() + " bytes). Creating backup and starting fresh.");
            createFileBackup(file);
            return new ArrayList<>();
        }
        
        List<PlayerData> players = new ArrayList<>();
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            
            int count = ois.readInt();
            
            // Validate count is reasonable
            if (count < 0 || count > 10000) {
                System.err.println(" Invalid player count in file: " + count);
                throw new IOException("Corrupted player data file");
            }
            
            for (int i = 0; i < count; i++) {
                try {
                    PlayerData pd = (PlayerData) ois.readObject();
                    if (pd != null && pd.getUserName() != null && !pd.getUserName().trim().isEmpty()) {
                        players.add(pd);
                    }
                } catch (ClassNotFoundException e) {
                    System.err.println(" Error reading player data #" + (i+1) + ": " + e.getMessage());
                } catch (Exception e) {
                    System.err.println(" Error processing player data #" + (i+1) + ": " + e.getMessage());
                }
            }
            
        } catch (EOFException e) {
            // Normal end of file - return what was successfully read
            System.out.println("ℹ End of player data file reached");
        } catch (StreamCorruptedException e) {
            System.err.println(" Player data file is corrupted. Creating backup and starting fresh.");
            createFileBackup(file);
            players = new ArrayList<>();
        } catch (InvalidClassException e) {
            System.err.println(" Invalid class in player data file: " + e.getMessage());
            createFileBackup(file);
            players = new ArrayList<>();
        } catch (IOException e) {
            if (e.getMessage() != null && (e.getMessage().contains("invalid stream header") || 
                                          e.getMessage().contains("invalid type code"))) {
                System.err.println(" Player data file is corrupted or empty");
                createFileBackup(file);
                players = new ArrayList<>();
            } else {
                throw e;
            }
        }
        
        return players;
    }
    
    private void saveAllPlayers(List<PlayerData> players) throws IOException {
        File file = new File(PLAYERS_DIR, PLAYERS_FILE);
        File tempFile = new File(PLAYERS_DIR, PLAYERS_FILE + ".tmp");
        
        // Save to temporary file first
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(tempFile)))) {
            
            oos.writeInt(players.size());
            
            for (PlayerData pd : players) {
                if (pd != null) {
                    oos.writeObject(pd);
                }
            }
            
            oos.flush();
        } catch (NotSerializableException e) {
            System.err.println(" PlayerData is not serializable: " + e.getMessage());
            if (tempFile.exists()) {
                tempFile.delete();
            }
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
            createFileBackup(file);
        }
        
        // Rename temp file to main file (atomic operation)
        if (!tempFile.renameTo(file)) {
            throw new IOException("Failed to rename temporary file to " + file.getName());
        }
    }
    
    private void createFileBackup(File originalFile) {
        if (!originalFile.exists()) {
            return;
        }
        
        try {
            String timestamp = String.valueOf(System.currentTimeMillis());
            File backupFile = new File(PLAYERS_DIR, BACKUP_PREFIX + timestamp + ".dat");
            
            try (FileInputStream fis = new FileInputStream(originalFile);
                 FileOutputStream fos = new FileOutputStream(backupFile)) {
                
                byte[] buffer = new byte[4096];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
                System.out.println(" Backup created: " + backupFile.getName());
            }
            
            // Keep only last 3 backups
            cleanupOldBackups(3);
            
        } catch (IOException e) {
            System.err.println(" Could not create backup: " + e.getMessage());
        }
    }
    
    private void cleanupOldBackups(int keepCount) {
        File dir = new File(PLAYERS_DIR);
        File[] backupFiles = dir.listFiles((d, name) -> name.startsWith(BACKUP_PREFIX));
        
        if (backupFiles != null && backupFiles.length > keepCount) {
            java.util.Arrays.sort(backupFiles, (f1, f2) -> {
                try {
                    // Sort by timestamp in filename
                    long ts1 = Long.parseLong(f1.getName().substring(
                        BACKUP_PREFIX.length(), f1.getName().length() - 4));
                    long ts2 = Long.parseLong(f2.getName().substring(
                        BACKUP_PREFIX.length(), f2.getName().length() - 4));
                    return Long.compare(ts1, ts2);
                } catch (NumberFormatException e) {
                    return Long.compare(f1.lastModified(), f2.lastModified());
                }
            });
            
            // Delete oldest backups
            for (int i = 0; i < backupFiles.length - keepCount; i++) {
                if (backupFiles[i].delete()) {
                    System.out.println(" Deleted old backup: " + backupFiles[i].getName());
                }
            }
        }
    }
    
    public boolean restoreFromBackup() {
        File dir = new File(PLAYERS_DIR);
        File[] backupFiles = dir.listFiles((d, name) -> name.startsWith(BACKUP_PREFIX));
        
        if (backupFiles == null || backupFiles.length == 0) {
            System.err.println(" No backup files found");
            return false;
        }
        
        // Find most recent backup
        File latestBackup = null;
        long latestTime = 0;
        
        for (File backup : backupFiles) {
            try {
                String timestampStr = backup.getName().substring(
                    BACKUP_PREFIX.length(), backup.getName().length() - 4);
                long timestamp = Long.parseLong(timestampStr);
                if (timestamp > latestTime) {
                    latestTime = timestamp;
                    latestBackup = backup;
                }
            } catch (NumberFormatException e) {
                // Use file modification time as fallback
                if (backup.lastModified() > latestTime) {
                    latestTime = backup.lastModified();
                    latestBackup = backup;
                }
            }
        }
        
        if (latestBackup == null) {
            System.err.println(" Could not find valid backup");
            return false;
        }
        
        File mainFile = new File(PLAYERS_DIR, PLAYERS_FILE);
        
        try (FileInputStream fis = new FileInputStream(latestBackup);
             FileOutputStream fos = new FileOutputStream(mainFile)) {
            
            byte[] buffer = new byte[4096];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            
            System.out.println(" Data restored from backup: " + latestBackup.getName());
            return true;
            
        } catch (FileNotFoundException e) {
            System.err.println(" Backup file not found: " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.err.println(" Error restoring from backup: " + e.getMessage());
            return false;
        }
    }
        
    
    public boolean deletePlayer(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.err.println(" Invalid username");
            return false;
        }
        
        try {
            List<PlayerData> allPlayers = loadAllPlayers();
            int initialSize = allPlayers.size();
            
            allPlayers.removeIf(pd -> pd.getUserName().equalsIgnoreCase(username.trim()));
            
            if (allPlayers.size() < initialSize) {
                saveAllPlayers(allPlayers);
                System.out.println("Player deleted successfully");
                return true;
            } else {
                System.out.println(" Player not found: " + username);
                return false;
            }
            
        } catch (IOException e) {
            System.err.println(" Error deleting player: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println(" Unexpected error deleting player: " + e.getMessage());
            return false;
        }
    }
    
    public List<String> getAllPlayerNames() {
        try {
            List<PlayerData> allPlayers = loadAllPlayers();
            List<String> names = new ArrayList<>();
            for (PlayerData pd : allPlayers) {
                if (pd != null && pd.getUserName() != null) {
                    names.add(pd.getUserName());
                }
            }
            return names;
        } catch (IOException e) {
            System.err.println(" Error loading player names: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public boolean playerExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        try {
            List<PlayerData> allPlayers = loadAllPlayers();
            return allPlayers.stream()
                .anyMatch(pd -> pd != null && username.equalsIgnoreCase(pd.getUserName()));
        } catch (IOException e) {
            System.err.println(" Error checking player existence: " + e.getMessage());
            return false;
        }
    }
    
    public void displayDataStatistics() {
        System.out.println("\n=== DATA STATISTICS ===");
        
        try {
            List<PlayerData> allPlayers = loadAllPlayers();
            
            System.out.println("Total Players: " + allPlayers.size());
            
            if (!allPlayers.isEmpty()) {
                int maxLevel = 0;
                int totalCoins = 0;
                double totalLevel = 0;
                
                for (PlayerData pd : allPlayers) {
                    if (pd != null) {
                        maxLevel = Math.max(maxLevel, pd.getLevel());
                        totalCoins += pd.getCoins();
                        totalLevel += pd.getLevel();
                    }
                }
                
                System.out.println("Highest Level: " + maxLevel);
                System.out.println("Total Coins in System: " + totalCoins);
                System.out.printf("Average Level: %.1f\n", totalLevel / allPlayers.size());
            }
            
            File file = new File(PLAYERS_DIR, PLAYERS_FILE);
            if (file.exists()) {
                System.out.println("File Size: " + file.length() + " bytes");
            }
            
        } catch (IOException e) {
            System.err.println(" Error reading statistics: " + e.getMessage());
        } catch (Exception e) {
            System.err.println(" Unexpected error reading statistics: " + e.getMessage());
        }
        
        System.out.println("======================\n");
    }
    
    public boolean validatePlayerDataFile() {
        File file = new File(PLAYERS_DIR, PLAYERS_FILE);
        
        if (!file.exists()) {
            return true; // No file is valid
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            
            int count = ois.readInt();
            if (count < 0 || count > 10000) {
                return false;
            }
            
            for (int i = 0; i < count; i++) {
                Object obj = ois.readObject();
                if (!(obj instanceof PlayerData)) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public void repairPlayerDataFile() {
        File file = new File(PLAYERS_DIR, PLAYERS_FILE);
        
        if (!file.exists()) {
            System.out.println("ℹ No player data file to repair");
            return;
        }
        
        System.out.println("🔧 Attempting to repair player data file...");
        
        try {
            createFileBackup(file);
            
            List<PlayerData> allPlayers = loadAllPlayers();
            
            // Remove any invalid entries
            allPlayers.removeIf(pd -> pd == null || pd.getUserName() == null || 
                                   pd.getUserName().trim().isEmpty() || pd.getLevel() < 1);
            
            // Save cleaned data
            saveAllPlayers(allPlayers);
            
            System.out.println(" Player data file repaired. Saved " + allPlayers.size() + " valid players.");
            
        } catch (IOException e) {
            System.err.println(" Error repairing player data file: " + e.getMessage());
        }
    }
    
    // Helper conversion methods - UPDATED to remove AB Defender
    private PlayerData convertToPlayerData(Player player) {
        return new PlayerData(
            player.getUserName(), 
            player.getLevel(), 
            player.getXp(), 
            player.getCoins(),
            player.getMathHighScore(), 
            player.getMemoryHighScore(), 
            player.getLogicGameHighScore(),
            new ArrayList<>(player.getUnlockedAchievements()),
            System.currentTimeMillis()
        );
    }
    
    private Player convertToPlayer(PlayerData pd) {
        Player player = new Player(
            pd.getUserName(), 
            pd.getLevel(), 
            pd.getXp(), 
            pd.getCoins(),
            pd.getMathHighScore(), 
            pd.getMemoryHighScore(), 
            pd.getLogicGameHighScore() // Only 3 games now
        );
        
        for (String achievement : pd.getAchievements()) {
            if (achievement != null) {
                player.addAchievement(achievement);
            }
        }
        
        return player;
    }
}
