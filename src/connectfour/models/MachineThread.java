
package connectfour.models;

import connectfour.views.ConnectFour;
import javax.swing.SwingUtilities;

/**
 * Thread for running functions when the machine turn is in play
 * @author 
 */
public class MachineThread extends Thread {

    @Override
    public void run() {
        GameBoard game = ConnectFour.game;
        try {
            game.setLevel(ConnectFour.level);
            game.machineMove();
        } catch (InterruptedException ex) {
            if (!isInterrupted()) {
                SwingUtilities.invokeLater(() ->
                        MessageDialogPane.show(ex.getMessage()));
            }
            return;
        }
        if (isInterrupted()) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            if (!isInterrupted() && ConnectFour.game == game
                    && ConnectFour.machine == this) {
                ConnectFour.updateBoard();
                ConnectFour.checkGame();
            }
        });
    }
}
