
package connectfour.views;

import connectfour.controllers.ButtonsAction;
import connectfour.controllers.ComboBoxAction;
import java.awt.Dimension;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel containing the game controls and difficulty selector.
 * @author 
 */
@SuppressWarnings("serial")
public class PanelFooter extends JPanel {
    
    /**
     * The constructor
     */
    public PanelFooter() {
        init();
    }
    
    /**
     * Building the panel that represents the bottom bar that contains 
     * the buttons and creating its content
     * 
     * @return The panel that contains the game board
     */
    private void init() {
        
        // Create buttons and configure their properties
        JButton newGameButton = new JButton("New Game");
        newGameButton.setPreferredSize(new Dimension(100, 36));
        newGameButton.setName("newGame");
        newGameButton.setToolTipText("Start a new game.");
        newGameButton.addActionListener(new ButtonsAction());
        
        JButton changeStartPlayerButton = new JButton("Change Start Player");
        changeStartPlayerButton.setPreferredSize(new Dimension(150, 36));
        changeStartPlayerButton.setName("changeFirstPlayer");
        changeStartPlayerButton.setToolTipText(
                "Switch who starts the next game.");
        changeStartPlayerButton.addActionListener(new ButtonsAction());
        
        JButton exitButton = new JButton("Exit Game");
        exitButton.setPreferredSize(new Dimension(100, 36));
        exitButton.setName("exitGame");
        exitButton.setToolTipText("Close the game.");
        exitButton.addActionListener(new ButtonsAction());
        
        // Create a level combobox
        JComboBox<String> levelComboBox = new JComboBox<>();
        levelComboBox.setModel(new DefaultComboBoxModel<>(
                new String[] {"1", "2", "3", "4", "5", "6", "7"}));
        levelComboBox.setSelectedIndex(3);
        levelComboBox.setPreferredSize(new Dimension(60, 36));
        levelComboBox.setToolTipText(
                "Higher AI search depths are stronger but take longer.");
        levelComboBox.addActionListener(new ComboBoxAction());
        JLabel levelLabel = new JLabel("Difficulty:");
        levelLabel.setLabelFor(levelComboBox);
        
        // Add buttons and Level Comboboxes to the panelFooter
        add(levelLabel);
        add(levelComboBox);
        add(newGameButton);
        add(changeStartPlayerButton);
        add(exitButton);
    }
}
