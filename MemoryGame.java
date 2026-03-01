// 
import java.util.Scanner;

public class MemoryGame extends Game {
    // Attributes
    private Card[][] gameBoard;
    private int matchedPairs;
    private int totalPairs;
    private Card firstSelectedCard;
    private Card secondSelectedCard;
    private int attempts;
    private int gridSize;
    
    // NEW: GUI mode flag
    private boolean guiMode = false;
    
    // Constructor
    public MemoryGame(String gameName, int timeLimit) {
        super(gameName, timeLimit);
        this.gridSize = 4; 
        this.totalPairs = (gridSize * gridSize) / 2;
        this.matchedPairs = 0;
        this.attempts = 0;
        this.firstSelectedCard = null;
        this.secondSelectedCard = null;
        initializeBoard();
    }
    
    // Constructor with custom grid size
    public MemoryGame(String gameName, int timeLimit, int gridSize) {
        super(gameName, timeLimit);
        if (gridSize < 2 || gridSize % 2 != 0) {
            throw new IllegalArgumentException("Grid size must be even and at least 2");
        }
        this.gridSize = gridSize;
        this.totalPairs = (gridSize * gridSize) / 2;
        this.matchedPairs = 0;
        this.attempts = 0;
        this.firstSelectedCard = null;
        this.secondSelectedCard = null;
        initializeBoard();
    }
    
    // NEW: Set GUI mode
    public void setGuiMode(boolean guiMode) {
        this.guiMode = guiMode;
    }
    
    public boolean isGuiMode() {
        return guiMode;
    }
    
    // Getters
    public Card[][] getGameBoard() {
        return gameBoard;
    }
    
    public int getMatchedPairs() {
        return matchedPairs;
    }
    
    public int getTotalPairs() {
        return totalPairs;
    }
    
    public Card getFirstSelectedCard() {
        return firstSelectedCard;
    }
    
    public Card getSecondSelectedCard() {
        return secondSelectedCard;
    }
    
    public int getAttempts() {
        return attempts;
    }
    
    public int getGridSize() {
        return gridSize;
    }
    
    // NEW: Get card at position (safe access for GUI)
    public Card getCardAt(int row, int col) {
        if (row < 0 || row >= gridSize || col < 0 || col >= gridSize) {
            return null;
        }
        return gameBoard[row][col];
    }
    
    // NEW: Check if waiting for second card (GUI needs this)
    public boolean isWaitingForSecondCard() {
        return firstSelectedCard != null && secondSelectedCard == null;
    }
    
    // NEW: Check if both cards selected (GUI needs this)
    public boolean hasTwoCardsSelected() {
        return firstSelectedCard != null && secondSelectedCard != null;
    }
    
    // Setters with validation
    public void setGameBoard(Card[][] gameBoard) {
        this.gameBoard = gameBoard;
    }
    
    public void setMatchedPairs(int matchedPairs) {
        if (matchedPairs < 0 || matchedPairs > totalPairs) {
            throw new IllegalArgumentException("Matched pairs must be between 0 and " + totalPairs);
        }
        this.matchedPairs = matchedPairs;
    }
    
    public void setTotalPairs(int totalPairs) {
        if (totalPairs <= 0) {
            throw new IllegalArgumentException("Total pairs must be positive");
        }
        this.totalPairs = totalPairs;
    }
    
    public void setAttempts(int attempts) {
        if (attempts < 0) {
            throw new IllegalArgumentException("Attempts cannot be negative");
        }
        this.attempts = attempts;
    }
    
    // Behaviors
    public void initializeBoard() {
        gameBoard = new Card[gridSize][gridSize];
        String[] values = {"A", "B", "C", "D", "E", "F", "G", "H"};
        
        // Create pairs
        String[] allValues = new String[gridSize * gridSize];
        for (int i = 0; i < totalPairs; i++) {
            allValues[i * 2] = values[i % values.length];
            allValues[i * 2 + 1] = values[i % values.length];
        }
        
        // Shuffle
        shuffleArray(allValues);
        
        // Place cards on board
        int index = 0;
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                gameBoard[row][col] = new Card(allValues[index], row, col);
                index++;
            }
        }
    }
    
    private void shuffleArray(String[] array) {
        for (int i = array.length - 1; i > 0; i--) {
            int index = (int) (Math.random() * (i + 1));
            String temp = array[index];
            array[index] = array[i];
            array[i] = temp;
        }
    }
    
    // MODIFIED: GUI-safe card selection
    public void selectCard(int row, int col) {
        // Array bounds validation
        if (row < 0 || row >= gridSize || col < 0 || col >= gridSize) {
            throw new IllegalArgumentException("Invalid card position: (" + row + "," + col + ")");
        }
        
        // Null check for gameBoard
        if (gameBoard == null) {
            throw new IllegalStateException("Game board not initialized");
        }
        
        // Array index safety
        if (row >= gameBoard.length || col >= gameBoard[row].length) {
            throw new ArrayIndexOutOfBoundsException("Invalid board access");
        }
        
        Card selectedCard = gameBoard[row][col];
        
        if (selectedCard == null) {
            throw new IllegalStateException("Card not found at position (" + row + "," + col + ")");
        }
        
        // CRITICAL: Can't select already matched or revealed cards
        if (selectedCard.isMatched() || selectedCard.isRevealed()) {
            return;
        }
        
        // CRITICAL: Can't select same card twice
        if (selectedCard == firstSelectedCard) {
            return;
        }
        
        if (firstSelectedCard == null) {
            // First card selection
            firstSelectedCard = selectedCard;
            firstSelectedCard.flipCard();
            
            // GUI will handle visual update based on card state
            
        } else if (secondSelectedCard == null) {
            // Second card selection
            secondSelectedCard = selectedCard;
            secondSelectedCard.flipCard();
            attempts++;
            
            // GUI will handle visual update
            // checkMatch() should be called IMMEDIATELY after this
            // Then GUI should handle the result
        }
    }
    
    // MODIFIED: Returns match result, doesn't auto-flip back (GUI handles timing)
    public boolean checkMatch() {
        if (firstSelectedCard == null || secondSelectedCard == null) {
            return false;
        }
        
        boolean isMatch = firstSelectedCard.equals(secondSelectedCard);
        
        if (isMatch) {
            // Mark as matched
            firstSelectedCard.setMatched(true);
            secondSelectedCard.setMatched(true);
            matchedPairs++;
            updateScore(20); // Points for match
            
            if (!guiMode) {
                System.out.println("✅ Match found!");
            }
            
            // IMPORTANT: Clear selections immediately after match
            firstSelectedCard = null;
            secondSelectedCard = null;
            
            if (isBoardCompleted()) {
                endGame();
            }
        } else {
            if (!guiMode) {
                System.out.println("❌ No match");
            }
            // DON'T flip back here - GUI will handle with Timer
            // DON'T clear selections here - GUI needs them for animation
        }
        
        return isMatch;
    }
    
    // MODIFIED: Public method for GUI to call after delay
    public void flipCardsBack() {
        if (firstSelectedCard != null && !firstSelectedCard.isMatched()) {
            firstSelectedCard.flipCard();
        }
        if (secondSelectedCard != null && !secondSelectedCard.isMatched()) {
            secondSelectedCard.flipCard();
        }
        firstSelectedCard = null;
        secondSelectedCard = null;
    }
    
    // NEW: Force reset selections (if GUI gets stuck)
    public void resetSelections() {
        if (firstSelectedCard != null && !firstSelectedCard.isMatched()) {
            firstSelectedCard.setRevealed(false);
        }
        if (secondSelectedCard != null && !secondSelectedCard.isMatched()) {
            secondSelectedCard.setRevealed(false);
        }
        firstSelectedCard = null;
        secondSelectedCard = null;
    }
    
    public void calculateScore() {
        int baseScore = getCurrentScore();
        int timeBonus = (getTimeLimit() > 0 && !checkGameOver()) ? 100 : 0;
        int efficiencyBonus = (attempts > 0) ? (matchedPairs * 50) / attempts : 0;
        
        int finalScore = baseScore + timeBonus + efficiencyBonus;
        setCurrentScore(finalScore);
        
        if (!guiMode) {
            System.out.println("======= MEMORY GAME RESULTS =======");
            System.out.println("Pairs Matched: " + matchedPairs + "/" + totalPairs);
            System.out.println("Attempts: " + attempts);
            System.out.println("Efficiency: " + (attempts > 0 ? (matchedPairs * 100) / attempts : 0) + "%");
            System.out.println("Final Score: " + finalScore);
            System.out.println("===================================");
        }
    }
    
    public boolean isBoardCompleted() {
        return matchedPairs == totalPairs;
    }
    
    public void displayMemoryGameGUI() {
        System.out.println("\n=== MEMORY GAME BOARD (" + gridSize + "x" + gridSize + ") ===");
        System.out.print("   ");
        for (int col = 0; col < gridSize; col++) {
            System.out.print(col + "   ");
        }
        System.out.println();
        for (int row = 0; row < gridSize; row++) {
            System.out.print(row + " ");
            for (int col = 0; col < gridSize; col++) {
                Card card = gameBoard[row][col];
                if (card.isMatched()) {
                    System.out.print("[✓] ");
                } else if (card.isRevealed()) {
                    System.out.print("[" + card.getValue() + "] ");
                } else {
                    System.out.print("[?] ");
                }
            }
            System.out.println();
        }
        System.out.println("\nPairs Found: " + matchedPairs + "/" + totalPairs);
        System.out.println("Attempts: " + attempts);
        System.out.println("Score: " + getCurrentScore());
    }
    
    // Console mode gameplay (unchanged)
    public void playInteractive(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null");
        }
        
        System.out.println("\n🎮 HOW TO PLAY MEMORY GAME:");
        System.out.println("1. Enter row and column numbers (0-" + (gridSize-1) + ")");
        System.out.println("2. Match pairs of cards with same letter");
        System.out.println("3. Type 'quit' to end game early");
        System.out.println("4. You have " + getTimeLimit() + " seconds!");
        
        long startTime = System.currentTimeMillis();
        long timeout = getTimeLimit() > 0 ? getTimeLimit() * 1000L : Long.MAX_VALUE;
        
        try {
            while (!checkGameOver() && (System.currentTimeMillis() - startTime) < timeout) {
                displayMemoryGameGUI();
                
                System.out.println("\n--- SELECT FIRST CARD ---");
                Card card1 = selectCardInteractive(scanner);
                if (card1 == null) break;
                
                displayMemoryGameGUI();
                
                System.out.println("\n--- SELECT SECOND CARD ---");
                Card card2 = selectCardInteractive(scanner);
                if (card2 == null) break;
                
                if (checkMatch()) {
                    System.out.println("✅ Match found! +20 points");
                } else {
                    System.out.println("❌ No match. Cards will flip back.");
                    System.out.println("Showing cards for 2 seconds...");
                    long waitStart = System.currentTimeMillis();
                    while (System.currentTimeMillis() - waitStart < 2000) {
                        // Busy wait for 2 seconds
                    }
                    flipCardsBack();
                }
                
                System.out.println("\n╔═══════════════════════════════╗");
                System.out.println("   Current Score: " + getCurrentScore());
                System.out.println("   Pairs Found: " + matchedPairs + "/" + totalPairs);
                System.out.println("   Attempts: " + attempts);
                System.out.println("╚═══════════════════════════════╝");
                
                System.out.print("Loading next turn");
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 100000; j++) {
                        // Busy wait
                    }
                    System.out.print(".");
                }
                System.out.println();
            }
            
            if (getTimeLimit() > 0 && (System.currentTimeMillis() - startTime) >= timeout) {
                System.out.println("\n⏰ Time's up!");
            }
            
        } catch (Exception e) {
            System.out.println("⚠️ An unexpected error occurred in the game: " + e.getMessage());
        } finally {
            if (!isCompleted()) {
                endGame();
            }
        }
    }
    
    private Card selectCardInteractive(Scanner scanner) {
        int maxAttempts = 3;
        int attempts = 0;
        
        while (attempts < maxAttempts) {
            try {
                System.out.print("Enter row (0-" + (gridSize-1) + ") or 'quit': ");
                String rowInput = scanner.nextLine().trim();
                
                if (rowInput == null || rowInput.isEmpty()) {
                    System.out.println("⚠️ Please enter a value.");
                    attempts++;
                    continue;
                }
                
                if (rowInput.equalsIgnoreCase("quit")) {
                    System.out.println("Game ended by player.");
                    endGame();
                    return null;
                }
                
                System.out.print("Enter column (0-" + (gridSize-1) + ") or 'quit': ");
                String colInput = scanner.nextLine().trim();
                
                if (colInput == null || colInput.isEmpty()) {
                    System.out.println("⚠️ Please enter a value.");
                    attempts++;
                    continue;
                }
                
                if (colInput.equalsIgnoreCase("quit")) {
                    System.out.println("Game ended by player.");
                    endGame();
                    return null;
                }
                
                int row = Integer.parseInt(rowInput);
                int col = Integer.parseInt(colInput);
                
                if (row < 0 || row >= gridSize || col < 0 || col >= gridSize) {
                    System.out.println("❌ Invalid position! Please enter numbers 0-" + (gridSize-1));
                    attempts++;
                    continue;
                }
                
                if (gameBoard == null || row >= gameBoard.length || col >= gameBoard[row].length) {
                    System.out.println("⚠️ Game board error. Please restart game.");
                    return null;
                }
                
                Card selectedCard = gameBoard[row][col];
                
                if (selectedCard == null) {
                    System.out.println("⚠️ Card not found at that position.");
                    attempts++;
                    continue;
                }
                
                if (selectedCard.isMatched()) {
                    System.out.println("⚠️ This card is already matched!");
                    attempts++;
                    continue;
                }
                
                if (selectedCard.isRevealed()) {
                    System.out.println("⚠️ This card is already revealed!");
                    attempts++;
                    continue;
                }
                
                if (selectedCard == firstSelectedCard || selectedCard == secondSelectedCard) {
                    System.out.println("⚠️ This card is already selected!");
                    attempts++;
                    continue;
                }
                
                selectedCard.flipCard();
                System.out.println("✓ Selected: [" + selectedCard.getValue() + "] at (" + row + "," + col + ")");
                return selectedCard;
                
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter valid numbers!");
                attempts++;
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("❌ Invalid position! Game board error.");
                attempts++;
            } catch (Exception e) {
                System.out.println("⚠️ An error occurred: " + e.getMessage());
                attempts++;
            }
        }
        
        System.out.println("⚠️ Too many invalid attempts. Skipping turn.");
        return null;
    }
    
    // Abstract method implementations
    
    @Override
    public void initializeGame() {
        if (!guiMode) {
            System.out.println("Initializing Memory Game...");
        }
        resetGame();
        initializeBoard();
        matchedPairs = 0;
        attempts = 0;
        firstSelectedCard = null;
        secondSelectedCard = null;
        if (!guiMode) {
            System.out.println("Find all " + totalPairs + " matching pairs!");
        }
    }
    
    @Override
    public void startGame() {
        if (!guiMode) {
            System.out.println("Memory Game Started!");
        }
        setPaused(false);
        setRunning(true);
    }
    
    @Override
    public void pauseGame() {
        if (!isCompleted()) {
            setPaused(true);
            setRunning(false);
            if (!guiMode) {
                System.out.println("Memory Game paused.");
            }
        }
    }
    
    @Override
    public void endGame() {
        setCompleted(true);
        setRunning(false);
        calculateScore();
        if (!guiMode) {
            System.out.println("Memory Game completed!");
        }
    }
    
    @Override
    public boolean checkGameOver() {
        return isCompleted() || isBoardCompleted();
    }
    
    // Reset for new game
    public void resetMemoryGame() {
        resetGame();
        initializeBoard();
        matchedPairs = 0;
        attempts = 0;
        firstSelectedCard = null;
        secondSelectedCard = null;
    }
}