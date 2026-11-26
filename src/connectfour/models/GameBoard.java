package connectfour.models;

import java.util.ArrayList;
import java.util.Collection;


/**
 * Mutable state and move/search logic for a Connect Four match.
 */
public class GameBoard implements Board {

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 7;

    private static final int WIN_SCORE = 5_000_000;
    
    private int lastMove = -1;

    private int lastRow = -1;
    
    private int level;
    
    private Player firstPlayer;
    private Player lastPlayer;
    
    private Player[][] board = new Player[ROWS][COLS];
    
    /**
     * The constructor 
     * 
     * @param player the start player
     * @param level the game level
     */
    public GameBoard(Player player, int level) {
        firstPlayer = player;
        lastPlayer = firstPlayer;
        setBoard();
        this.level = validateLevel(level);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Player getFirstPlayer() {
        return firstPlayer;
    }

    /**
     * Sets the machine search depth.
     * 
     * @param level search depth, from {@value #MIN_LEVEL} to
     *        {@value #MAX_LEVEL}
     * @throws IllegalArgumentException if the depth is outside the supported
     *         range
     */
    @Override
    public void setLevel(int level) {
        this.level = validateLevel(level);
    }

    private static int validateLevel(int level) {
        if (level < MIN_LEVEL || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Level must be between "
                    + MIN_LEVEL + " and " + MAX_LEVEL + ".");
        }
        return level;
    }

    /**
     * Sets the empty starting board with points
     */
    private void setBoard() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                board[i][j] = Player.NOTILE;
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameBoard move(int col) throws IllegalArgumentException,
        IllegalMoveException {

        if (col <= 0 || col > COLS) {
            throw new IllegalArgumentException("The column must be between 1 "
                    + "and " + COLS + ".");
        } else if (isGameOver()) {
            throw new IllegalMoveException("The game is already over.");
        } else if (!isAllowed(col - 1)) {
            throw new IllegalMoveException("That column is full.");
        } else if ((lastMove == -1 && firstPlayer != Player.HUMAN)
                || (lastMove != -1 && lastPlayer != Player.MACHINE)) {
            throw new IllegalMoveException("It is not the human's turn.");
        } else {
            makeMove(col - 1, Player.HUMAN);
            return this;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameBoard machineMove() throws InterruptedException {
        checkInterrupted();
        if ((lastMove == -1 && firstPlayer != Player.MACHINE)
                || (lastMove != -1 && lastPlayer != Player.HUMAN)) {
            throw new IllegalStateException("It is not the machine's turn.");
        }
        Node treeNode = createGameTree();
        int column = getBestMove(treeNode);
        checkInterrupted();
        if (column < 0 || column >= COLS) {
            throw new IllegalStateException("No legal machine move found.");
        }
        makeMove(column, Player.MACHINE);
        return this;
    }

    /**
     * Selects the legal root move with the highest minimax score.
     *
     * @param treeNode root of the generated search tree
     * @return zero-based column index, or {@code COLS} if no move exists
     * @throws InterruptedException if the search thread is interrupted
     */
    private int getBestMove(Node treeNode) throws InterruptedException {
        int bestValue = getBestValue(treeNode, level, true);
        for (int column = 0; column < COLS; column++) {
            Node child = treeNode.getChildren()[column];
            if (child != null && child.getBoardValue() == bestValue) {
                return column;
            }
        }
        return COLS;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isGameOver() {
        return getWinner() != null || isTie();
    }

    /**
     * Checks whether the game ended in a draw, Either one 
     * player has won or there is a tie and all slots are 
     * filled with tiles
     * 
     * @return{@code true} if there is no winner and the
     *  the board is full
     */
    private boolean isTie() {
        return getWinner() == null && isBoardFull();
    }

    /**
     * Checks if the board is full, if there is no empty slot
     * 
     * @return{@code true} if and only if there is no empty slot
     */
    private boolean isBoardFull() {
        for (int col = 0; col < COLS; col++) {
            if (board[0][col] == Player.NOTILE) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Player getWinner() {
        Player winnerPlayer = getLastPlayer();
        if (isThereFourGroup(winnerPlayer)) {
            return winnerPlayer;
        } else {
            return null;
        }
    }

    /**
     * Check if the board has at least a four group for the
     *  player p in any direction, horizontal,vertical, 
     *  backslash direction or slash direction
     * 
     * @param p the player for him the group is searched
     * @return {@code true} if the player has a connected group of at least
     *         four pieces
     */
    private boolean isThereFourGroup(Player p) {
        return getHorizontal(p)[2] > 0 || getVertical(p)[2] > 0 
                || getBackSlash(p)[2] > 0 || getSlash(p)[2] > 0;
    }

    /**
     * Gets the player who played last
     * 
     * @return the last player
     */
    private Player getLastPlayer() {
        return lastPlayer;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<Coordinates2D> getWitness() throws IllegalStateException {
        if (getWinner() == null) {
            throw new IllegalStateException("Error!: the game"
                    + " is not finished yet.");
        }
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        for (int[] direction : directions) {
            Collection<Coordinates2D> witness =
                    getWitnessInDirection(direction[0], direction[1]);
            if (!witness.isEmpty()) {
                return witness;
            }
        }
        throw new IllegalStateException("Winner has no connected four-piece line.");
    }

    /**
     * Finds four connected pieces containing the most recent move.
     *
     * @param rowStep row movement for this direction
     * @param colStep column movement for this direction
     * @return the winning four coordinates, or an empty collection
     */
    private Collection<Coordinates2D> getWitnessInDirection(int rowStep,
            int colStep) {
        ArrayList<Coordinates2D> line = new ArrayList<>();
        Player winner = getWinner();
        int row = lastRow - rowStep;
        int col = lastMove - colStep;
        while (isOnBoard(row, col) && board[row][col] == winner) {
            line.add(new Coordinates2D(ROWS - row, col + 1));
            row -= rowStep;
            col -= colStep;
        }
        java.util.Collections.reverse(line);
        int winningIndex = line.size();
        line.add(new Coordinates2D(ROWS - lastRow, lastMove + 1));
        row = lastRow + rowStep;
        col = lastMove + colStep;
        while (isOnBoard(row, col) && board[row][col] == winner) {
            line.add(new Coordinates2D(ROWS - row, col + 1));
            row += rowStep;
            col += colStep;
        }
        if (line.size() < CONNECT) {
            return java.util.Collections.emptyList();
        }
        int start = Math.max(0, Math.min(winningIndex - CONNECT + 1,
                line.size() - CONNECT));
        return new ArrayList<>(line.subList(start, start + CONNECT));
    }

    private boolean isOnBoard(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Player getSlot(int row, int column) {
        return board[row][column];
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Board clone() {
        GameBoard b = new GameBoard(firstPlayer, level);
        b.lastMove = lastMove;
        b.lastRow = lastRow;
        b.lastPlayer = lastPlayer;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                b.board[i][j] = this.board[i][j];
            }
        }
        return  b;
    }

    /**
     * Creates the game tree in the depth equal to level
     *
     * @return the head of the tree after creation the tree
     */
    private Node createGameTree() throws InterruptedException {
        GameBoard cloneBoard = (GameBoard) this.clone();
        Node root = new Node(cloneBoard);
        createSubTree(root, level);
        return root;
    }
    
    /**
     * Builds legal future positions, alternating machine and human moves.
     *
     * @param node root of the subtree to expand
     * @param depth number of remaining plies
     * @throws InterruptedException if the search thread is interrupted
     */
    private void createSubTree(Node node, int depth)
            throws InterruptedException {
        checkInterrupted();
        if (depth == 0 || node.getBoard().isGameOver()) {
            return;
        }
        for (int colmn = 0; colmn < GameBoard.COLS; colmn++) {
            checkInterrupted();
            if (node.getBoard().isAllowed(colmn)) {
                GameBoard temporaryBoard = (GameBoard) node.getBoard().clone();
                temporaryBoard = 
                		temporaryBoard.makeMove(colmn, switchPlayer(depth));
                Node childNode = new Node(temporaryBoard);
                node.getChildren()[colmn] = childNode;
                createSubTree(childNode, depth - 1);
            } else {
                node.addChild(null, colmn);
            }
        }
    }

    /**
     * Returns the player whose move corresponds to a search-tree depth.
     *
     * @param depth remaining plies at the node
     * @return the player to move at that depth
     */
    private Player switchPlayer(int depth) {
        if (level % 2 == 0) {
            if (depth % 2 == 0) {
                return Player.MACHINE;
            } else {
                return Player.HUMAN;
            }
        } else {
            if (depth % 2 == 0) {
                return Player.HUMAN;
            } else {
                return Player.MACHINE;
            }
        }
    }

    /**
     * Checks if the column is full
     * 
     * @param column that will be checked
     * @return {@code true} only and only if the column is full
     */
    private boolean isAllowed(int column) {
        return board[0][column] == Player.NOTILE;
    }

    /**
     * Gets the best value for the machine thread by always 
     * choosing the minimum for the
     * human player and the maximum for the machine thread
     * 
     * @param rootNode represents the root of the tree or the
     *  roots of the inner nodes
     * @param depth of the tree
     * @param maximizingPlayer {@code true} when maximizing the machine score
     * @return the minimax score for this node
     * @throws InterruptedException if the search thread is interrupted
     */
    private int getBestValue(Node rootNode, int depth,
            boolean maximizingPlayer) throws InterruptedException {

        checkInterrupted();
        Player winner = rootNode.getBoard().getWinner();
        if (winner != null) {
            int value = winner == Player.MACHINE
                    ? WIN_SCORE + depth : -WIN_SCORE - depth;
            rootNode.setBoardValue(value);
            return value;
        }
        if (rootNode.getBoard().isTie()) {
            rootNode.setBoardValue(0);
            return 0;
        }
        if (depth == 0) {
            int value = rootNode.getBoard().evaluateBoard(depth);
            rootNode.setBoardValue(value);
            return value;
        }
        if (maximizingPlayer) {
            int maxValue = Integer.MIN_VALUE;
            for (Node childNode : rootNode.getChildren()) {
                checkInterrupted();
                if (childNode == null) {
                    continue;
                }
                int tempValue = Math.max(maxValue, getBestValue(childNode,
                		depth - 1, false));
                if (tempValue > maxValue) {
                    maxValue = tempValue;
                }
            }
            int boardValue = 
            		maxValue + rootNode.getBoard().evaluateBoard(depth);
            rootNode.setBoardValue(boardValue);
            if (depth == level) {
                return maxValue;
            } else {
                return boardValue;
            }

        } else {
            int minValue = Integer.MAX_VALUE;
            for (Node childNode : rootNode.getChildren()) {
                checkInterrupted();
                if (childNode == null) {
                    continue;
                }
                int tempValue = Math.min(minValue, getBestValue(childNode,
                		depth - 1, true));
                if (tempValue < minValue) {
                    minValue = tempValue;
                }
            }

            int boardValue = 
            		minValue + rootNode.getBoard().evaluateBoard(depth);
            rootNode.setBoardValue(boardValue);

            return boardValue;
        }
    }

    private static void checkInterrupted() throws InterruptedException {
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Machine move was cancelled.");
        }
    }

    /**
     * Makes the move for the MachineThread or the human 
     * in the determined column
     * 
     * @param column in which the movement happens
     * @param player that moves
     * @return the board on which the movement happened
     */
    private GameBoard makeMove(int column, Player player) {
        int row = ROWS - 1;
        while (board[row][column] != Player.NOTILE) {
            row--;
        }
        board[row][column] = player;
        lastMove = column;
        lastRow = row;
        lastPlayer = player;
        return this;
    }

    /**
     * Evaluate the board
     * 
     * @return the Board value
     */
    private int getP() {
        return (50 + evaluatePForMachine(getVertical(Player.MACHINE)) 
               + evaluatePForMachine(getHorizontal(Player.MACHINE))
               + evaluatePForMachine(getBackSlash(Player.MACHINE)) 
               + evaluatePForMachine(getSlash(Player.MACHINE)))
               - (evaluatePForHuman(getVertical(Player.HUMAN)) 
               + evaluatePForHuman(getHorizontal(Player.HUMAN))
               + evaluatePForHuman(getBackSlash(Player.HUMAN)) 
               + evaluatePForHuman(getSlash(Player.HUMAN)));
    }
    

    /**
     * Calculates the number of groups of length 2, 3, 4 in 
     * the Slash diagonal
     * direction for the determined player, so it stores the
     *  number of groups of
     * length 2 in index 0 and the number of groups of length
     *  3 in index 2 and for
     * groups of length 4 in index 2
     * 
     * @param player the player for whom the groups are calculated
     * @return the array contains the group numbers
     */
    private int[] getSlash(Player player) {
        final int gruppTypNumber = 3;
        int[] numberOfGrupps = new int[gruppTypNumber];
        int gruppSize = 0;
        final int diagNumber = Board.COLS + Board.ROWS - 1;
        for (int diag = 0; diag < diagNumber; diag++) {
            int row = Math.min(diag, ROWS - 1);
            int column = Math.max(0, diag - Board.ROWS + 1);
            while (row >= 0 && column < COLS) {
                if (board[row][column] == player && (row != 0 
                		&& column != COLS - 1)) {
                    gruppSize++;
                    row--;
                    column++;
                } else {
                    if ((column == COLS - 1 || row == 0) 
                    		&& board[row][column] == player) {
                        gruppSize++;
                    }
                    if (gruppSize >= CONNECT) {
                        numberOfGrupps[2]++;
                        gruppSize = gruppSize - CONNECT;
                    }
                    if (gruppSize == CONNECT - 1) {
                        numberOfGrupps[1]++;
                    }
                    if (gruppSize == CONNECT - 2) {
                        numberOfGrupps[0]++;
                    }
                    gruppSize = 0;
                    row--;
                    column++;
                }
            }
        }
        return numberOfGrupps;
    }

    /**
     * Calculates the number of groups of length 2, 3, 4 in 
     * the Backslash diagonal
     * direction for the determined player, so it stores the
     *  number of groups of
     * length 2 in index 0 and the number of groups of length
     *  3 in index 2 and for
     * groups of length 4 in index 2
     * 
     * @param player the player for whom the groups are calculated
     * @return the array contains the group numbers
     */
    private int[] getBackSlash(Player player) {
        final int gruppTypNumber = 3;
        int[] numberOfGrupps = new int[gruppTypNumber];
        int gruppSize = 0;
        final int diagNumber = Board.COLS + Board.ROWS - 1;
        for (int diag = 0; diag < diagNumber; diag++) {
            int row = Math.max(Board.ROWS - 1 - diag, 0);
            int colmn = Math.max(0, diag - Board.ROWS + 1);
            while (row < ROWS && colmn < COLS) {
                if (board[row][colmn] == player && (row != ROWS - 1 
                		&& colmn != COLS - 1)) {
                    gruppSize++;
                    row++;
                    colmn++;
                } else {
                    if ((colmn == COLS - 1 || row == ROWS - 1) 
                            && board[row][colmn] == player) {
                        gruppSize++;
                    }
                    if (gruppSize >= CONNECT) {
                        numberOfGrupps[2]++;
                        gruppSize = gruppSize - CONNECT;
                    }
                    if (gruppSize == CONNECT - 1) {
                        numberOfGrupps[1]++;
                    }
                    if (gruppSize == CONNECT - 2) {
                        numberOfGrupps[0]++;
                    }
                    gruppSize = 0;
                    row++;
                    colmn++;
                }
            }
        }
        return numberOfGrupps;
    }

    /**
     * Calculates the number of groups of length 2, 3, 4 in 
     * the vertical direction
     * for the determined player, so it stores the number of
     *  groups of length 2 in
     * index 0 and the number of groups of length 3 in index
     *  2 and for groups of
     * length 4 in index 2
     * 
     * @param player the player for whom the groups are calculated
     * @return the array contains the group numbers
     */
    private int[] getVertical(Player player) {
        final int gruppTypNumber = 3;
        int[] numberOfGrupps = new int[gruppTypNumber];
        for (int j = 0; j < COLS; j++) {
            int i = 0;
            int gruppSize = 0;
            while (i < ROWS) {
                if (board[i][j] == player && i != ROWS - 1) {
                    gruppSize++;
                    i++;
                } else {
                    if (i == ROWS - 1 && board[i][j] == player) {
                        gruppSize++;
                    }
                    if (gruppSize >= CONNECT) {
                        numberOfGrupps[2]++;
                        gruppSize = gruppSize - CONNECT;
                    }
                    if (gruppSize == CONNECT - 1) {
                        numberOfGrupps[1]++;
                    }
                    if (gruppSize == CONNECT - 2) {
                        numberOfGrupps[0]++;
                    }
                    gruppSize = 0;
                    i++;
                }
            }
        }
        return numberOfGrupps;
    }
    
    /**
     * Calculates the number of groups of length 2, 3, 4 
     * in the horizontal direction
     * for the determined player, so it stores the number 
     * of groups of length 2 in
     * index 0 and the number of groups of length 3 in 
     * index 2 and for groups of
     * length 4 in index 2
     * 
     * @param player the player for whom the groups are calculated
     * @return the array contains the group numbers
     */
    private int[] getHorizontal(Player player) {
        final int gruppTypNumber = 3;
        int[] numberOfGrupps = new int[gruppTypNumber];
        for (int i = 0; i < 6; i++) {
            int j = 0;
            int gruppSize = 0;
            while (j < 7) {
                if (board[i][j] == player && j != 6) {
                    gruppSize++;
                    j++;
                } else {
                    if (j == 6 && board[i][j] == player) {
                        gruppSize++;
                    }
                    if (gruppSize >= CONNECT) {
                        numberOfGrupps[2]++;
                        gruppSize = gruppSize - CONNECT;
                    }
                    if (gruppSize == 3) {
                        numberOfGrupps[1]++;
                    }
                    if (gruppSize == 2) {
                        numberOfGrupps[0]++;
                    }
                    gruppSize = 0;
                    j++;
                }
            }
        }

        return numberOfGrupps;
    }

    private int evaluatePForMachine(int[] arr) {
        return (arr[0] + arr[1] * 4 + arr[2] * 5000);
    }

    private int evaluatePForHuman(int[] arr) {
        return (arr[0] + arr[1] * 4 + arr[2] * 500000);
    }

    /**
     * Calculates the number of tiles for the determined player
     *  in the column 1
     * until 5, in indices 2 through 5 stores the number of 
     * tiles in the index that
     * equals to the column number it does not store in the 
     * first and last indices
     * of the array
     * 
     * @param player the player for whom the tiles number in the 
     * columns are calculated
     * @return array that contains the number of the tiles 
     * dependent on columns
     *         number and indices
     */
    private int[] getNumberofTiles(Player player) {
        int[] numberOfTiles = new int[Board.COLS];
        for (int colmn = 0; colmn < Board.COLS; colmn++) {
            for (int row = 0; row < Board.ROWS; row++) {
                if (board[row][colmn] == player) {
                    numberOfTiles[colmn]++;
                }
            }
        }
        return numberOfTiles;
    }

    /**
     * Calculate the total value for the board
     * 
     * @param depth represents the depth of the tree
     * @return the total value of board
     */
    private int evaluateBoard(int depth) {

        return getP() + getR(depth) + getQ(getNumberofTiles(Player.MACHINE),
                getNumberofTiles(Player.HUMAN));
    }

    /**
     * Calculate the Q value according to the formula
     * 
     * @param machine array that contains the information for the MachineThread
     * @param human   array that contains the information for the MachineThread
     * @return the Q value
     */
    private int getQ(int[] machine, int[] human) {
        return ((machine[1] + 2 * machine[2] + 3 * machine[3] + 2 
        		* machine[4] + machine[5]) - (human[1] + 2 * human[2] 
        				+ 3 * human[3] + 2 * human[4] + human[5]));
    }

    /**
     * Cets R equal 5000000 if and only if the MachineThread  can win with
     *  one move
     * 
     * @param depth depth represents the depth of the tree at which the
     *  board is rated
     * @return 5000000 if and only if MachineThread can win with one move
     *  else zero
     */
    private int getR(int depth) {
        int rValue = 0;
        if (depth == level - 1) {
            int[] horizontalGrupp = getHorizontal(Player.MACHINE);
            int[] verticalGrupp = getVertical(Player.MACHINE);
            int[] backSlashGrupp = getBackSlash(Player.MACHINE);
            int[] slashGrupp = getSlash(Player.MACHINE);
            if (horizontalGrupp[2] > 0 || verticalGrupp[2] > 0 
            		|| backSlashGrupp[2] > 0 || slashGrupp[2] > 0) {
                rValue = 5000000;
            }
        }
        return rValue;
    }
   
   /**
    * @return the board as a string
    */
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            for (int colmn = 0; colmn < COLS; colmn++) {
                if (colmn == COLS - 1) {
                    stringBuilder.append(board[row][colmn].c);
                } else {
                    stringBuilder.append(board[row][colmn].c + " ");
                }
            }
            stringBuilder.append("\n");
        }
        return stringBuilder.toString();
    }   
}