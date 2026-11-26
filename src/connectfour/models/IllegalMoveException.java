package connectfour.models;

/**
 * Indicates that a move cannot be made in the current game state.
 */
@SuppressWarnings("serial")
public class IllegalMoveException extends IllegalStateException {
	
    /**
     * The constructor
     * @param msg explanation of why the move is illegal
     */
    IllegalMoveException(String msg) {
        super(msg);
    }
}