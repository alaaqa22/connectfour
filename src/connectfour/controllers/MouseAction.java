
package connectfour.controllers;

import connectfour.models.Coordinates2D;
import connectfour.models.GameBoard;
import connectfour.models.IllegalMoveException;
import connectfour.models.MachineThread;
import connectfour.models.MessageDialogPane;
import connectfour.views.ConnectFour;
import connectfour.views.Square;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

/**
 * Class represents the event of the mouse listener when the player clicks on 
 * a slot in the game board
 * @author 
 */
public class MouseAction implements MouseListener {

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        onClick(e);
    }
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
    
    /**
     * When a player clicks on any slot on the game board or a column, this 
     * method is called
     * 
     * @param e An event which indicates that a mouse action occurred 
     *          in a component.
     */
    private void onClick(MouseEvent e) {
        if (ConnectFour.game.isGameOver() || ConnectFour.machine.isAlive()) {
            return;
        }
        Square square = (Square) e.getSource();
        Coordinates2D pos = getPosition(square);
        if (pos == null) {
            return;
        }
        try {
            ConnectFour.game.move(pos.col);
        } catch (IllegalMoveException | IllegalArgumentException ex) {
            MessageDialogPane.show(ex.getMessage());
            return;
        }

        ConnectFour.updateBoard();
        ConnectFour.checkGame();
        if (!ConnectFour.game.isGameOver()) {
            ConnectFour.machine = new MachineThread();
            ConnectFour.machine.start();
        }
    }
    
    /**
     * This method returns the column and row number that the player clicks 
     * on the game board
     * 
     * @param square Represents a slot of the board game that a player clicked 
     *               on (a panel)
     * @return The coordinates of the slot entered as a Coordinates2D object 
     *         (the coordinates are column number and line number)
     */
    private Coordinates2D getPosition(Square square) {
        for (int i = 0; i < GameBoard.ROWS; i++) {
            for (int j = 0; j < GameBoard.COLS; j++) {
                if (square == ConnectFour.squares[i][j]) {
                    return new Coordinates2D(i + 1, j + 1);
                }
            }
        }
        return null;
    }
}
