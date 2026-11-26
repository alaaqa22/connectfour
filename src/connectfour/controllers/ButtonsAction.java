
package connectfour.controllers;

import connectfour.models.MessageDialogPane;
import connectfour.models.Player;
import connectfour.views.ConnectFour;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Class represents the event of the controller buttons
 * @author alaaqasem
 */
public class ButtonsAction implements ActionListener {
    
    /**
     * Invoked when an action occurs.
     * @param e
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        JButton button = (JButton) e.getSource();
        
        JFrame frame = ((JFrame) ((JPanel) button.getParent())
        		.getRootPane().getParent());
        
        switch(button.getName()) {
            case "newGame":
                cancelMachineMove();
                ConnectFour.newGame();
                break;
            case "changeFirstPlayer":
                cancelMachineMove();
                changeStartPlayer(frame);
                break;
            case "exitGame":
                exitGame(frame);
                break;
            default:
                break;
        }
    }
    
    /**
     * Exit Game
     * @param frame
     */
    public void exitGame(JFrame frame) {
        cancelMachineMove();
        if (ConnectFour.human != null && ConnectFour.human.isAlive()) {
            ConnectFour.human.interrupt();
        }
        frame.dispose();
        System.exit(0);
    }

    private void cancelMachineMove() {
        if (ConnectFour.machine != null && ConnectFour.machine.isAlive()) {
            ConnectFour.machine.interrupt();
        }
    }
    
    /**
     * Change the first player. (player or machine)
     * @param frame
     */
    public void changeStartPlayer(JFrame frame) {
        switchFirstPlayer();
        MessageDialogPane.show("Player Changed");
        ConnectFour.newGame();
    }
    
    /**
     * Changing the player who starts playing first 
     * if the player is the first is the player then it is changed to
     *  the machine,if the first player is the machine it is 
     *  changed to the player
     */
    private void switchFirstPlayer() {
        if (ConnectFour.firstPlayer == Player.HUMAN) {
            ConnectFour.firstPlayer = Player.MACHINE;
        } else {
            ConnectFour.firstPlayer = Player.HUMAN;
        }
    }
}
