import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import javax.swing.*;

/**
 * Main graphical interface for the 16-Bit Maze game.
 * Displays the maze, player information, clues, and escape timer.
 */
public class MazeGUI extends JFrame {

    /** Original maze used when the current level is reset. */
    private Board originalBoard;
    /** Mutable board currently shown in the maze panel. */
    private Board currentBoard;
    /** Current level's movement and collection state. */
    private GameEngine engine;

    /** Panel that draws the active maze. */
    private GamePanel gamePanel;
    /** Panel that displays steps, coins, and remaining time. */
    private InfoPanel infoPanel;

    /** Menu item used to restart the loaded level. */
    private JMenuItem resetItem;
    /** Countdown timer started after the treasure is found. */
    private Timer escapeTimer;

    /** Seconds remaining in the escape countdown. */
    private int timeLeft = 10;

    /** Prevents showing the clue dialog more than once per level. */
    private boolean clueMessageShown;
    /** Prevents showing the treasure dialog more than once per level. */
    private boolean treasureMessageShown;
    /** Indicates that the current level has ended. */
    private boolean gameOver;

    /**
     * Creates the maze game window and initializes keyboard controls.
     */
    public MazeGUI() {

        setTitle("16-Bit Maze");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setFocusable(true);

        initMenu();

        infoPanel = new InfoPanel();
        gamePanel = new GamePanel();

        add(infoPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                if (engine == null || gameOver) {
                    return;
                }

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        engine.movePlayer(-1, 0);
                        break;
                    case KeyEvent.VK_DOWN:
                        engine.movePlayer(1, 0);
                        break;
                    case KeyEvent.VK_LEFT:
                        engine.movePlayer(0, -1);
                        break;
                    case KeyEvent.VK_RIGHT:
                        engine.movePlayer(0, 1);
                        break;
                    default:
                        return;
                }

                gamePanel.repaint();

                infoPanel.setInfoSteps(engine.getSteps());
                infoPanel.setInfoCoins(engine.getCoins());

                // Display the level-specific riddle after collecting the clue.
                if (engine.isClueFound() && !clueMessageShown) {

                    clueMessageShown = true;

                    JOptionPane.showMessageDialog(
                        MazeGUI.this,
                        "You found a mysterious clue!\n\n"
                        + engine.getRiddle(),
                        "Mysterious Clue",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }

                // Start the escape timer after finding the treasure.
                if (engine.isTreasureFound()
                        && !treasureMessageShown) {

                    treasureMessageShown = true;

                    JOptionPane.showMessageDialog(
                        MazeGUI.this,
                        "You found the hidden treasure!\n\n"
                        + "Now escape! You have 10 seconds!",
                        "Treasure Found",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    startEscapeTimer();
                }

                // Check whether the player reaches the exit.
                if (engine != null && engine.isAtExit()) {

                    if (engine.playerWins()) {

                        stopEscapeTimer();

                        int score = engine.getScore();

                        gameOver = true;

                        JOptionPane.showMessageDialog(
                            MazeGUI.this,
                            "Congratulations! You escaped!\n"
                            + "Your score: " + score + " points",
                            "Level Complete",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        endGame(
                            "You tried to exit without finding "
                            + "the treasure!"
                        );
                    }
                }
            }
        });
    }

    /**
     * Creates the Game menu and its Open and Reset options.
     */
    private void initMenu() {

        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");

        JMenuItem openItem = new JMenuItem("Open");

        resetItem = new JMenuItem("Reset");
        resetItem.setEnabled(false);

        openItem.addActionListener(e -> openFile());
        resetItem.addActionListener(e -> resetGame());

        gameMenu.add(openItem);
        gameMenu.add(resetItem);

        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    /**
     * Opens a CSV file and loads its maze level.
     */
    private void openFile() {

        JFileChooser fileChooser =
            new JFileChooser(System.getProperty("user.dir"));

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File selectedFile = fileChooser.getSelectedFile();

            CSVBoardLoader loader = new CSVBoardLoader();

            try {
                originalBoard =
                    loader.load(selectedFile.getAbsolutePath());
            } catch (IllegalArgumentException error) {
                JOptionPane.showMessageDialog(
                    this,
                    error.getMessage(),
                    "Invalid Maze File",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            stopEscapeTimer();

            currentBoard = originalBoard.copy();

            engine = new GameEngine(currentBoard);

            resetCounters();

            resetItem.setEnabled(true);

            gamePanel.setBoard(currentBoard);
            gamePanel.repaint();

            requestFocusInWindow();
        }
    }

    /**
     * Resets the displayed counters and level state.
     */
    private void resetCounters() {

        infoPanel.setInfoSteps(0);
        infoPanel.setInfoCoins(0);
        infoPanel.setTimerText("Timer: --");

        clueMessageShown = false;
        treasureMessageShown = false;
        gameOver = false;

        timeLeft = 10;
    }

    /**
     * Restarts the currently loaded maze level.
     */
    private void resetGame() {

        if (originalBoard != null) {

            stopEscapeTimer();

            currentBoard = originalBoard.copy();

            engine = new GameEngine(currentBoard);

            resetCounters();

            resetItem.setEnabled(true);

            gamePanel.setBoard(currentBoard);
            gamePanel.repaint();

            requestFocusInWindow();
        }
    }

    /**
     * Starts the ten-second countdown after the treasure is found.
     */
    private void startEscapeTimer() {

        timeLeft = 10;

        infoPanel.setTimerText("Time: " + timeLeft);

        escapeTimer = new Timer(1000, e -> {

            timeLeft--;

            infoPanel.setTimerText("Time: " + timeLeft);

            if (timeLeft <= 0) {

                stopEscapeTimer();

                endGame("Time is up! You failed to escape.");
            }
        });

        escapeTimer.start();
    }

    /**
     * Stops the escape countdown if it is running.
     */
    private void stopEscapeTimer() {

        if (escapeTimer != null) {
            escapeTimer.stop();
            escapeTimer = null;
        }
    }

    /**
     * Ends the current game and displays a failure message.
     *
     * @param message reason the player lost
     */
    private void endGame(String message) {

        stopEscapeTimer();

        gameOver = true;
        engine = null;

        JOptionPane.showMessageDialog(
            this,
            message + "\nGame Over!",
            "Game Over",
            JOptionPane.ERROR_MESSAGE
        );

        resetItem.setEnabled(true);
    }

    /**
     * Displays the player's steps, coins, and timer.
     */
    private class InfoPanel extends JPanel {

        private final JLabel infoSteps;
        private final JLabel infoCoins;
        private final JLabel timerLabel;

        /**
         * Creates the information panel.
         */
        public InfoPanel() {

            setLayout(new FlowLayout());

            add(new JLabel("Steps: "));

            infoSteps = new JLabel("0");
            add(infoSteps);

            add(new JLabel("Coins: "));

            infoCoins = new JLabel("0");
            add(infoCoins);

            timerLabel = new JLabel("Timer: --");
            add(timerLabel);
        }

        /**
         * Updates the displayed step count.
         *
         * @param steps current number of steps
         */
        public void setInfoSteps(int steps) {
            infoSteps.setText(Integer.toString(steps));
        }

        /**
         * Updates the displayed coin count.
         *
         * @param coins current number of coins
         */
        public void setInfoCoins(int coins) {
            infoCoins.setText(Integer.toString(coins));
        }

        /**
         * Updates the displayed timer.
         *
         * @param text timer text to display
         */
        public void setTimerText(String text) {
            timerLabel.setText(text);
        }
    }

    /**
     * Draws the maze grid and its different tile types.
     */
    private class GamePanel extends JPanel {

        private Board board;
        private final int TILE_SIZE = 64;

        /**
         * Sets the board displayed by the panel.
         *
         * @param board maze board to display
         */
        public void setBoard(Board board) {
            this.board = board;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (board == null) {
                return;
            }

            for (int r = 0; r < Board.ROWS; r++) {

                for (int c = 0; c < Board.COLUMNS; c++) {

                    int cell = board.getCell(r, c);

                    // Hide the treasure until the player discovers it.
                    if (cell == 7) {
                        cell = 0;
                    }

                    drawTile(
                        g,
                        cell,
                        c * TILE_SIZE,
                        r * TILE_SIZE
                    );
                }
            }
        }

        /**
         * Draws an individual maze tile.
         *
         * @param g graphics object
         * @param type tile type
         * @param x horizontal position
         * @param y vertical position
         */
        private void drawTile(Graphics g, int type, int x, int y) {
            switch (type) {
                case 0:
                    g.setColor(Color.LIGHT_GRAY);
                    break;
                case 1:
                    g.setColor(Color.DARK_GRAY);
                    break;
                case 2:
                case 3:
                    g.setColor(Color.YELLOW);
                    break;
                case 5:
                    g.setColor(Color.MAGENTA);
                    break;
                case 6:
                    g.setColor(Color.BLUE);
                    break;
                case 7:
                    g.setColor(new Color(184, 134, 11));
                    break;
                default:
                    g.setColor(Color.BLACK);
                    break;
            }

            g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

            g.setColor(Color.WHITE);
            g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }

    /**
     * Starts the maze game.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new MazeGUI().setVisible(true)
        );
    }
}
