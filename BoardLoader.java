/**
 * Loads a maze board from a file.
 */
public interface BoardLoader {
	/**
	 * Loads and validates a maze level.
	 *
	 * @param filename path to the maze file
	 * @return the loaded board
	 * @throws IllegalArgumentException if the file cannot be loaded or is invalid
	 */
	Board load(String filename);
}
