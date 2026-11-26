package connectfour.models;

/**
 * A node in the machine player's game-search tree.
 */
public class Node {
    private Node[] children = new Node[Board.COLS];
    private int boardValue;
    private GameBoard board;
    
    /**
     * The first constructor to initialize the GameBoard
     *
     * @param board game position represented by this node
     */
    public Node(GameBoard board) {
        this.board = board;
    }  
    
    /**
     * Checks if the Node has children
     *    
     * @return {@code true} if and only if the node has a child at least
     */
    public boolean hasChildren() {
        for (Node child : children) {
            if (child != null) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Returns the position stored in this node.
     *
     * @return the board that is saved in the node
     */
    public GameBoard getBoard() {
    	return board;
    }
    
    /**
     * Sets the child node in the index i
     * 
     * @param ch child node
     * @param i child index
     */
    public void addChild(Node ch, int i) {
        children[i] = ch;
    }
    
    /**
     * Returns this node's child positions, indexed by column.
     *
     * @return the children array
     */
    public Node[] getChildren() {
        return children;
    }
    
    /**
     * Sets the minimax score for this node.
     * 
     * @param value score assigned by the search
     */
    public void setBoardValue(int value) {
        this.boardValue = value;
    }
    
    /**
     * Returns the minimax score assigned to this node.
     *
     * @return board score
     */
    public int getBoardValue() {
        return boardValue;
    }
}
    
