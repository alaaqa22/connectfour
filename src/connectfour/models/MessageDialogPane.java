
package connectfour.models;

import java.awt.event.ActionEvent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.Timer;

/**
 * Displays short-lived informational dialogs for the game UI.
 */
public final class MessageDialogPane {
	
	private MessageDialogPane() {
        throw new UnsupportedOperationException("Illegal"
                + " call of utility constructor.");
    }

    /**
     * Show a message to the user as of a dialog window that disappears in 
     * a matter of seconds
     * 
     * @param message The message that appears to the user in the dialog window
     */
    public static void show(String message) {
        JOptionPane optionPane = new JOptionPane(message,
        		JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(null, "Message");
        Timer timer = new Timer(1000, (ActionEvent e) -> {
            dialog.setVisible(false);
        });
        timer.start();
        dialog.setVisible(true);
    }
}
