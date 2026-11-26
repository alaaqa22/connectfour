package connectfour.models;

import java.util.Objects;

/**
 * One-based board coordinates, with row 1 at the bottom of the grid.
 */
public class Coordinates2D {

    /**
     * The one-based row, counted from the bottom of the board.
     */
    public final int row;
    
    /**
     * The one-based column, counted from the left of the board.
     */
    public final int col;
    
    /**
     * The constructor 
     * 
     * @param row one-based row, counted from the bottom
     * @param col one-based column, counted from the left
     */
    public Coordinates2D(int row, int col) {
        this.row = row;
        this.col = col;
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Coordinates2D)) {
            return false;
        }
        Coordinates2D coordinates = (Coordinates2D) other;
        return row == coordinates.row && col == coordinates.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
