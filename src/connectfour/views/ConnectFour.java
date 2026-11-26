
package connectfour.views;

import connectfour.models.HumanThread;
import connectfour.models.MachineThread;
import connectfour.models.Coordinates2D;
import connectfour.models.GameBoard;
import connectfour.models.MessageDialogPane;
import connectfour.models.Player;
import java.awt.Dimension;
import javax.swing.GroupLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.LayoutStyle.ComponentPlacement;

/**
 * This class is the main window in which you display all the game content,
 * the Game Board, and the controls buttons
 * @author 
 */
@SuppressWarnings("serial")
public class ConnectFour extends JFrame {

    /**
     * Array to store the panels that represent the game board slots.
     */
    public static Square[][] squares;
    
    /**
     * The player who plays first (machine or human)
     */
    public static Player firstPlayer;
    
    /**
     * It was the game board from which all the functions of 
     * the game will be run
     */
    public static GameBoard game;
    
    /**
     * This panel represents the game board on which the game slots will appear
     */
    public static JPanel panelGame;
    
    /**
     * Game difficulty level
     */
    public static int level;
    
    /**
     * Thread for running functions when the machine turn is in play
     */
    public static MachineThread machine;
    
    /**
     * Thread for running functions when the human turn is in play
     */
    public static HumanThread human;
    
    /**
     * The constructor
     */
    public ConnectFour() {
    	
        // initialize variables
        initVariables();
        
        // initialize components
        init();
    }
    
    /**
     * Initializing variables with initial values
     */
    private void initVariables() {
        squares = new Square[GameBoard.ROWS][GameBoard.COLS]; 
        firstPlayer = Player.HUMAN;
        level = 4;
        machine = new MachineThread();
        human = new HumanThread();
        // Create new Game
        newGame();
    }
    
    /**
     * Initialize the frame components
     * Create the main window (JFrame) and add a panel representing the game 
     * board to it and a panel that holds the buttons for the control.
     * 
     * A GroupLayout organizes the board and controls in the frame.
     */
    private void init() {
    	
        // Initialize the frame properties.
        setTitle("Connect Four");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(720, 700));
        setLocationRelativeTo(null);
        
        // Create the panel that contains the Buttons
        JPanel panelFooter = new PanelFooter();
        
        // Create a game panel that will contain the game board
        panelGame = new PanelGame(); 
        
        // Add panelFooter and panelGame to the JFrame
        GroupLayout panelGameLayout = new GroupLayout(panelGame);
        panelGameLayout.setHorizontalGroup(
            panelGameLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelGameLayout.setVerticalGroup(
            panelGameLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 355, Short.MAX_VALUE)
        );

        GroupLayout panelHeaderLayout = new GroupLayout(panelFooter);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 500, Short.MAX_VALUE)
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(panelFooter, GroupLayout.DEFAULT_SIZE,
            		GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(GroupLayout.Alignment.TRAILING,
            		layout.createSequentialGroup().addGap(5, 5, 5)
            .addComponent(panelGame, GroupLayout.DEFAULT_SIZE,
            		GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addGap(5, 5, 5))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(panelGame, GroupLayout.DEFAULT_SIZE,
                		GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(ComponentPlacement.RELATED)
                .addComponent(panelFooter, GroupLayout.PREFERRED_SIZE,
                		GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
        );
        
    }
    
    /**
     * Initialize the game board and start a new game
     */
    public static void newGame() {
        ConnectFour.game = new GameBoard(ConnectFour.firstPlayer, level);
        ConnectFour.machine = new MachineThread();
        if (ConnectFour.game.getFirstPlayer() == Player.MACHINE) {
            ConnectFour.machine.start();
        }
        
        if (panelGame != null) {
            updateBoard();
            panelGame.repaint();
        }
    }
    
    /**
     * Update the game board by redrawing the board and drawing its contents.
     * (drawing the squares filled by the player, the machine, 
     *  and the empty squares)
     */
    public static void updateBoard() {
        for (int i = 0; i < GameBoard.ROWS; i++) {
            for (int j = 0; j < GameBoard.COLS; j++) {
                squares[i][j].setWinLine(false);
                squares[i][j].setPlayer(ConnectFour.game.getSlot(i, j));
            }
        }
        panelGame.repaint();
    }
    
    /**
     * Checking the state of the game If it Over, getting winning player, 
     * whether it is a human or a machine, and the four slots that he formed 
     * are drawn in a different color.
     * and a message appears showing who is the winner.
     * In the event of a tie the winner is not present, nothing extra is drawn
     * and only a tie message is shown.
     */
    public static void checkGame() {
        if (ConnectFour.game.isGameOver()) {
            showResult(ConnectFour.game);
            if (ConnectFour.game.getWinner() != null) {
                drawWinner(ConnectFour.game.getWitness().toArray(),
                		ConnectFour.game.getWinner());
            }
        }
        panelGame.repaint();
    }
    
    /**
     * Draw the four-squares line on the game board for the winner
     * with special colors
     * 
     * @param cd An array of coordinates containing the coordinates 
     *           of the winning line's squares.
     *           It is used to paint the four slots in a
     *           different color
     * @param winner The winner, who may be the machine or the human, 
     *               uses who draws the four slots, 
     *               in its own color (the machine or the human).
     */
    private static void drawWinner(Object[] cd, Player winner) {
        for (int i = 0; i < GameBoard.CONNECT; i++) {
            Coordinates2D coordinates2D = (Coordinates2D) cd[i];
            ConnectFour.squares[GameBoard.ROWS - coordinates2D.row]
            		[coordinates2D.col - 1].setWinner(winner);
            ConnectFour.squares[GameBoard.ROWS - coordinates2D.row]
            		[coordinates2D.col - 1].setWinLine(true);
        }
    }
    
    /**
     * Show the final result When the game is over, the result could be
     * a human win, a machine win, or a tie.
     * The message is shown as dialog window and automatically disappears 
     * after seconds
     * 
     * @param game Represents the game board.
     */
    private static void showResult(GameBoard game) {
        if (game.getWinner() == null) {
            MessageDialogPane.show("draw");
        } else if (game.getWinner() == Player.HUMAN) {
            MessageDialogPane.show("Congratulations! You won.");
        } else {
            MessageDialogPane.show("Sorry! Machine wins.");
        }
    }
}
