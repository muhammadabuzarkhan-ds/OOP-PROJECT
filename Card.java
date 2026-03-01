// 
public class Card {
    // Visual state enum for GUI
    public enum CardState {
        HIDDEN,    // Blue back, no text visible
        REVEALED,  // White, shows value (temporarily)
        MATCHED    // Green, shows value (permanent)
    }
    
    // Attributes
    private String value;
    private boolean isRevealed;
    private boolean isMatched;
    private int row;
    private int column;
    private CardState visualState; // NEW: For GUI state tracking
    
    // Constructor
    public Card(String value, int row, int column) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Card value cannot be null or empty");
        }
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException("Row and column must be non-negative");
        }
        
        this.value = value;
        this.row = row;
        this.column = column;
        this.isRevealed = false;
        this.isMatched = false;
        this.visualState = CardState.HIDDEN; // NEW: Initialize visual state
    }
    
    // Getters
    public String getValue() {
        return value;
    }
    
    public boolean isRevealed() {
        return isRevealed;
    }
    
    public boolean isMatched() {
        return isMatched;
    }
    
    public int getRow() {
        return row;
    }
    
    public int getColumn() {
        return column;
    }
    
    // NEW: Visual state getter for GUI
    public CardState getVisualState() {
        return visualState;
    }
    
    // Setters with validation
    public void setValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Card value cannot be null or empty");
        }
        this.value = value;
    }
    
    public void setRevealed(boolean isRevealed) {
        this.isRevealed = isRevealed;
        // NEW: Auto-update visual state
        if (!isMatched) {
            this.visualState = isRevealed ? CardState.REVEALED : CardState.HIDDEN;
        }
    }
    
    public void setMatched(boolean isMatched) {
        this.isMatched = isMatched;
        // NEW: Auto-update visual state
        if (isMatched) {
            this.isRevealed = true;
            this.visualState = CardState.MATCHED;
        }
    }
    
    // NEW: Direct visual state setter for GUI control
    public void setVisualState(CardState state) {
        this.visualState = state;
        // Keep logical state synchronized
        switch (state) {
            case HIDDEN:
                this.isRevealed = false;
                break;
            case REVEALED:
                this.isRevealed = true;
                break;
            case MATCHED:
                this.isRevealed = true;
                this.isMatched = true;
                break;
        }
    }
    
    public void setRow(int row) {
        if (row < 0) {
            throw new IllegalArgumentException("Row must be non-negative");
        }
        this.row = row;
    }
    
    public void setColumn(int column) {
        if (column < 0) {
            throw new IllegalArgumentException("Column must be non-negative");
        }
        this.column = column;
    }
    
    // Behaviors
    public void flipCard() {
        if (!isMatched) { // Can't flip matched cards
            isRevealed = !isRevealed;
            // NEW: Update visual state
            visualState = isRevealed ? CardState.REVEALED : CardState.HIDDEN;
        }
    }
    
    public void setPosition(int row, int column) {
        setRow(row);
        setColumn(column);
    }
    
    // Check if two cards are equal (same value)
    public boolean equals(Card otherCard) {
        if (otherCard == null) return false;
        return this.value.equals(otherCard.value);
    }
    
    // NEW: Reset card to initial state (useful for GUI reset)
    public void reset() {
        this.isRevealed = false;
        this.isMatched = false;
        this.visualState = CardState.HIDDEN;
    }
    
    @Override
    public String toString() {
        return "Card[" + value + "] at (" + row + "," + column + ") - " +
               (isMatched ? "Matched" : isRevealed ? "Revealed" : "Hidden") +
               " [VisualState: " + visualState + "]";
    }
}