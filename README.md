# CSCI 205 - Software Engineering and Design
Bucknell University
Lewisburg, PA

## Course Info
Instructor: Lily Romano
Semester: *Fall 2026*

## Team Information
*Minh Dau, Hyewon Park*

- **Hyewon Park:** I'm a junior majoring in Computer Science and Engineering.
- **Minh Dau:** I'm a sophomore majoring in computer science.

## Project Information
This project is a console-based version of the code-breaking game Mastermind,
written in Java. The computer is the codemaker and secretly picks a 4-digit code
using the numbers 1–6, with repeats allowed. The player has 12 guesses to break
it. After each guess, the game shows scoring pegs: `*` for a correct digit in the
correct position, `+` for a correct digit in the wrong position, and `-` for no
match.

We designed the game with object-oriented principles, giving each class one job:
`ConsoleUi` handles all input and output, `GameManager` runs the game,
`CodeScorer` scores guesses, `Code` and `Feedback` hold codes and results, and
`GameConfig` stores the rules so they can be changed in one place.

Our UML class, state, and sequence diagrams are in `src/main/java/org/example/`.

## How to run it
1. Open the project in IntelliJ IDEA.
2. Open `src/main/java/org/mastermind/game/Main.java`.
3. Click the green run arrow next to `main`.
4. In the Run console, type a 4-digit guess using numbers 1–6 (e.g. `1234`)
   and press Enter. Invalid guesses don't use up a turn.
5. When the game ends, type `Y` to play again or `N` to quit.

To run the JUnit tests from the command line: `./gradlew test`

## Resources
- Mastermind rules: https://en.wikipedia.org/wiki/Mastermind_(board_game)
- Online version of the game: http://www.archimedes-lab.org/mastermind.html
- draw.io sequence diagrams: https://www.drawio.com/blog/sequence-diagrams
- draw.io class diagrams: https://www.drawio.com/blog/uml-class-diagrams
- draw.io state diagrams: https://drawio-app.com/blog/uml-state-diagrams-with-draw-io/

## AI Assistance
Me (Minh Dau) used OpenAI ChatGPT to assist with UML design, draft game-logic
code, and JUnit test examples. 


## HW02: Solver Mode

The application provides Game mode and Solver mode. Game mode lets a
human play with the configured guess limit. Solver mode lets the user
select RandomSolver, MiniMaxSolver, or GeneticAlgorithmSolver and enter
a positive number of games to simulate.

Solver mode disables the guess limit. Its report includes Number of
games, Mean, Shortest, Longest, and TOTAL TIME.

## Design and Refactoring

The project is organized into two packages:

- `org.mastermind.game`: game rules, code representation, scoring,
  console interaction, and the application entry point.
- `org.mastermind.solver`: solver algorithms, shared solver behavior,
  simulation execution, and statistics.

GameManager manages the secret, validates guesses, and tracks the game
outcome. CodeScorer calculates feedback. ConsoleUI handles menus and
human interaction.

SolverRunner manages automated games separately from console input.
It works with the abstract Solver class, allowing algorithms to be
changed without changing the simulation loop. SolverStats collects
turn counts and formats the results.

Solver stores shared guess history and provides reset and feedback
handling. Each concrete solver implements its own next-guess strategy.
Solvers receive feedback but never receive the secret code.

GameManager supports an optional guess limit, preserving the limit
for human games while allowing solver simulations to continue until
the secret is found.

## Running the Application

Open `src/main/java/org/mastermind/game/Main.java` in IntelliJ and run
its main method.

Choose Game mode to play, or Solver mode to select an algorithm and
the number of games to simulate.

## Testing

Run the JUnit tests from the project root:

    ./gradlew test

## UML Diagrams

The class diagram documents the game and solver packages, inheritance,
and class relationships. Diagram PNGs are stored in
`src/main/java/org/example/`.
