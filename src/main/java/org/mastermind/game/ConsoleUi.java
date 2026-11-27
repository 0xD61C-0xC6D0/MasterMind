/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Hyewon Park
 * Date: 10/19/2026
 * Time: 12:16 PM
 *
 * Project: csci205_hw
 * Package: org.example
 * Class: ConsoleUi
 *
 * Description:
 * Handles all console input and output for Mastermind.
 * ****************************************
 */

package org.mastermind.game;

import org.mastermind.solver.GeneticAlgorithmSolver;
import org.mastermind.solver.MiniMaxSolver;
import org.mastermind.solver.RandomSolver;
import org.mastermind.solver.Solver;
import org.mastermind.solver.SolverRunner;
import org.mastermind.solver.SolverStats;

import java.util.Random;
import java.util.Scanner;

/**
 * Handles all console input and output for the Mastermind game.
 * Reads input from the keyboard
 * Prints output to the screen.
 *
 * @author Hyewon Park
 */
public class ConsoleUi {

    /** The game logic this UI drives. */
    private final GameManager game;

    /** The rules of the game, used for prompts and input validation. */
    private final GameConfig config;

    /** Reads the player's keyboard input. */
    private final Scanner scanner;

    /**
     * Creates a console UI that drives the given game.
     *
     * @param game    the game manager that runs the game logic
     * @param config  the rules of the game
     * @param scanner the scanner used to read player input
     * @author Hyewon Park
     */
    public ConsoleUi(GameManager game, GameConfig config, Scanner scanner) {
        this.game = game;
        this.config = config;
        this.scanner = scanner;
    }

    /**
     * Runs games until the player chooses not to play again.
     *
     * @author Hyewon Park and Minh Dau
     */
    private void runGameMode() {
        do {
            game.startNewGame();
            displayWelcome();

            while (!game.isOver()) {
                Code guess = readGuess();
                Feedback feedback = game.submitGuess(guess);
                displayFeedback(guess, feedback);
            }

            displayOutcome();
        } while (askPlayAgain());
    }

    /**
     * Prints the opening message for a new game, using the game rules.
     *
     * @author Hyewon Park
     */
    private void displayWelcome() {
        System.out.println("Guess my code, using numbers between 1 and "
                + config.getNumSymbols() + ". You have "
                + config.getMaxGuesses() + " guesses.");
    }

    /**
     * Prompts the player until they enter a valid guess.
     * Invalid input never uses up a guess.
     *
     * @return the player's guess as a Code
     * @author Hyewon Park
     */
    private Code readGuess() {
        while (true) {
            System.out.print("Guess " + (game.getGuessesUsed() + 1) + ": ");
            String input = scanner.nextLine().trim();

            if (isValidGuess(input)) {
                return new Code(input.split(""));
            }
            System.out.println("Invalid guess. Enter "
                    + config.getCodeLength() + " digits, each from 1 to "
                    + config.getNumSymbols() + ".");
        }
    }

    /**
     * Checks that a guess has the right length and only allowed digits.
     *
     * @param input the text the player typed
     * @return true if the guess is valid, false otherwise
     * @author Hyewon Park
     */
    private boolean isValidGuess(String input) {
        if (input.length() != config.getCodeLength()) {
            return false;
        }

        char highestDigit = (char) ('0' + config.getNumSymbols());
        for (char c : input.toCharArray()) {
            if (c < '1' || c > highestDigit) {
                return false;
            }
        }
        return true;
    }

    /**
     * Prints the guess and its scoring pegs. If the game is still going,
     * also prints how many guesses remain.
     *
     * @param guess    the guess that was scored
     * @param feedback the scoring result for that guess
     * @author Hyewon Park
     */
    private void displayFeedback(Code guess, Feedback feedback) {
        System.out.print(guess + " --> " + feedback + " ");

        if (!game.isOver()) {
            System.out.println("Try again. " + game.getRemainingGuesses()
                    + " guesses left.");
        } else {
            System.out.println();
        }
    }

    /**
     * Prints the win or lose message at the end of a game.
     *
     * @author Hyewon Park
     */
    private void displayOutcome() {
        if (game.isWon()) {
            System.out.println("YOU WON! You guessed the code in "
                    + game.getGuessesUsed() + " moves!");
        } else {
            System.out.println("Sorry, you're out of guesses. You lose!");
        }
    }

    /**
     * Asks whether the player wants another game, until they answer Y or N.
     *
     * @return true if the player wants to play again
     * @author Hyewon Park
     */
    private boolean askPlayAgain() {
        while (true) {
            System.out.print("\nWould you like to play again? [Y/N]: ");
            String answer = scanner.nextLine().trim().toUpperCase();

            if (answer.equals("Y")) {
                return true;
            }
            if (answer.equals("N")) {
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
    }

    /**
     * Runs the application menu until the user exits.
     *
     * @author Minh Dau
     */
    public void run() {
        while (true) {
            System.out.println("\n=== MASTERMIND ===");
            System.out.println("1. Game mode");
            System.out.println("2. Solver mode");
            System.out.println("0. Exit");

            int choice = readInteger("Choose mode: ", 0, 2);

            if (choice == 0) {
                System.out.println("Goodbye!");
                return;
            }

            if (choice == 1) {
                runGameMode();
            } else {
                runSolverMode();
            }
        }
    }

    /**
     * Selects a solver and runs the requested number of games.
     *
     * @author Minh Dau
     */
    private void runSolverMode() {
        System.out.println("\n=== SELECT SOLVER ===");
        System.out.println("1. RandomSolver");
        System.out.println("2. MiniMaxSolver");
        System.out.println("3. GeneticAlgorithmSolver");
        System.out.println("0. Back");

        int choice = readInteger("Choose solver: ", 0, 3);

        if (choice == 0) {
            return;
        }

        int numGames = readInteger(
                "Number of games: ", 1, Integer.MAX_VALUE);

        System.out.println("Preparing solver...");
        Solver solver = createSolver(choice);
        SolverRunner runner = new SolverRunner(config);

        System.out.println("Running " + numGames + " games...");
        SolverStats stats = runner.run(solver, numGames);

        System.out.println("\nRESULTS:\n");
        System.out.println(stats);
    }

    /**
     * Creates the selected solver using the same rules as the runner.
     *
     * @param choice the solver menu selection
     * @return the selected solver
     * @throws IllegalArgumentException if the selection is unknown
     * @author Minh Dau
     */
    private Solver createSolver(int choice) {
        return switch (choice) {
            case 1 -> new RandomSolver(config, new Random());
            case 2 -> new MiniMaxSolver(config);
            case 3 -> new GeneticAlgorithmSolver(config, new Random());
            default -> throw new IllegalArgumentException(
                    "Unknown solver selection: " + choice);
        };
    }

    /**
     * Reads a whole number within inclusive bounds.
     *
     * @param prompt the displayed prompt
     * @param minimum the smallest accepted value
     * @param maximum the largest accepted value
     * @return a validated integer
     * @author Minh Dau
     */
    private int readInteger(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Invalid text receives the same message as an invalid range.
            }

            System.out.println(
                    "Enter a whole number between "
                            + minimum + " and " + maximum + ".");
        }
    }
}