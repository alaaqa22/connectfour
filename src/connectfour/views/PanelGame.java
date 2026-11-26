
package connectfour.views;

import connectfour.controllers.MouseAction;
import connectfour.models.GameBoard;
import connectfour.models.Player;
import java.awt.GridLayout;
import javax.swing.JPanel;

/**
 * The PanelGame is a panel that uses a layout grid to
 * display the playing slots.
 * @author
 */
@SuppressWarnings("serial")
public class PanelGame extends JPanel {

    /**
     * The constructor
     */
    public PanelGame() {
        init();
    }
    
    /**
     * Initialize the components, set the panel layout manager, and fill the 
     * panel grids with other panels each representing a slot
     */
    private void init() {
        setLayout(new GridLayout(GameBoard.ROWS, GameBoard.COLS));
        fillPanel();
    }
    
    /**
     * Fill the panel representing the game board with panels representing 
     * the playing slots
     * - Each panel is also stored in an array to deal with in order to update 
     * the game board.
     * - Initialize the Event Mouse Listener panel mouse to receive 
     * the player's clicks.
     */
    private void fillPanel() {  
        for (int i = 0; i < GameBoard.ROWS; i++) {
            for (int j = 0; j < GameBoard.COLS; j++) {
                Square square = new Square(Player.NOTILE, false);
                square.setOpaque(true);
                square.addMouseListener(new MouseAction());
                add(square);
                ConnectFour.squares[i][j] = square;
            }
        }
    } 
}
