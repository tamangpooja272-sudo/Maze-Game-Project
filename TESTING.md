# Test Plan and Results

Run commands from the repository root.

## Automated tests

Compile and run the dependency-free Java test suite:

```sh
mkdir -p build
javac -d build *.java tests/MazeGameTests.java
java -cp build MazeGameTests
```

| Test case | Expected result | Actual result |
|---|---|---|
| Move into a wall or beyond the board boundary | Player stays in place and the step count does not change | PASS — player position and counter remained unchanged |
| Make a valid move | Player position changes and the step count increases by one | PASS — position updated and one step was counted |
| Try to collect treasure before the clue | Treasure remains uncollected and movement is blocked | PASS — move was blocked with no step counted |
| Collect clue and coin, then treasure and exit | Clue and treasure flags update, coin count increments, and exit after treasure wins | PASS — both coin tiles counted, treasure was found, and exit produced a win |
| Calculate score after winning | Score equals `(steps * -1) + (coins * 5)` | PASS — 4 steps and 2 coins produced 6 points |
| Reach the exit before finding treasure | Exit is reached, but the game engine does not report a win | PASS — exit reached without a win |
| Recreate a level from its original board | Steps, coins, clue, and treasure state return to their initial values | PASS — counters and collection flags returned to zero/false |
| Find a valid path and matching riddle through each supplied level | A route exists that collects clue, then treasure, then exit without entering the exit early, and the level's riddle is selected | PASS — ordered routes and level-specific riddles verified for all three CSV levels |
| Load incomplete or malformed CSV input | Loader reports invalid input instead of returning a partial board | PASS — incomplete and nonnumeric CSV files were rejected |

Actual automated run result: **6 test cases passed, 0 failed** using the
compile/run commands above.

## Manual GUI tests

Run the game:

```sh
mkdir -p build
javac -d build *.java
java -cp build MazeGUI
```

| Test case | Expected result | Actual result |
|---|---|---|
| Compile Java sources and launch the application | Sources compile and `MazeGUI` opens | PASS — Java compilation and application launch succeeded on macOS on November 29, 2026 |
| Open each `level1.csv`, `level2.csv`, and `level3.csv` | Each file loads and displays its maze | PASS — all three CSV maze levels loaded successfully on macOS on November 29, 2026 |
| Move with arrow keys | The player moves in response to keyboard input | PASS — arrow-key movement worked |
| Collect a coin | The coin counter updates in the window | PASS — coin counter updated successfully |
| Collect the clue | The level riddle appears once | PASS — level-specific riddles appeared for all three levels |
| Find the treasure after the clue | Treasure message appears and a 10-second countdown starts | PASS — hidden treasure collection worked in all three levels |
| Reach the exit with treasure before timeout | Win message and score appear; countdown stops | PASS — countdown and successful escape worked |
| Reach the exit without treasure | A loss message appears | Pending — not independently verified |
| Wait until the countdown expires after treasure | A timeout loss message appears | Pending — not independently verified |
| Reset/load a new level after making progress | Original maze, zeroed counters, and inactive timer are restored | PASS — loading a new level reset the counters and timer |
| Attempt to open a malformed CSV | An error dialog appears and the application remains usable | Pending manual GUI verification — automated malformed-CSV rejection passed |
| Move into a wall or beyond the board boundary | Player stays in place and the step count does not change | Pending manual GUI verification — automated wall and boundary test passed |
| Verify exact step count accuracy | Each successful keyboard move increases the count exactly once; blocked moves do not count | Pending — exact count accuracy was not independently verified |
| Open generated Javadoc in a browser | Javadoc index and pages open successfully | PASS — generated Javadoc opened successfully in the browser |

### Manual result summary

The macOS manual test run was performed on November 29, 2026. Recorded
Level 1 completion: 26 displayed steps, 2 coins, 7 seconds remaining, score
-16. Recorded Level 2 completion: 18 displayed steps, 2 coins, 7 seconds
remaining, score -8. Recorded Level 3 completion: 22 displayed steps, 4 coins,
9 seconds remaining, score -2. The displayed scores match
`(steps * -1) + (coins * 5)` for all three levels.

### Level 1 step-count inconsistency investigation

The implementation increments `StepCounter` once per successful move and does
not decrement it. Opening or resetting a level replaces the board and creates
a fresh zeroed counter. Therefore, the Level 1 display change from 35 to 26
is consistent with comparing or resetting between separate attempts or with
capturing screenshots at different points; no code path was found that
subtracts or retroactively changes a previously successful step count. This
observation does not independently verify exact step-counter accuracy, so
that item remains pending.
