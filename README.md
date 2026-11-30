# Maze Game Project

This Java Swing game lets a player explore a maze, collect coins, find a clue,
solve a level-specific riddle, discover hidden treasure, and reach the exit.

## Requirements

- Java Development Kit (JDK) 11 or later
- Run the commands below from the repository root

## Compile and run

```sh
mkdir -p build
javac -d build *.java
java -cp build MazeGUI
```

In the game, choose **Game → Open** and select `level1.csv`, `level2.csv`, or
`level3.csv` from the repository root. Move with the arrow keys. The selected
level must be completed by collecting its clue, finding its treasure, then
reaching the exit before the 10-second escape countdown expires. Choose
**Game → Reset** to restart the loaded level.

## Scoring

```text
Score = (steps * -1) + (coins * 5)
```

Each successful move costs one point; each collected coin adds five points.

## Automated tests

From the repository root, compile and run the dependency-free test suite:

```sh
mkdir -p build
javac -d build *.java tests/MazeGameTests.java
java -cp build MazeGameTests
```

The suite covers movement, walls and boundaries, counters, clue/treasure order,
winning, scoring, reset behavior, CSV validation, and ordered solvability of all
three supplied levels. GUI dialogs and countdown timing still require the
manual checks in [TESTING.md](./TESTING.md).

## Javadoc

Generate HTML API documentation from the repository root:

```sh
javadoc -d javadoc *.java
```

Open `javadoc/index.html` to view the generated documentation.

## Repository files

- `MazeGUI.java` — Swing interface, keyboard input, countdown, and dialogs.
- `GameEngine.java` — movement, collection, win, and score rules.
- `Board.java` — fixed 6-by-10 maze grid and step counter.
- `BoardLoader.java`, `CSVBoardLoader.java` — maze loading and validation.
- `StepCounter.java` — successful movement counter.
- `level1.csv`, `level2.csv`, `level3.csv` — maze levels in the repository root.
- `tests/MazeGameTests.java` — dependency-free automated regression tests.
- `javadoc/` — generated HTML Javadoc output.
