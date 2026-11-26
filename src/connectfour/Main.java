
package connectfour;

import connectfour.views.ConnectFour;
import javax.swing.SwingUtilities;

/**
 * Application entry point for the Connect Four game.
 */
public final class Main {

	private Main() {
	}

    /**
	 * Starts the Connect Four application on Swing's event dispatch thread.
	 *
	 * @param args command-line arguments (unused)
	 */
	public static void main(String[] args) {
	    SwingUtilities.invokeLater(() -> new ConnectFour().setVisible(true));
	}
}
