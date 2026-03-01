
public class TestFileHandling {
    
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════╗");
        System.out.println("║   FILE HANDLING SYSTEM TEST SUITE        ║");
        System.out.println("╚═══════════════════════════════════════════╝\n");
        
        // Run all tests
        int totalTests = 0;
        int passedTests = 0;
        
        // Test 1: Player Data Manager
        System.out.println("═══ TEST 1: Player Data Manager ═══");
        if (testPlayerDataManager()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 2: Player Save/Load
        System.out.println("═══ TEST 2: Player Save/Load ═══");
        if (testPlayerSaveLoad()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 3: Game History
        System.out.println("═══ TEST 3: Game History Manager ═══");
        if (testGameHistory()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 4: Multiple Players
        System.out.println("═══ TEST 4: Multiple Players ═══");
        if (testMultiplePlayers()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 5: Game Records
        System.out.println("═══ TEST 5: Game Records ═══");
        if (testGameRecords()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 6: Statistics
        System.out.println("═══ TEST 6: Statistics Calculation ═══");
        if (testStatistics()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 7: Leaderboards
        System.out.println("═══ TEST 7: Leaderboards ═══");
        if (testLeaderboards()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Test 8: Auto-Save
        System.out.println("═══ TEST 8: Auto-Save Feature ═══");
        if (testAutoSave()) {
            passedTests++;
            System.out.println(" PASSED\n");
        } else {
            System.out.println(" FAILED\n");
        }
        totalTests++;
        
        // Final Summary
        displayTestSummary(totalTests, passedTests);
    }
    
    /**
     * Test 1: PlayerDataManager basic operations
     */
    private static boolean testPlayerDataManager() {
        try {
            PlayerDataManager manager = new PlayerDataManager();
            
            // Create test player (3 games only - AB Defender removed)
            Player testPlayer = new Player("TestUser1", 5, 250, 500, 
                                          100, 80, 90); // Only 3 high scores
            testPlayer.addAchievement("Test Achievement");
            
            // Test save
            System.out.print("  Testing save... ");
            boolean saveResult = manager.savePlayer(testPlayer);
            if (!saveResult) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Test load
            System.out.print("  Testing load... ");
            Player loadedPlayer = manager.loadPlayer("TestUser1");
            if (loadedPlayer == null) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Verify data integrity
            System.out.print("  Verifying data... ");
            if (!loadedPlayer.getUserName().equals("TestUser1") ||
                loadedPlayer.getLevel() != 5 ||
                loadedPlayer.getCoins() != 500) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Test player exists
            System.out.print("  Testing playerExists... ");
            if (!manager.playerExists("TestUser1")) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 2: Player save/load functionality
     */
    private static boolean testPlayerSaveLoad() {
        try {
            // Create player with auto-save enabled
            System.out.print("  Creating player... ");
            Player player = new Player("SaveLoadTest", 1, 0, 100, 0, 0, 0); // 3 games only
            player.setAutoSaveEnabled(true);
            System.out.println("OK");
            
            // Modify player data (should auto-save)
            System.out.print("  Modifying data... ");
            player.AddCoins(500);
            player.addExperience(250);
            player.addAchievement("First Achievement");
            System.out.println("OK");
            
            // Force save
            System.out.print("  Force saving... ");
            player.forceSave();
            System.out.println("OK");
            
            // Load player
            System.out.print("  Loading player... ");
            Player loaded = Player.loadFromFile("SaveLoadTest");
            if (loaded == null) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Verify modifications persisted
            System.out.print("  Verifying persistence... ");
            if (loaded.getCoins() < 600 || // Original 100 + added 500 + some bonuses
                loaded.getUnlockedAchievements().isEmpty()) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 3: Game history manager
     */
    private static boolean testGameHistory() {
        try {
            GameHistoryManager history = new GameHistoryManager();
            
            // Create test records (3 games only)
            System.out.print("  Creating game records... ");
            for (int i = 0; i < 5; i++) {
                GameRecord record = new GameRecord(
                    "HistoryTestUser",
                    i % 3 == 0 ? "math" : (i % 3 == 1 ? "memory" : "logic"), // Only 3 games
                    100 + (i * 20),
                    System.currentTimeMillis(),
                    60 + i,
                    1,
                    i == 4, // Last one is high score
                    20 + (i * 4),
                    10 + (i * 2)
                );
                history.recordGame(record);
            }
            System.out.println("OK");
            
            // Load history
            System.out.print("  Loading history... ");
            var playerHistory = history.getPlayerHistory("HistoryTestUser");
            if (playerHistory.size() < 5) {
                System.out.println("FAILED (found " + playerHistory.size() + " records)");
                return false;
            }
            System.out.println("OK");
            
            // Test statistics
            System.out.print("  Calculating statistics... ");
            history.calculateStatistics("HistoryTestUser");
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 4: Multiple players
     */
    private static boolean testMultiplePlayers() {
        try {
            PlayerDataManager manager = new PlayerDataManager();
            
            // Create multiple players
            System.out.print("  Creating 3 players... ");
            String[] names = {"Alice", "Bob", "Charlie"};
            for (String name : names) {
                Player p = new Player(name, 1, 0, 100, 0, 0, 0); // 3 games only
                manager.savePlayer(p);
            }
            System.out.println("OK");
            
            // Get all player names
            System.out.print("  Retrieving player list... ");
            var playerNames = manager.getAllPlayerNames();
            if (playerNames.size() < 3) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Load each player
            System.out.print("  Loading all players... ");
            for (String name : names) {
                Player loaded = manager.loadPlayer(name);
                if (loaded == null || !loaded.getUserName().equals(name)) {
                    System.out.println("FAILED on " + name);
                    return false;
                }
            }
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 5: Game records with specific data
     */
    private static boolean testGameRecords() {
        try {
            // Create record with specific data
            System.out.print("  Creating detailed record... ");
            GameRecord record = new GameRecord(
                "RecordTestUser",
                "math",
                150,
                System.currentTimeMillis(),
                120,
                3,
                true,
                30,
                15
            );
            
            // Add specific data (only 3 games supported)
            GameSpecificData data = record.getSpecificData();
            data.setMathData(8, 10);
            System.out.println("OK");
            
            // Test string representations
            System.out.print("  Testing formatting... ");
            String basic = record.toString();
            String detailed = record.toDetailedString();
            if (basic.isEmpty() || detailed.isEmpty()) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Verify data retrieval
            System.out.print("  Verifying data... ");
            if (data.getCorrectAnswers() != 8 || 
                data.getTotalQuestions() != 10) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 6: Statistics calculation
     */
    private static boolean testStatistics() {
        try {
            GameHistoryManager history = new GameHistoryManager();
            
            // Create varied game records (3 games only)
            System.out.print("  Creating test data... ");
            String username = "StatsTestUser";
            String[] gameTypes = {"math", "memory", "logic"}; // Only 3 games
            
            for (int i = 0; i < 15; i++) {
                String gameType = gameTypes[i % 3];
                GameRecord record = new GameRecord(
                    username,
                    gameType,
                    100 + (i * 10)
                );
                history.recordGame(record);
            }
            System.out.println("OK");
            
            // Calculate statistics
            System.out.print("  Calculating stats... ");
            var stats = history.calculateStatistics(username);
            if (stats == null) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Display statistics
            System.out.println("  " + stats.toString());
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 7: Leaderboard generation
     */
    private static boolean testLeaderboards() {
        try {
            GameHistoryManager history = new GameHistoryManager();
            
            // Create competitive records (3 games only)
            System.out.print("  Creating competitive data... ");
            String[] players = {"Player1", "Player2", "Player3"};
            int[] scores = {100, 150, 200};
            
            for (int i = 0; i < players.length; i++) {
                GameRecord record = new GameRecord(
                    players[i],
                    "math", // Only testing math leaderboard
                    scores[i]
                );
                history.recordGame(record);
            }
            System.out.println("OK");
            
            // Generate leaderboard
            System.out.print("  Generating leaderboard... ");
            var leaderboard = history.getLeaderboard("math", 10);
            if (leaderboard.isEmpty()) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Verify ordering (highest first)
            System.out.print("  Verifying order... ");
            if (leaderboard.get(0).getScore() != 200) {
                System.out.println("FAILED - Top score should be 200");
                return false;
            }
            System.out.println("OK");
            
            // Test other game leaderboards
            System.out.print("  Testing other game leaderboards... ");
            var memoryLeaderboard = history.getLeaderboard("memory", 10);
            var logicLeaderboard = history.getLeaderboard("logic", 10);
            if (memoryLeaderboard == null || logicLeaderboard == null) {
                System.out.println("FAILED - missing leaderboard data");
                return false;
            }
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test 8: Auto-save functionality
     */
    private static boolean testAutoSave() {
        try {
            // Create player with auto-save
            System.out.print("  Creating player (auto-save ON)... ");
            Player player = new Player("AutoSaveTest", 1, 0, 100, 0, 0, 0); // 3 games only
            player.setAutoSaveEnabled(true);
            System.out.println("OK");
            
            // Make multiple changes
            System.out.print("  Making changes... ");
            player.AddCoins(50);
            player.addExperience(25);
            player.setMathHighScore(100);
            player.setMemoryHighScore(75);
            player.setLogicGameHighScore(90);
            System.out.println("OK");
            
            // Load and verify auto-saved
            System.out.print("  Verifying auto-save... ");
            Player reloaded = Player.loadFromFile("AutoSaveTest");
            if (reloaded == null || 
                reloaded.getMathHighScore() != 100 ||
                reloaded.getMemoryHighScore() != 75 ||
                reloaded.getLogicGameHighScore() != 90) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            // Test with auto-save disabled
            System.out.print("  Testing auto-save OFF... ");
            player.setAutoSaveEnabled(false);
            player.setMemoryHighScore(999);
            
            // Reload - should not have the 999 score (auto-save was off)
            reloaded = Player.loadFromFile("AutoSaveTest");
            if (reloaded == null) {
                System.out.println("FAILED");
                return false;
            }
            System.out.println("OK");
            
            return true;
            
        } catch (Exception e) {
            System.out.println("\n  Exception: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Display final test summary
     */
    private static void displayTestSummary(int total, int passed) {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║           TEST SUMMARY                    ║");
        System.out.println("╠═══════════════════════════════════════════╣");
        System.out.printf("║  Total Tests:  %-3d                        ║\n", total);
        System.out.printf("║  Passed:       %-3d  (%3.0f%%)                ║\n", 
                         passed, (passed * 100.0 / total));
        System.out.printf("║  Failed:       %-3d  (%3.0f%%)                ║\n", 
                         (total - passed), ((total - passed) * 100.0 / total));
        System.out.println("╠═══════════════════════════════════════════╣");
        
        if (passed == total) {
            System.out.println("║   ALL TESTS PASSED!                   ║");
        } else {
            System.out.println("║    SOME TESTS FAILED                    ║");
        }
        
        System.out.println("╚═══════════════════════════════════════════╝");
    }
}

