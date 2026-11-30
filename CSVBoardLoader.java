import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads fixed-size maze levels from comma-separated value files.
 */
public class CSVBoardLoader implements BoardLoader {

	/**
	 * Creates a CSV board loader.
	 */
	public CSVBoardLoader() {
	}

	/**
	 * Reads a six-row, ten-column maze with one player, clue, treasure, and exit.
	 *
	 * @param filename path to the CSV maze
	 * @return the validated maze board
	 * @throws IllegalArgumentException if the file is missing or malformed
	 */
	@Override
	public Board load(String filename) {
		if (filename == null || filename.isBlank()) {
			throw new IllegalArgumentException("Maze filename must not be blank.");
		}

		Board board = new Board();
		int[] counts = new int[8];

		try (BufferedReader reader = Files.newBufferedReader(
				Path.of(filename), StandardCharsets.UTF_8)) {
			for (int row = 0; row < Board.ROWS; row++) {
				String line = reader.readLine();
				if (line == null) {
					throw invalidFile("Expected " + Board.ROWS + " rows.");
				}

				String[] values = line.split(",", -1);
				if (values.length != Board.COLUMNS) {
					throw invalidFile("Row " + (row + 1) + " must contain "
							+ Board.COLUMNS + " cells.");
				}

				for (int col = 0; col < Board.COLUMNS; col++) {
					int cellType;
					try {
						cellType = Integer.parseInt(values[col].trim());
					} catch (NumberFormatException e) {
						throw invalidFile("Invalid cell at row " + (row + 1)
								+ ", column " + (col + 1) + ".", e);
					}

					if (cellType < 0 || cellType >= counts.length
							|| cellType == 4) {
						throw invalidFile("Unsupported cell value " + cellType
								+ " at row " + (row + 1) + ", column "
								+ (col + 1) + ".");
					}
					board.setCell(row, col, cellType);
					counts[cellType]++;
				}
			}

			if (reader.readLine() != null) {
				throw invalidFile("Expected exactly " + Board.ROWS + " rows.");
			}
		} catch (IOException e) {
			throw invalidFile("Could not read maze file: " + filename, e);
		}

		if (counts[6] != 1 || counts[3] != 1 || counts[7] != 1
				|| counts[5] != 1) {
			throw invalidFile(
					"Maze must contain exactly one player (6), clue (3), "
							+ "treasure (7), and exit (5).");
		}
		return board;
	}

	private IllegalArgumentException invalidFile(String message) {
		return new IllegalArgumentException(message);
	}

	private IllegalArgumentException invalidFile(String message,
			Exception cause) {
		return new IllegalArgumentException(message, cause);
	}
}
