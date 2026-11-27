/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau and Hyewon Park
 * Date: 10/19/2026
 * Time: 3:10 AM
 *
 * Project: csci205_hw
 * Package: org.mastermind.solver
 * Class: SolverStats
 *
 * Description:
 * Collects turn counts and reports solver performance statistics.
 *
 * *****************************************
 */

package org.mastermind.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Collects and formats statistics from completed solver games.
 *
 * @author Minh Dau
 */
public class SolverStats {

    /** Name of the solver used. */
    private final String solverName;

    /** Number of turns taken in each completed game. */
    private final List<Integer> turnsPerGame;

    /** Total batch duration in nanoseconds. */
    private long totalNanos;

    /**
     * Creates an empty statistics collection.
     *
     * @param solverName the name shown in the report
     * @author Minh Dau
     */
    public SolverStats(String solverName) {
        this.solverName = solverName;
        turnsPerGame = new ArrayList<>();
    }

    /**
     * Records a completed game's turn count.
     *
     * @param turns the positive number of turns
     * @throws IllegalArgumentException if turns is not positive
     * @author Minh Dau
     */
    public void recordGame(int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException(
                    "Turn count must be positive.");
        }

        turnsPerGame.add(turns);
    }

    /**
     * Sets the total batch duration.
     *
     * @param nanos the nonnegative duration in nanoseconds
     * @throws IllegalArgumentException if nanos is negative
     * @author Minh Dau
     */
    public void setTotalNanos(long nanos) {
        if (nanos < 0) {
            throw new IllegalArgumentException(
                    "Duration cannot be negative.");
        }

        totalNanos = nanos;
    }

    /**
     * Returns the number of completed games.
     *
     * @return the game count
     * @author Minh Dau
     */
    public int getNumGames() {
        return turnsPerGame.size();
    }

    /**
     * Returns the average number of turns.
     *
     * @return the mean, or zero if no games were recorded
     * @author Minh Dau
     */
    public double getMean() {
        if (turnsPerGame.isEmpty()) {
            return 0.0;
        }

        long total = 0;

        for (int turns : turnsPerGame) {
            total += turns;
        }

        return (double) total / getNumGames();
    }

    /**
     * Returns the shortest game's turn count.
     *
     * @return the minimum, or zero if no games were recorded
     * @author Minh Dau
     */
    public int getShortest() {
        if (turnsPerGame.isEmpty()) {
            return 0;
        }

        int shortest = Integer.MAX_VALUE;

        for (int turns : turnsPerGame) {
            shortest = Math.min(shortest, turns);
        }

        return shortest;
    }

    /**
     * Returns the longest game's turn count.
     *
     * @return the maximum, or zero if no games were recorded
     * @author Minh Dau
     */
    public int getLongest() {
        int longest = 0;

        for (int turns : turnsPerGame) {
            longest = Math.max(longest, turns);
        }

        return longest;
    }

    /**
     * Formats the required statistics and total execution time.
     *
     * @return the statistics report
     * @author Minh Dau
     */
    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s - Statistics:%n"
                        + "Number of games: %d%n"
                        + "Mean: %.2f turns%n"
                        + "Shortest: %d turns%n"
                        + "Longest: %d turns%n%n"
                        + "TOTAL TIME: %.2f sec%n",
                solverName,
                getNumGames(),
                getMean(),
                getShortest(),
                getLongest(),
                totalNanos / 1_000_000_000.0);
    }
}