/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau
 * Date: 10/28/2026
 * Time: 11:33 PM
 *
 * Project: csci205_hw
 * Package: org.mastermind.solver
 * Class: FitnessEvaluatorTest
 *
 * Description:
 *
 * Test FitnessEvaluator
 */

package org.mastermind.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.mastermind.game.Code;
import org.mastermind.game.CodeScorer;
import org.mastermind.game.Feedback;

import java.util.List;

/**
 * Tests candidate fitness against recorded guess feedback.
 *
 * @author Minh Dau
 */
class FitnessEvaluatorTest {

    /** Evaluator used by these tests. */
    private final FitnessEvaluator evaluator =
            new FitnessEvaluator(new CodeScorer());

    /**
     * Checks that no history produces no disagreement.
     *
     * @author Minh Dau
     */
    @Test
    void emptyHistoryHasZeroFitness() {
        Code candidate = new Code(new String[] {"1", "2", "3", "4"});

        assertEquals(0, evaluator.evaluate(candidate, List.of()));
    }

    /**
     * Checks that a candidate matching recorded feedback has zero fitness.
     *
     * @author Minh Dau
     */
    @Test
    void consistentCandidateHasZeroFitness() {
        Code candidate = new Code(new String[] {"1", "2", "3", "4"});
        Code guess = new Code(new String[] {"1", "2", "4", "3"});
        Move move = new Move(guess, new Feedback(2, 2, 4));

        assertEquals(0, evaluator.evaluate(candidate, List.of(move)));
    }

    /**
     * Checks that exact and misplaced differences both contribute.
     *
     * @author Minh Dau
     */
    @Test
    void inconsistentCandidateHasExpectedPenalty() {
        Code candidate = new Code(new String[] {"1", "1", "1", "1"});
        Code guess = new Code(new String[] {"1", "2", "4", "3"});
        Move move = new Move(guess, new Feedback(2, 2, 4));

        // Predicted: one exact, zero misplaced.
        // Penalty: |1 - 2| + |0 - 2| = 3.
        assertEquals(3, evaluator.evaluate(candidate, List.of(move)));
    }

    /**
     * Checks that penalties accumulate across every recorded move.
     *
     * @author Minh Dau
     */
    @Test
    void addsPenaltiesAcrossHistory() {
        Code candidate = new Code(new String[] {"1", "1", "1", "1"});

        Move first = new Move(
                new Code(new String[] {"1", "2", "4", "3"}),
                new Feedback(2, 2, 4));

        Move second = new Move(
                new Code(new String[] {"2", "2", "2", "2"}),
                new Feedback(1, 0, 4));

        // First move contributes 3; second contributes 1.
        assertEquals(4, evaluator.evaluate(
                candidate, List.of(first, second)));
    }
}