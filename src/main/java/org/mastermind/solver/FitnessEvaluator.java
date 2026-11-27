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
 * Class: FitnessEvaluator
 *
 * Description:
 * Evaluates how well candidate codes match previous feedback.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.CodeScorer;
import org.mastermind.game.Feedback;
import java.util.List;

/**
 * Rates how close a code is to agreeing with every score so far.
 * Lower is better; 0 means it could be the secret.
 *
 * @author Hyewon Park
 */
public class FitnessEvaluator {

    /** Scores a candidate against past guesses. */
    private final CodeScorer scorer;

    /**
     * Creates an evaluator using the supplied scorer.
     *
     * @param scorer the scorer to use
     * @author Hyewon Park
     */
    public FitnessEvaluator(CodeScorer scorer) {
        this.scorer = scorer;
    }

    /**
     * Measures disagreement between predicted and recorded feedback.
     *
     * @param candidate a possible secret
     * @param history the moves played so far
     * @return zero if consistent, otherwise the total feedback difference
     * @author Minh Dau
     */
    public int evaluate(Code candidate, List<Move> history) {
        int total = 0;

        for (Move move : history) {
            Feedback predicted = scorer.score(candidate, move.getGuess());
            Feedback actual = move.getFeedback();

            total += Math.abs(
                    predicted.getExactMatches() - actual.getExactMatches());
            total += Math.abs(
                    predicted.getMisplacedMatches()
                            - actual.getMisplacedMatches());
        }

        return total;
    }
}
