
package connectfour.controllers;

import connectfour.views.ConnectFour;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JComboBox;

/**
 * Class represents the event when change the JComboBox
 * @author 
 */
@SuppressWarnings("unchecked")
public class ComboBoxAction implements ActionListener {

    /**
     * Invoked when an action occurs.
     * @param e
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        JComboBox<String> comboBox = (JComboBox<String>) e.getSource();
        ConnectFour.level = comboBox.getSelectedIndex() + 1;
    }
}
