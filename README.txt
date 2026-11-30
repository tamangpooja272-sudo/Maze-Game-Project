MAZE GAME PROJECT

This Java Swing game lets a player explore a maze, collect coins, find a clue,
solve a level-specific riddle, discover hidden treasure, and reach the exit.

REQUIREMENTS

- Java Development Kit (JDK) 11 or later
- Run commands from the repository root

COMPILE AND RUN

    mkdir -p build
    javac -d build *.java
    java -cp build MazeGUI

In the game, choose Game > Open and select level1.csv, level2.csv, or
level3.csv from the repository root. Move with the arrow keys. Collect the
clue, find the treasure, then reach the exit before the 10-second countdown
expires. Choose Game > Reset to restart the loaded level.

SCORING

    Score = (steps * -1) + (coins * 5)

Each successful move costs one point; each collected coin adds five points.

AUTOMATED TESTS

    mkdir -p build
    javac -d build *.java tests/MazeGameTests.java
    java -cp build MazeGameTests

The dependency-free suite checks movement, walls and boundaries, counters,
clue/treasure order, winning, scoring, reset behavior, CSV validation, and
ordered solvability of all three levels. GUI dialogs and countdown timing
require manual checks; see TESTING.md.

JAVADOC

Generate the HTML documentation from the repository root:

    javadoc -d javadoc *.java

Open javadoc/index.html.

PROJECT FILES

- MazeGUI.java: Swing interface, keyboard input, countdown, and dialogs.
- GameEngine.java: movement, collection, win, and score rules.
- Board.java: fixed 6-by-10 maze grid and step counter.
- BoardLoader.java and CSVBoardLoader.java: maze loading and validation.
- StepCounter.java: successful movement counter.
- level1.csv, level2.csv, level3.csv: levels in the repository root.
- tests/MazeGameTests.java: dependency-free automated regression tests.
- javadoc/: generated HTML Javadoc output.
