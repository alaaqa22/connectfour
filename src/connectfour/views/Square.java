
package connectfour.views;

import connectfour.models.Player;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * The square represents a slot in the game board
 * @author 
 */
@SuppressWarnings("serial")
public class Square extends JPanel {
    
    /**
     * The player (Machine or Human) currently playing in this slot, if any. 
     * (The slot may be empty)
     */
    private Player player;
    
    /**
     * To determine if this hole is among the four holes formed by the winning 
     * player or not
     */
    private boolean winLine;
    
    /**
     * The winner player
     */
    private Player winner;
    
    // The colors
    private Color playerColor;
    private Color machineColor;
    private Color boardColor;
    
    /**
     * The constructor
     * 
     * @param player the current player
     * @param winLine the hole status
     */
    public Square(Player player, boolean winLine) {
   
        this.player = player;
        this.winLine = winLine;
        
        playerColor = Color.RED;
        machineColor = Color.YELLOW;
        boardColor = Color.BLUE;
    }
    
    /**
     * Gets The player (Machine or Human) currently playing
     * @return the current player
     */
    public Player getPlayer() {
        return player;
    }
    
    /**
     * Sets The player (Machine or Human) currently playing 
     * 
     * @param player current player
     */
    public void setPlayer(Player player) {
        this.player = player;
    }
    
    /**
     * Gets the hole status {true} if the hole formed is among the
     * four holes formed by the winning player , else {false}
     * @return winLine hole status
     */
    public boolean getWinLine() {
        return winLine;
    }
    
    /**
     * @param winLine represents the hole status {true} if the hole formed
     *  is among the four holes formed by the winning player , else false
     */
    public void setWinLine(boolean winLine) {
        this.winLine = winLine;
    }
    
    /**
     * Gets the winner player
     * 
     * @return the winner player
     */
    public Player getWinner() {
        return winner;
    }
    
    /**
     * Sets the winner player
     * @param winner the winner player
     */
    public void setWinner(Player winner) {
        this.winner = winner;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Area corner = new Area(new Rectangle2D.Double(0, 0, getWidth(),
                    getHeight()));
            corner.subtract(new Area(new RoundRectangle2D.Double(3, 3,
                    getWidth() - 6, getHeight() - 6, getWidth() - 6,
                    getHeight() - 6)));
            g2.setColor(boardColor);
            g2.fill(corner);

            switch (player) {
                case HUMAN:
                    g2.setColor(playerColor);
                    break;
                case MACHINE:
                    g2.setColor(machineColor);
                    break;
                default:
                    g2.setColor(Color.WHITE);
                    break;
            }

            if (!winLine) {
                g2.fillOval(3, 3, getWidth() - 6, getHeight() - 6);
            } else {
                if (winner == Player.HUMAN) {
                    g2.setColor(playerColor);
                } else if (winner == Player.MACHINE) {
                    g2.setColor(machineColor);
                }

                g2.setStroke(new BasicStroke(20));
                g2.drawOval(13, 13, getWidth() - 26, getHeight() - 26);

                g2.setColor(Color.BLACK);
                g2.fillOval(23, 23, getWidth() - 46, getHeight() - 46);
            }
        } finally {
            g2.dispose();
        }
    }
}
