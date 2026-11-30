import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Dependency-free regression tests for the maze engine and CSV levels.
 */
public class MazeGameTests {

    private static int passed;

    /**
     * Runs the automated maze game regression tests.
     *
     * @param args unused command-line arguments
     * @throws Exception if a temporary test file cannot be managed
     */
    public static void main(String[] args) throws Exception {
        run("Movement, wall collision, and steps",
                MazeGameTests::testMovementAndWallCollision);
        run("Coin, clue, treasure, win, and score",
                MazeGameTests::testTreasureHuntAndWin);
        run("Exit before treasure does not win",
                MazeGameTests::testPrematureExit);
        run("Reset restores initial level state",
                MazeGameTests::testReset);
        run("All CSV levels have riddles and valid ordered routes",
                MazeGameTests::testLevelRoutes);
        run("Malformed CSV files are rejected",
                MazeGameTests::testInvalidCsv);
        System.out.println("Passed " + passed + " automated test cases.");
    }

    private static void testMovementAndWallCollision() {
        Board board = emptyBoard();
        board.setCell(0, 0, 6);
        board.setCell(0, 1, 1);
        GameEngine engine = new GameEngine(board);

        engine.movePlayer(-1, 0);
        engine.movePlayer(0, 1);
        check(engine.getSteps() == 0, "Blocked movement changed the step count.");
        check(board.getCell(0, 0) == 6, "Player moved through a wall or boundary.");

        board.setCell(1, 0, 0);
        engine.movePlayer(1, 0);
        check(engine.getSteps() == 1, "Successful movement was not counted.");
        check(board.getCell(0, 0) == 0 && board.getCell(1, 0) == 6,
                "Player position was not updated.");
    }

    private static void testTreasureHuntAndWin() {
        Board board = emptyBoard();
        board.setCell(0, 0, 6);
        board.setCell(1, 0, 3);
        board.setCell(1, 1, 2);
        board.setCell(0, 1, 7);
        board.setCell(0, 2, 5);
        GameEngine engine = new GameEngine(board);

        engine.movePlayer(0, 1);
        check(engine.getSteps() == 0 && !engine.isTreasureFound(),
                "Treasure was available before the clue.");

        engine.movePlayer(1, 0);
        check(engine.isClueFound(), "Clue was not collected.");
        engine.movePlayer(0, 1);
        check(engine.getCoins() == 2,
                "The clue coin and regular coin were not both collected.");
        engine.movePlayer(-1, 0);
        engine.movePlayer(0, 1);
        check(engine.isTreasureFound(), "Treasure was not collected after the clue.");

        check(engine.isAtExit(),
                "Player did not reach the exit; steps=" + engine.getSteps());
        check(engine.playerWins(), "Exit with treasure was not treated as a win.");
        check(engine.getSteps() == 4, "Incorrect successful movement count.");
        check(engine.getScore() == 6,
                "Score does not match the required formula.");
    }

    private static void testPrematureExit() {
        Board board = emptyBoard();
        board.setCell(0, 0, 6);
        board.setCell(0, 1, 5);
        board.setCell(1, 0, 3);
        board.setCell(1, 1, 7);
        GameEngine engine = new GameEngine(board);

        engine.movePlayer(0, 1);
        check(engine.isAtExit(), "Player did not reach the exit.");
        check(!engine.playerWins(), "Exit without treasure was treated as a win.");
    }

    private static void testReset() {
        Board original = emptyBoard();
        original.setCell(0, 0, 6);
        original.setCell(0, 1, 2);
        original.setCell(0, 2, 3);
        original.setCell(0, 3, 7);
        original.setCell(0, 4, 5);

        Board playedBoard = original.clone();
        GameEngine playedEngine = new GameEngine(playedBoard);
        playedEngine.movePlayer(0, 1);
        playedEngine.movePlayer(0, 1);
        check(playedEngine.isClueFound() && playedEngine.getCoins() == 2,
                "Reset test did not reach its expected modified state.");

        Board resetBoard = original.clone();
        GameEngine resetEngine = new GameEngine(resetBoard);
        check(resetEngine.getSteps() == 0 && resetEngine.getCoins() == 0,
                "Reset did not clear counters.");
        check(!resetEngine.isClueFound() && !resetEngine.isTreasureFound(),
                "Reset did not clear treasure-hunt state.");
        check(resetBoard.getCell(0, 0) == 6 && original.getCell(0, 0) == 6,
                "Reset did not restore the original player position.");
    }

    private static void testLevelRoutes() {
        CSVBoardLoader loader = new CSVBoardLoader();
        String[] filenames = { "level1.csv", "level2.csv", "level3.csv" };
        String[] riddleFragments = {
                "I have no wings",
                "Where the first footsteps",
                "I am neither the dawn"
        };
        for (int level = 0; level < filenames.length; level++) {
            String filename = filenames[level];
            Board board = loader.load(filename);
            check(hasOrderedRoute(board),
                    filename + " has no clue -> treasure -> exit route.");
            check(new GameEngine(board).getRiddle()
                            .contains(riddleFragments[level]),
                    filename + " does not return its expected riddle.");
        }
    }

    private static void testInvalidCsv() throws IOException {
        Path incomplete = Files.createTempFile("maze-incomplete-", ".csv");
        try {
            Files.writeString(incomplete, "6,0,0\n");
            expectInvalidFile(incomplete);
        } finally {
            Files.deleteIfExists(incomplete);
        }

        Path invalidCell = Files.createTempFile("maze-invalid-cell-", ".csv");
        try {
            StringBuilder contents = new StringBuilder();
            for (int row = 0; row < Board.ROWS; row++) {
                for (int col = 0; col < Board.COLUMNS; col++) {
                    if (col > 0) {
                        contents.append(',');
                    }
                    contents.append(row == 0 && col == 0 ? "x" : "0");
                }
                contents.append('\n');
            }
            Files.writeString(invalidCell, contents);
            expectInvalidFile(invalidCell);
        } finally {
            Files.deleteIfExists(invalidCell);
        }
    }

    private static void expectInvalidFile(Path path) {
        try {
            new CSVBoardLoader().load(path.toString());
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Invalid CSV file was accepted: " + path);
    }

    private static boolean hasOrderedRoute(Board board) {
        int startRow = -1;
        int startCol = -1;
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLUMNS; col++) {
                if (board.getCell(row, col) == 6) {
                    startRow = row;
                    startCol = col;
                }
            }
        }

        boolean[][][][] visited =
                new boolean[Board.ROWS][Board.COLUMNS][2][2];
        Queue<RouteState> queue = new ArrayDeque<>();
        queue.add(new RouteState(startRow, startCol, false, false));
        visited[startRow][startCol][0][0] = true;
        int[] rowSteps = { -1, 1, 0, 0 };
        int[] colSteps = { 0, 0, -1, 1 };

        while (!queue.isEmpty()) {
            RouteState current = queue.remove();
            for (int direction = 0; direction < rowSteps.length; direction++) {
                int row = current.row + rowSteps[direction];
                int col = current.col + colSteps[direction];
                int cell = board.getCell(row, col);
                if (cell == -1 || cell == 1 || (cell == 7 && !current.clueFound)
                        || (cell == 5 && !current.treasureFound)) {
                    continue;
                }

                boolean clueFound = current.clueFound || cell == 3;
                boolean treasureFound = current.treasureFound || cell == 7;
                if (cell == 5 && clueFound && treasureFound) {
                    return true;
                }
                int clueIndex = clueFound ? 1 : 0;
                int treasureIndex = treasureFound ? 1 : 0;
                if (!visited[row][col][clueIndex][treasureIndex]) {
                    visited[row][col][clueIndex][treasureIndex] = true;
                    queue.add(new RouteState(row, col, clueFound, treasureFound));
                }
            }
        }
        return false;
    }

    private static Board emptyBoard() {
        return new Board();
    }

    private static void run(String name, TestCase test) throws Exception {
        test.execute();
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface TestCase {
        void execute() throws Exception;
    }

    private static final class RouteState {
        private final int row;
        private final int col;
        private final boolean clueFound;
        private final boolean treasureFound;

        private RouteState(int row, int col, boolean clueFound,
                boolean treasureFound) {
            this.row = row;
            this.col = col;
            this.clueFound = clueFound;
            this.treasureFound = treasureFound;
        }
    }
}
