package connectfour.models;

/**
 * Class Player 
 */
public enum Player {
	
	/**
	 * HUMAN Represents the human player
	 * MACHINE Represents the machine player
	 * NOTILE Represents the tie or if the slot is empty
	 */
    HUMAN('X'), MACHINE('O'), NOTILE('.');

	/**
	 * Represents the stone symbol for the player , X for the human
	 * f the slot is empty
	 */
    final char c;
    
    /**
     * The constructor
     * @param c represents the stone symbol for the player , X for the human
     *  O for the machine , . if the slot is empty
     * 
     */
    Player(char c) {
        this.c = c;
    }
    
    /** 
     * @return the stone symbol for the player 
     */
    public char getC() {
        return c;
    }
}