package connectfour.models;

import java.util.Collection;
/**
 * The Connect Four game originally published by Milton Bradley (MB) in 1974.
 * The game is also known as Four in a Row, Four in a Line, Lineup Four, Four
 * Wins, or Captain's Mistress.
 * 
 * A human plays against the machine.
 */
public interface Board extends Cloneable {
    
    /**
     * The number of rows of the game grid. Originally 6.
     */
    int ROWS = 6;
    
    /**
     * The number of columns of the game grid. Originally 7.
     */
    int COLS = 7;
    
    /**
     * The number of how many tiles must be lined up to win. Originally 4.
     */
    int CONNECT = 4;
    
    /**
     * Gets the player who should start or already has started the game.
     * 
     * @return The player who makes the initial move.
     */
    Player getFirstPlayer();

    /**
     * Executes a human move by placing a piece in the specified column.
     * This operation updates the current game.
     * 
     * @param col one-based column number where the human piece is placed
     * @return this board after the move.
     * @throws IllegalMoveException The game is already over, or it is not the
     *         the human's turn.
     * @throws IllegalArgumentException if {@code col} is outside 1 through
     *         {@value #COLS}
     */
    Board move(int col) throws  IllegalArgumentException, IllegalMoveException;

    /**
     * Calculates and executes a machine move, updating the current game.
     * 
     * @return this board after the move.
     * @throws IllegalStateException if it is not the machine's turn or no
     *         legal machine move is available
     * @throws InterruptedException {@link Thread#interrupt()} was called on the
     *         executing thread. Thus, the execution stops prematurely.
     */
    Board machineMove() throws InterruptedException;

    /**
     * Sets the skill level of the machine.
     * 
     * @param level machine search depth; implementations may restrict the
     *        supported range
     */
    void setLevel(int level);
    
    /**
     * Checks if game is over. Either one player has won or there is a tie and
     * all slots are filled with tiles.
     *  
     * @return {@code true} if and only if the game is over.
     */
    boolean isGameOver();

    /**
     * Checks if the game state is won.
     * 
     * @return The winner or {@code null} in case of a tie or if the game is
     *         not finished yet.
     */
    Player getWinner();
    
    /**
     * Gets the coordinates of the {@code CONNECT} tiles which are in a line,
     * i.e., a witness of victory. The left lower corner has the smallest
     * coordinates. Should only be called if {@link #getWinner()} returns a
     * value unequal {@code null}. Coordinates are 2-tuples of rows x columns.
     * 
     * The result may not be unique!
     * 
     * @throws IllegalStateException There is no winner available.
     * @return The list of coordinates.
     */
    Collection<Coordinates2D> getWitness();

    /**
     * Gets the content of the slot at the specified coordinates. Either it
     * contains a tile of one of the two players already or it is empty. 
     * 
     * @param row zero-based row index in the game grid
     * @param col zero-based column index in the game grid
     * @return The slot's content.
     */
    Player getSlot(int row, int col);
    
    /**
     * Creates and returns a deep copy of this board.
     * 
     * @return A clone.
     */
    Board clone();

    /**
     * Gets the string representation of this board as row x column matrix. Each
     * slot is represented by one the three chars '.', 'X', or 'O'. '.' means
     * that the slot currently contains no tile. 'X' means that it contains a
     * tile of the human player. 'O' means that it contains a machine tile. In
     * contrast to the rows, the columns are whitespace separated.
     * 
     * @return The string representation of the current Connect Four game.
     */
    @Override
    String toString();

}