/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau
 * Date: 10/28/2026
 *
 * Project: csci205_hw
 * Package: org.mastermind.solver
 * Class: SolverBehaviorTest
 *
 * Description:
 * Tests code generation, shared solver behavior,
 * random guesses, and simulation execution.
 *
 * *****************************************
 */

package org.mastermind.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mastermind.game.Code;
import org.mastermind.game.Feedback;
import org.mastermind.game.GameConfig;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Tests solver infrastructure independently of complex algorithms.
 *
 * @author Minh Dau
 */
class SolverBehaviorTest {

    /**
     * Checks classic code generation includes every unique possibility.
     *
     * @author Minh Dau
     */
    @Test
    void generatesAllClassicCodes() {
        List<Code> codes = CodeSpace.allCodes(GameConfig.classic());
        Set<String> unique = new HashSet<>();

        for (Code code : codes) {
            assertEquals(4, code.getLength());

            for (int i = 0; i < code.getLength(); i++) {
                int symbol = Integer.parseInt(code.getSymbol(i));
                assertTrue(symbol >= 1 && symbol <= 6);
            }

            unique.add(code.toString());
        }

        assertEquals(1296, codes.size());
        assertEquals(1296, unique.size());
    }

    /**
     * Checks odometer order and carrying between positions.
     *
     * @author Minh Dau
     */
    @Test
    void generatesCodesInExpectedOrder() {
        List<Code> codes = CodeSpace.allCodes(new GameConfig(2, 2, 12));

        assertEquals(4, codes.size());
        assertEquals("11", codes.get(0).toString());
        assertEquals("12", codes.get(1).toString());
        assertEquals("21", codes.get(2).toString());
        assertEquals("22", codes.get(3).toString());
    }

    /**
     * Checks the smallest possible code space.
     *
     * @author Minh Dau
     */
    @Test
    void generatesSinglePossibleCode() {
        List<Code> codes = CodeSpace.allCodes(new GameConfig(1, 1, 12));

        assertEquals(1, codes.size());
        assertEquals("1", codes.get(0).getSymbol(0));
    }

    /**
     * Checks integer conversion preserves individual symbols.
     *
     * @author Minh Dau
     */
    @Test
    void convertsDigitsToCode() {
        Code code = CodeSpace.toCode(new int[] {1, 6, 2, 10});

        assertEquals(4, code.getLength());
        assertEquals("1", code.getSymbol(0));
        assertEquals("6", code.getSymbol(1));
        assertEquals("2", code.getSymbol(2));
        assertEquals("10", code.getSymbol(3));
    }

    /**
     * Checks random generation follows the supplied generator and rules.
     *
     * @author Minh Dau
     */
    @Test
    void generatesExpectedSeededRandomCode() {
        GameConfig config = new GameConfig(7, 10, 12);
        Random expected = new Random(123);
        Code code = CodeSpace.randomCode(config, new Random(123));

        assertEquals(7, code.getLength());

        for (int i = 0; i < code.getLength(); i++) {
            assertEquals(
                    Integer.toString(expected.nextInt(10) + 1),
                    code.getSymbol(i));
        }
    }

    /**
     * Checks repeated symbols are allowed in random generation.
     *
     * @author Minh Dau
     */
    @Test
    void randomCodeSupportsOneSymbol() {
        Code code = CodeSpace.randomCode(
                new GameConfig(4, 1, 12), new Random(123));

        assertEquals("1111", code.toString());
    }

    /**
     * Checks candidates are unrestricted before feedback exists.
     *
     * @author Minh Dau
     */
    @Test
    void emptyHistoryAcceptsCandidate() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());

        assertTrue(solver.isConsistent(code("1234")));
        assertEquals(0, solver.getHistory().size());
    }

    /**
     * Checks submitted guesses and feedback are recorded.
     *
     * @author Minh Dau
     */
    @Test
    void recordsGuessAndFeedback() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        Code guess = code("1122");
        Feedback feedback = new Feedback(1, 2, 4);

        solver.updateScore(guess, feedback);

        Move move = solver.getHistory().get(0);
        assertEquals(1, solver.getHistory().size());
        assertEquals(guess, move.getGuess());
        assertEquals(feedback, move.getFeedback());
    }

    /**
     * Checks reset clears previous guesses.
     *
     * @author Minh Dau
     */
    @Test
    void resetClearsHistory() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        solver.updateScore(code("1122"), new Feedback(0, 0, 4));

        solver.reset();

        assertTrue(solver.getHistory().isEmpty());
    }

    /**
     * Checks callers cannot modify the solver's history.
     *
     * @author Minh Dau
     */
    @Test
    void historyCannotBeModifiedExternally() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        solver.updateScore(code("1122"), new Feedback(0, 0, 4));

        assertThrows(UnsupportedOperationException.class,
                () -> solver.getHistory().clear());

        assertEquals(1, solver.getHistory().size());
    }

    /**
     * Checks a candidate consistent with multiple moves is accepted.
     *
     * @author Minh Dau
     */
    @Test
    void acceptsConsistentCandidate() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        solver.updateScore(code("1243"), new Feedback(2, 2, 4));
        solver.updateScore(code("5555"), new Feedback(0, 0, 4));

        assertTrue(solver.isConsistent(code("1234")));
    }

    /**
     * Checks disagreement in exact matches rejects a candidate.
     *
     * @author Minh Dau
     */
    @Test
    void rejectsWrongExactMatchCount() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        solver.updateScore(code("1234"), new Feedback(0, 0, 4));

        assertFalse(solver.isConsistent(code("1234")));
    }

    /**
     * Checks disagreement in misplaced matches rejects a candidate.
     *
     * @author Minh Dau
     */
    @Test
    void rejectsWrongMisplacedMatchCount() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        solver.updateScore(code("1234"), new Feedback(0, 0, 4));

        // No exact matches, but four misplaced matches.
        assertFalse(solver.isConsistent(code("4321")));
    }

    /**
     * Checks consistency evaluates moves beyond the first one.
     *
     * @author Minh Dau
     */
    @Test
    void rejectsDisagreementWithLaterMove() {
        ProbeSolver solver = new ProbeSolver(GameConfig.classic());
        solver.updateScore(code("1234"), new Feedback(4, 0, 4));
        solver.updateScore(code("1111"), new Feedback(0, 0, 4));

        assertFalse(solver.isConsistent(code("1234")));
    }

    /**
     * Checks random guesses follow the supplied random sequence.
     *
     * @author Minh Dau
     */
    @Test
    void randomSolverUsesGeneratorAcrossTurns() {
        GameConfig config = GameConfig.classic();
        RandomSolver solver = new RandomSolver(config, new Random(456));
        Random expected = new Random(456);

        assertEquals("RandomSolver", solver.getName());

        for (int turn = 0; turn < 5; turn++) {
            Code guess = solver.getNextMove();
            assertEquals(config.getCodeLength(), guess.getLength());

            for (int i = 0; i < guess.getLength(); i++) {
                assertEquals(
                        Integer.toString(expected.nextInt(6) + 1),
                        guess.getSymbol(i));
            }

            solver.updateScore(guess, new Feedback(0, 0, 4));
        }
    }

    /**
     * Checks the runner records games and resets history between games.
     *
     * @author Minh Dau
     */
    @Test
    void runnerResetsSolverBetweenGames() {
        GameConfig config = new GameConfig(1, 1, 1);
        ProbeSolver solver = new ProbeSolver(config);
        SolverRunner runner = new SolverRunner(config);

        SolverStats stats = runner.run(solver, 3);

        assertEquals(3, stats.getNumGames());
        assertEquals(1.0, stats.getMean(), 0.000001);
        assertEquals(1, stats.getShortest());
        assertEquals(1, stats.getLongest());

        // Only the last game's move should remain.
        assertEquals(1, solver.getHistory().size());

        // A subsequent batch must also start fresh.
        SolverStats nextBatch = runner.run(solver, 2);
        assertEquals(2, nextBatch.getNumGames());
        assertEquals(1, solver.getHistory().size());
    }

    /**
     * Checks the runner rejects nonpositive simulation counts.
     *
     * @author Minh Dau
     */
    @Test
    void runnerRejectsInvalidGameCounts() {
        GameConfig config = new GameConfig(1, 1, 1);
        SolverRunner runner = new SolverRunner(config);
        ProbeSolver solver = new ProbeSolver(config);

        assertThrows(IllegalArgumentException.class,
                () -> runner.run(solver, 0));
        assertThrows(IllegalArgumentException.class,
                () -> runner.run(solver, -1));
    }

    /**
     * Checks a null solver is rejected.
     *
     * @author Minh Dau
     */
    @Test
    void runnerRejectsNullSolver() {
        SolverRunner runner = new SolverRunner(GameConfig.classic());

        assertThrows(NullPointerException.class,
                () -> runner.run(null, 1));
    }

    /**
     * Creates a code from single-digit symbols.
     *
     * @param symbols the digits
     * @return the code
     * @author Minh Dau
     */
    private Code code(String symbols) {
        return new Code(symbols.split(""));
    }

    /**
     * Supplies predictable guesses for testing shared solver behavior.
     *
     * @author Minh Dau
     */
    private static class ProbeSolver extends Solver {

        /**
         * Creates a predictable solver.
         *
         * @param config the game settings
         * @author Minh Dau
         */
        ProbeSolver(GameConfig config) {
            super(config);
        }

        /**
         * Returns a code containing only the first symbol.
         *
         * @return the predictable guess
         * @author Minh Dau
         */
        @Override
        public Code getNextMove() {
            String[] symbols = new String[config.getCodeLength()];

            for (int i = 0; i < symbols.length; i++) {
                symbols[i] = "1";
            }

            return new Code(symbols);
        }

        /**
         * Returns the test solver's name.
         *
         * @return the display name
         * @author Minh Dau
         */
        @Override
        public String getName() {
            return "ProbeSolver";
        }
    }
}