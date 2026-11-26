
package connectfour.models;
import connectfour.views.ConnectFour;
import javax.swing.SwingUtilities;

/**
 * Thread for running functions when the human turn is in play
 * @author 
 */
public class HumanThread extends Thread {

    private int col;
    
    /**
     * Default constructor
     */
    public HumanThread() {
    }
    
    /**
     * Constructor to initialize the column number clicked by the player
     * @param col the column
     */
    public HumanThread(int col) {
        this.col = col;
    }

    @Override
    public void run() {
        GameBoard game = ConnectFour.game;
        boolean exception = false;
        try {
            game.move(col);
        } catch (IllegalMoveException | IllegalArgumentException ex) {
            exception = true;
            SwingUtilities.invokeLater(() ->
                    MessageDialogPane.show(ex.getMessage()));
        }
        
        if (!exception) {
            SwingUtilities.invokeLater(() -> {
                if (isInterrupted() || ConnectFour.game != game
                        || ConnectFour.human != this) {
                    return;
                }
                ConnectFour.updateBoard();
                ConnectFour.checkGame();
                if (!game.isGameOver()) {
                    ConnectFour.machine = new MachineThread();
                    ConnectFour.machine.start();
                }
            });
        }
    }
}
