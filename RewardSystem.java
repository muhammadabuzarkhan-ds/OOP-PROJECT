//
public class RewardSystem {
    // Attributes
    private Player player;
    private int baseReward;
    private int streakBonus;
    private int gameCount;
    private int currentStreak;
    
    // Constants for protection
    private static final int MAX_BASE_REWARD = 1000;
    private static final int MAX_STREAK_BONUS = 500;
    private static final int MAX_POINTS_PER_GAME = 10000;
    private static final int MAX_GAME_COUNT = 1000000;
    private static final int MAX_CURRENT_STREAK = 1000;
    
    // Constructor
    public RewardSystem(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        this.player = player;
        this.baseReward = 10; // Base reward points
        this.streakBonus = 0;
        this.gameCount = 0;
        this.currentStreak = 0;
    }
    
    // Constructor with custom base reward
    public RewardSystem(Player player, int baseReward) {
        this(player);
        if (baseReward <= 0) {
            throw new IllegalArgumentException("Base reward must be positive");
        }
        if (baseReward > MAX_BASE_REWARD) {
            throw new IllegalArgumentException("Base reward cannot exceed " + MAX_BASE_REWARD);
        }
        this.baseReward = baseReward;
    }
    
    // Getters
    public Player getPlayer() {
        return player;
    }
    
    public int getBaseReward() {
        return baseReward;
    }
    
    public int getStreakBonus() {
        return streakBonus;
    }
    
    public int getGameCount() {
        return gameCount;
    }
    
    public int getCurrentStreak() {
        return currentStreak;
    }
    
    // Setters with validation
    public void setPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        this.player = player;
    }
    
    public void setBaseReward(int baseReward) {
        if (baseReward <= 0) {
            throw new IllegalArgumentException("Base reward must be positive");
        }
        if (baseReward > MAX_BASE_REWARD) {
            throw new IllegalArgumentException("Base reward cannot exceed " + MAX_BASE_REWARD);
        }
        this.baseReward = baseReward;
    }
    
    public void setStreakBonus(int streakBonus) {
        if (streakBonus < 0) {
            throw new IllegalArgumentException("Streak bonus cannot be negative");
        }
        if (streakBonus > MAX_STREAK_BONUS) {
            throw new IllegalArgumentException("Streak bonus cannot exceed " + MAX_STREAK_BONUS);
        }
        this.streakBonus = streakBonus;
    }
    
    public void setGameCount(int gameCount) {
        if (gameCount < 0) {
            throw new IllegalArgumentException("Game count cannot be negative");
        }
        if (gameCount > MAX_GAME_COUNT) {
            throw new IllegalArgumentException("Game count cannot exceed " + MAX_GAME_COUNT);
        }
        this.gameCount = gameCount;
    }
    
    public void setCurrentStreak(int currentStreak) {
        if (currentStreak < 0) {
            throw new IllegalArgumentException("Current streak cannot be negative");
        }
        if (currentStreak > MAX_CURRENT_STREAK) {
            throw new IllegalArgumentException("Current streak cannot exceed " + MAX_CURRENT_STREAK);
        }
        this.currentStreak = currentStreak;
    }
    
    // Behaviors
    
    // Calculate and award reward based on game score and type
    public void calculateGameReward(int score, String gameType) {
        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }
        if (score > 10000) { // Reasonable maximum score
            throw new IllegalArgumentException("Score cannot exceed 10000");
        }
        if (gameType == null || gameType.trim().isEmpty()) {
            throw new IllegalArgumentException("Game type cannot be null or empty");
        }
        
        // Safe increment with bounds checking
        if (gameCount >= MAX_GAME_COUNT) {
            throw new IllegalStateException("Maximum game count reached");
        }
        gameCount++;
        
        if (currentStreak >= MAX_CURRENT_STREAK) {
            resetStreak(); // Reset instead of throwing to maintain gameplay
        }
        currentStreak++;
        
        // Calculate base reward with overflow protection
        int pointsEarned = calculateBaseReward(score, gameType);
        
        // Apply streak bonus
        applyBonus();
        
        // Add bonus points with overflow protection
        pointsEarned = safeAdd(pointsEarned, streakBonus);
        
        // Ensure points don't exceed maximum
        if (pointsEarned > MAX_POINTS_PER_GAME) {
            pointsEarned = MAX_POINTS_PER_GAME;
            System.out.println("⚠️ Points capped at maximum: " + MAX_POINTS_PER_GAME);
        }
        
        // Check level up bonus
        checkLevelBonus();
        
        // Award points to player with overflow protection
        player.AddCoins(pointsEarned);
        player.addExperience(pointsEarned / 2); // Half the coins as XP
        
        // Check for achievements
        checkAchievements(score, gameType);
        
        // Show reward information
        showRewardInfo(pointsEarned);
        
        System.out.println("🎊 Reward Calculation Complete!");
        System.out.println("Total Points Awarded: " + pointsEarned);
    }
    
    // Calculate base reward based on game type and score
    private int calculateBaseReward(int score, String gameType) {
        int points = baseReward;
        
        // Game type multipliers with overflow protection (3 games only)
        switch (gameType.toLowerCase()) {
            case "math":
                points = safeAdd(points, score / 5); // Math games give more points
                break;
            case "memory":
                points = safeAdd(points, score / 10); // Memory games
                break;
            case "logic":
                points = safeAdd(points, score / 3); // Logic puzzles give high rewards
                break;
            default:
                points = safeAdd(points, score / 10); // Default for unknown games
        }
        
        // Bonus for high scores with overflow protection
        if (score > 100) {
            points = safeAdd(points, 20);
        }
        if (score > 200) {
            points = safeAdd(points, 30);
        }
        if (score > 500) {
            points = safeAdd(points, 50);
        }
        
        return points;
    }
    
    // Safe addition with overflow protection
    private int safeAdd(int a, int b) {
        long result = (long) a + (long) b;
        if (result > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        if (result < Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }
        return (int) result;
    }
    
    // Check for level up bonus
    public void checkLevelBonus() {
        int playerLevel = player.getLevel();
        
        // Level milestone bonuses
        if (playerLevel % 5 == 0) {
            int levelBonus = playerLevel * 10;
            // Ensure levelBonus doesn't overflow
            if (levelBonus > MAX_POINTS_PER_GAME) {
                levelBonus = MAX_POINTS_PER_GAME;
            }
            player.AddCoins(levelBonus);
            System.out.println("🎉 Level " + playerLevel + " milestone bonus: +" + levelBonus + " coins!");
            
            // Add achievement
            player.addAchievement("Level " + playerLevel + " Master");
        }
        
        // Every 10 levels get extra bonus
        if (playerLevel % 10 == 0) {
            int specialBonus = playerLevel * 25;
            // Ensure specialBonus doesn't overflow
            if (specialBonus > MAX_POINTS_PER_GAME * 2) {
                specialBonus = MAX_POINTS_PER_GAME * 2;
            }
            player.AddCoins(specialBonus);
            System.out.println("🌟 Special Level " + playerLevel + " bonus: +" + specialBonus + " coins!");
        }
    }
    
    // Apply streak bonus for consecutive games
    public void applyBonus() {
        streakBonus = 0;
        
        if (currentStreak >= 3) {
            streakBonus = 15;
            System.out.println("🔥 3-game streak! +" + streakBonus + " bonus points!");
        }
        
        if (currentStreak >= 5) {
            streakBonus = 30;
            System.out.println("🔥 5-game streak! +" + streakBonus + " bonus points!");
        }
        
        if (currentStreak >= 10) {
            streakBonus = 75;
            System.out.println("🔥 10-game streak! +" + streakBonus + " bonus points!");
            player.addAchievement("Consistent Player");
        }
        
        // Cap streak bonus
        if (streakBonus > MAX_STREAK_BONUS) {
            streakBonus = MAX_STREAK_BONUS;
            System.out.println("⚠️ Streak bonus capped at maximum: " + MAX_STREAK_BONUS);
        }
        
        // Reset streak if it gets too high (to prevent infinite growth)
        if (currentStreak > 15) {
            currentStreak = 1;
            System.out.println("🔄 Streak reset for balance!");
        }
    }
    
    // Reset streak (call when player loses or quits)
    public void resetStreak() {
        if (currentStreak > 0) {
            System.out.println("🔄 Streak reset from " + currentStreak + " games");
        }
        currentStreak = 0;
        streakBonus = 0;
    }
    
    // Check and award achievements based on game performance
        // Check and award achievements based on game performance
    private void checkAchievements(int score, String gameType) {
        // Score-based achievements
        if (score >= 100) {
            player.addAchievement("Centurion");
        }
        if (score >= 250) {
            player.addAchievement("Quarter Master");
        }
        if (score >= 500) {
            player.addAchievement("Half Grandmaster");
        }
        if (score >= 1000) {
            player.addAchievement("Grandmaster");
        }
        
        // Game type specific achievements (3 games only)
        switch (gameType.toLowerCase()) {
            case "math":
                if (score >= 200) {
                    player.addAchievement("Math Wizard");
                }
                break;
            case "memory":
                if (score >= 150) {
                    player.addAchievement("Memory Master");
                }
                break;
            case "logic":
                if (score >= 300) {
                    player.addAchievement("Logic Genius");
                }
                break;
            // AB Defender case removed - no longer supported
        }
        
        // Play count achievements
        if (gameCount >= 10) {
            player.addAchievement("Dedicated Player");
        }
        if (gameCount >= 50) {
            player.addAchievement("Hardcore Gamer");
        }
        if (gameCount >= 100) {
            player.addAchievement("Legendary Player");
        }
    }
    
    // Show reward information to player
    public void showRewardInfo(int pointsEarned) {
        System.out.println("\n=== REWARD SUMMARY ===");
        System.out.println("Player: " + player.getUserName());
        System.out.println("Games Played: " + gameCount);
        System.out.println("Current Streak: " + currentStreak + " games");
        System.out.println("Streak Bonus: +" + streakBonus + " points");
        System.out.println("Total Coins: " + player.getCoins());
        System.out.println("Level: " + player.getLevel());
        System.out.println("XP: " + player.getXp());
        System.out.println("======================\n");
    }
    
    // Get total rewards given to player with overflow protection
    public int getTotalRewardsGiven() {
        // Estimate based on game count and base reward with overflow protection
        long total = (long) gameCount * (long) baseReward;
        if (total > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int) total;
    }
    
    // Award special bonus (for events, daily login, etc.)
    public void awardSpecialBonus(String reason, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Bonus amount must be positive");
        }
        if (amount > MAX_POINTS_PER_GAME * 2) {
            throw new IllegalArgumentException("Bonus amount too large");
        }
        
        player.AddCoins(amount);
        System.out.println("🎁 Special Bonus Awarded!");
        System.out.println("Reason: " + reason);
        System.out.println("Amount: +" + amount + " coins");
        
        showRewardInfo(amount);
    }
    
    // Display reward system status
    public void displayStatus() {
        System.out.println("\n=== REWARD SYSTEM STATUS ===");
        System.out.println("Base Reward: " + baseReward);
        System.out.println("Current Streak: " + currentStreak);
        System.out.println("Total Games: " + gameCount);
        System.out.println("Player Level: " + player.getLevel());
        System.out.println("Player Coins: " + player.getCoins());
        System.out.println("===========================\n");
    }
}
