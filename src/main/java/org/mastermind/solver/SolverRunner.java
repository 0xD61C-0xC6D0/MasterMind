/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau and Hyewon
 * Date: 10/19/2026
 * Time: 3:10 AM
 *
 *
 * Project: csci205_hw
 * Package: org.mastermind.solver
 * Class: SolverRunner
 *
 * Description:
 *
 * Runs automated solver games and collects statistics.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.Feedback;
import org.mastermind.game.GameConfig;
import org.mastermind.game.GameManager;

import java.util.Objects;

/**
 * Runs solver games without a guess limit and collects their statistics.
 *
 * @author Minh Dau
 */
public class SolverRunner {

    /** The game used for simulations, with its guess limit disabled. */
    private final GameManager game;

    /**
     * Creates a simulation runner.
     *
     * @param config the game rules
     * @author Minh Dau
     */
    public SolverRunner(GameConfig config) {
        game = new GameManager(config, false);
    }

    /**
     * Runs a batch of games and measures total elapsed time.
     *
     * @param solver the solver to test
     * @param numGames the positive number of games
     * @return the collected statistics
     * @throws IllegalArgumentException if numGames is not positive
     * @throws NullPointerException if solver is null
     * @author Minh Dau
     */
    public SolverStats run(Solver solver, int numGames) {
        Objects.requireNonNull(solver, "Solver cannot be null.");

        if (numGames <= 0) {
            throw new IllegalArgumentException(
                    "Number of games must be positive.");
        }

        SolverStats stats = new SolverStats(solver.getName());
        long start = System.nanoTime();

        for (int i = 0; i < numGames; i++) {
            stats.recordGame(playOneGame(solver));
        }

        stats.setTotalNanos(System.nanoTime() - start);
        return stats;
    }

    /**
     * Runs one game, resetting the solver's history first.
     *
     * @param solver the solver to use
     * @return the number of turns used
     * @author Minh Dau
     */
    private int playOneGame(Solver solver) {
        game.startNewGame();
        solver.reset();

        while (!game.isOver()) {
            Code guess = solver.getNextMove();
            Feedback feedback = game.submitGuess(guess);
            solver.updateScore(guess, feedback);
        }

        return game.getGuessesUsed();
    }
}