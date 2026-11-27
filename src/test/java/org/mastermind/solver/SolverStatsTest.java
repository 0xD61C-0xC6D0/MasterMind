/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau
 * Date: 10/28/2026
 * Time: 11:35 PM
 *
 * Project: csci205_hw
 * Package: org.mastermind.solver
 * Class: SolverStatsTest
 *
 * Description:
 *
 * Test SolverStats
 */

package org.mastermind.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests solver statistics and report formatting.
 *
 * @author Minh Dau with ChatGPT assistance
 */
class SolverStatsTest {

    /** Tolerance for floating-point comparisons. */
    private static final double EPSILON = 0.000001;

    /**
     * Checks statistics before any games are recorded.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void emptyStatisticsAreZero() {
        SolverStats stats = new SolverStats("TestSolver");

        assertEquals(0, stats.getNumGames());
        assertEquals(0.0, stats.getMean(), EPSILON);
        assertEquals(0, stats.getShortest());
        assertEquals(0, stats.getLongest());
    }

    /**
     * Checks statistics for a single completed game.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void recordsOneGame() {
        SolverStats stats = new SolverStats("TestSolver");
        stats.recordGame(7);

        assertEquals(1, stats.getNumGames());
        assertEquals(7.0, stats.getMean(), EPSILON);
        assertEquals(7, stats.getShortest());
        assertEquals(7, stats.getLongest());
    }

    /**
     * Checks the mean retains its fractional part.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void calculatesFractionalMean() {
        SolverStats stats = new SolverStats("TestSolver");
        stats.recordGame(2);
        stats.recordGame(5);

        assertEquals(2, stats.getNumGames());
        assertEquals(3.5, stats.getMean(), EPSILON);
    }

    /**
     * Checks minimum and maximum regardless of insertion order.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void tracksShortestAndLongest() {
        SolverStats stats = new SolverStats("TestSolver");
        stats.recordGame(8);
        stats.recordGame(2);
        stats.recordGame(12);
        stats.recordGame(5);

        assertEquals(2, stats.getShortest());
        assertEquals(12, stats.getLongest());
    }

    /**
     * Checks large turn counts do not overflow the mean's total.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void handlesLargeTurnCounts() {
        SolverStats stats = new SolverStats("TestSolver");
        stats.recordGame(Integer.MAX_VALUE);
        stats.recordGame(Integer.MAX_VALUE);

        assertEquals(
                (double) Integer.MAX_VALUE, stats.getMean(), EPSILON);
    }

    /**
     * Checks invalid turn counts are rejected without recording games.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void rejectsNonpositiveTurnCounts() {
        SolverStats stats = new SolverStats("TestSolver");

        assertThrows(IllegalArgumentException.class,
                () -> stats.recordGame(0));
        assertThrows(IllegalArgumentException.class,
                () -> stats.recordGame(-1));

        assertEquals(0, stats.getNumGames());
    }

    /**
     * Checks negative execution times are rejected.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void rejectsNegativeDuration() {
        SolverStats stats = new SolverStats("TestSolver");

        assertThrows(IllegalArgumentException.class,
                () -> stats.setTotalNanos(-1));
    }

    /**
     * Checks required labels, values, and nanosecond conversion.
     *
     * @author Minh Dau with ChatGPT assistance
     */
    @Test
    void formatsRequiredReport() {
        SolverStats stats = new SolverStats("TestSolver");
        stats.recordGame(2);
        stats.recordGame(5);
        stats.setTotalNanos(1_500_000_000L);

        String report = stats.toString();

        assertTrue(report.contains("TestSolver - Statistics:"));
        assertTrue(report.contains("Number of games: 2"));
        assertTrue(report.contains("Mean: 3.50 turns"));
        assertTrue(report.contains("Shortest: 2 turns"));
        assertTrue(report.contains("Longest: 5 turns"));
        assertTrue(report.contains("TOTAL TIME: 1.50 sec"));
    }
}