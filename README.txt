MAZE GAME PROJECT

**Project Description**

This project is a maze game created using Java. The player moves through the maze, collects coins, finds a clue, discovers hidden treasure, and reaches the exit.

**How to Run the Game**

1. Open the project folder in VS Code.
2. Open the terminal in the project folder.
3. Compile the Java files using:

   `javac -d . edu/txst/project/*.java`

4. Run the game using:

   `java -cp . edu.txst.project.MazeGUI`

5. Click **Game → Open** to select a maze level.
6. Use the arrow keys to move the player.

**Game Features**

- The player can move through the maze using the arrow keys.
- The player can collect coins to earn extra points.
- Each level has a different riddle.
- The player must find the clue and discover the hidden treasure.
- After finding the treasure, a 10-second timer starts.
- The player must reach the exit before the timer runs out.
- The game displays the final score when the player wins.

**Scoring System**

The score is calculated using this formula:

Score = (Steps × -1) + (Coins × 5)

- Each step decreases the score by 1 point.
- Each coin adds 5 points.

**How to Test the Game**

1. Open each maze level.
2. Move the player using the arrow keys.
3. Collect coins and find the clue.
4. Read the riddle and find the hidden treasure.
5. Reach the exit before the timer reaches zero.
6. Try reaching the exit without finding the treasure to test the losing condition.
7. Try resetting the game.

**Project Files**

- `MazeGUI.java` – Displays the game window and handles user interaction.
- `GameEngine.java` – Controls the game rules, movement, coins, treasure, and scoring.
- `Board.java` – Stores the maze layout.
- `CSVBoardLoader.java` – Loads maze levels from CSV files.
- `StepCounter.java` – Keeps track of the player's steps.
- `levels/` – Contains the maze level CSV files.
- `javadoc/` – Contains the generated Java documentation.

**Unique Feature**

The game includes a treasure hunt feature. Each level has a different riddle that gives the player a clue about the hidden treasure. After finding the treasure, the player has only 10 seconds to reach the exit.