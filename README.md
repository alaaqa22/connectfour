# Connect Four

A Java Swing Connect Four game where you play against the computer. Take turns
dropping pieces into a 6-row by 7-column grid. The first player to connect four
pieces horizontally, vertically, or diagonally wins.

## Requirements

- Java Development Kit (JDK) 8 or later
- No external libraries are required

## Run from the command line

From the project root, compile the source files and start the game:

```sh
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out connectfour.Main
```

On Windows, open the project in an IDE or compile the Java files under `src`
to an output directory, then run `connectfour.Main` with that directory on the
classpath.

## Run in IntelliJ IDEA

1. Open the project root directory.
2. Set the Project SDK to an installed JDK.
3. Mark `src` as **Sources Root** if IntelliJ has not detected it.
4. Open `src/connectfour/Main.java` and run `Main`.

## How to play

- Click an empty slot in the column where you want to drop your piece.
- The computer responds automatically after your move.
- Use the difficulty selector to choose a level from 1 to 7. Higher levels
  search more possible moves and may take longer to respond.
- Select **New Game** to restart.
- Select **Change Start Player** to switch who starts the next game.
- Select **Exit Game** to close the application.

The winning four pieces are highlighted when the game ends.
