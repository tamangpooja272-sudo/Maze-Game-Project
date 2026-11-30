/**
 * Stores a fixed-size maze grid and its movement counter.
 */
public class Board implements Cloneable {
	static final int COLUMNS = 10;
	static final int ROWS = 6;
	private final int[][] grid;
	/** Counts successful moves made on this board. */
	public StepCounter stepCounter;

	/**
	 * Creates an empty maze board with a zeroed step counter.
	 */
	public Board() {
		this.grid = new int[ROWS][COLUMNS];
		this.stepCounter = new StepCounter();
	}

	/**
	 * Replaces the board's movement counter with a new zeroed counter.
	 */
	public void setStepCounter() {
		stepCounter = new StepCounter();
	}

	/**
	 * Sets a cell when its coordinates are within the board.
	 *
	 * @param row cell row
	 * @param col cell column
	 * @param value cell value
	 */
	public void setCell(int row, int col, int value) {
		if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
			grid[row][col] = value;
		}
	}

	/**
	 * Gets a cell value, or {@code -1} when coordinates are out of bounds.
	 *
	 * @param row cell row
	 * @param col cell column
	 * @return the cell value or {@code -1}
	 */
	public int getCell(int row, int col) {
		if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
			return grid[row][col];
		}
		return -1;
	}

	/**
	 * Creates an independent copy of this board.
	 *
	 * The copy has its own grid and step counter, so changes made while
	 * playing do not affect the original level.
	 *
	 * @return a new board with the same cell values
	 */
	public Board copy() {
		Board copy = new Board();
		for (int r = 0; r < ROWS; r++) {
			for (int c = 0; c < COLUMNS; c++) {
				copy.setCell(r, c, this.grid[r][c]);
			}
		}
		return copy;
	}

	/**
	 * Creates an independent board copy with a fresh step counter.
	 *
	 * @return a copy of this board
	 */
	@Override
	public Board clone() {
		return copy();
	}
}
