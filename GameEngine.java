
/**
 * Controls player movement, coins, clues, and hidden treasure logic.
 */
public class GameEngine {

    private final Board board;

    private int playerRow;
    private int playerCol;

    private int exitRow;
    private int exitCol;

    private int treasureRow;
    private int treasureCol;

    private int coins;

    private boolean clueFound;
    private boolean treasureFound;

    // Cell type constants.
    private static final int FLOOR = 0;
    private static final int WALL = 1;
    private static final int COIN = 2;
    private static final int CLUE_COIN = 3;
    private static final int EXIT = 5;
    private static final int PLAYER = 6;
    private static final int TREASURE = 7;

    /**
     * Creates the game engine for the selected maze.
     *
     * @param board maze board
     */
    public GameEngine(Board board) {

        this.board = board;

        coins = 0;
        clueFound = false;
        treasureFound = false;

        findPlayer();
        findExit();
        findTreasure();
    }

    /**
     * Finds the player's starting position.
     */
    private void findPlayer() {

        for (int r = 0; r < Board.ROWS; r++) {

            for (int c = 0; c < Board.COLUMNS; c++) {

                if (board.getCell(r, c) == PLAYER) {

                    playerRow = r;
                    playerCol = c;
                    return;
                }
            }
        }
    }

    /**
     * Finds the exit position.
     */
    private void findExit() {

        for (int r = 0; r < Board.ROWS; r++) {

            for (int c = 0; c < Board.COLUMNS; c++) {

                if (board.getCell(r, c) == EXIT) {

                    exitRow = r;
                    exitCol = c;
                    return;
                }
            }
        }
    }

    /**
     * Finds the hidden treasure position.
     */
    private void findTreasure() {

        treasureRow = -1;
        treasureCol = -1;

        for (int r = 0; r < Board.ROWS; r++) {

            for (int c = 0; c < Board.COLUMNS; c++) {

                if (board.getCell(r, c) == TREASURE) {

                    treasureRow = r;
                    treasureCol = c;
                    return;
                }
            }
        }
    }

    /**
     * Returns the riddle associated with the treasure's location.
     *
     * @return level-specific treasure riddle
     */
    public String getRiddle() {

        // Level 1: Treasure in the top-right corner.
        if (treasureRow == 0 && treasureCol == 9) {
            return "\"I have no wings, yet I sit above the ground.\n"
                 + "I have no voice, yet I point toward the edge.\n"
                 + "Seek the place where the beginning meets the end,\n"
                 + "And where left becomes right.\"";
        }

        // Level 2: Treasure in the lower-left area.
        if (treasureRow == 3 && treasureCol == 1) {
            return "\"Where the first footsteps fade beneath the stone,\n"
                 + "A quiet corner guards what was never shown.\n"
                 + "Stay low, where shadows gather and paths grow thin;\n"
                 + "Seek the side where every journey begins.\"";
        }

        // Level 3: Treasure in the middle-right area.
        if (treasureRow == 2 && treasureCol == 7) {
            return "\"I am neither the dawn nor the end of the way.\n"
                 + "I rest where the maze leans toward the setting day.\n"
                 + "Find the heart that drifts to the right,\n"
                 + "And uncover what hides out of sight.\"";
        }

        return "The treasure is hidden somewhere in this maze. "
             + "Explore carefully!";
    }

    /**
     * Moves the player if the destination is available.
     *
     * @param dRow change in row
     * @param dCol change in column
     */
    public void movePlayer(int dRow, int dCol) {

        int targetRow = playerRow + dRow;
        int targetCol = playerCol + dCol;

        int targetCell = board.getCell(targetRow, targetCol);

        // Prevent movement into walls or outside the maze.
        if (targetCell == WALL || targetCell == -1) {
            return;
        }

        // Treasure cannot be collected before finding the clue.
        if (targetCell == TREASURE && !clueFound) {
            return;
        }

        // Collect regular coins and clue coins.
        if (targetCell == COIN || targetCell == CLUE_COIN) {
            coins++;
        }

        // Record when the clue is discovered.
        if (targetCell == CLUE_COIN) {
            clueFound = true;
        }

        // Record when the treasure is discovered.
        if (targetCell == TREASURE) {
            treasureFound = true;
        }

        // Count the successful movement.
        board.stepCounter.increaseSteps();

        // Replace the player's previous position with floor.
        board.setCell(playerRow, playerCol, FLOOR);

        // Update the player's position.
        playerRow = targetRow;
        playerCol = targetCol;

        // Draw the player at the new position.
        board.setCell(playerRow, playerCol, PLAYER);
    }

    /**
     * Checks whether the player has found the clue.
     *
     * @return true if the clue has been found
     */
    public boolean isClueFound() {
        return clueFound;
    }

    /**
     * Checks whether the player has found the treasure.
     *
     * @return true if the treasure has been found
     */
    public boolean isTreasureFound() {
        return treasureFound;
    }

    /**
     * Checks whether the player is standing at the exit.
     *
     * @return true if the player is at the exit
     */
    public boolean isAtExit() {
        return playerRow == exitRow && playerCol == exitCol;
    }

    /**
     * Checks whether the player has completed the level.
     *
     * @return true if the treasure is found and the player reaches the exit
     */
    public boolean playerWins() {
        return isAtExit() && treasureFound;
    }

    /**
     * Gets the current number of steps.
     *
     * @return number of successful movements
     */
    public int getSteps() {
        return board.stepCounter.getSteps();
    }

    /**
     * Gets the current number of collected coins.
     *
     * @return number of collected coins
     */
    public int getCoins() {
        return coins;
    }

    /**
     * Calculates the current score using steps and collected coins.
     *
     * @return {@code (steps * -1) + (coins * 5)}
     */
    public int getScore() {
        return (getSteps() * -1) + (coins * 5);
    }
}
