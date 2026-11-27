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
 * Class: MiniMaxSolver
 *
 * Description:
 * Chooses guesses that minimize the worst-case remaining candidates.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.Feedback;
import org.mastermind.game.GameConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;



/**
 * Knuth's five-guess algorithm. Keeps every code that could still be the
 * secret and always plays the guess whose worst-case outcome leaves the
 * fewest possibilities.
 *
 * @author Hyewon Park
 * @see <a href="https://github.com/NathanDuran/Mastermind-Five-Guess-Algorithm">
 *      Mastermind-Five-Guess-Algorithm</a>
 */
public class MiniMaxSolver extends Solver {

    /** Every code in the game; the set of guesses it may play. */
    private final List<Code> allCodes;

    /** Codes that could still be the secret. */
    private List<Code> candidates;

    /**
     * Creates a Knuth minimax solver.
     *
     * @param config the game rules
     * @author Hyewon Park
     */
    public MiniMaxSolver(GameConfig config) {
        super(config);
        this.allCodes = CodeSpace.allCodes(config);
        this.candidates = new ArrayList<>(allCodes);
    }

    @Override
    protected void onReset() {
        candidates = new ArrayList<>(allCodes);
    }

    @Override
    protected void onScore(Code guess, Feedback feedback) {
        // A candidate survives only if, had it been the secret, this guess
        // would have received exactly this score.
        candidates.removeIf(c -> !scorer.score(c, guess).equals(feedback));
    }

    @Override
    public Code getNextMove() {
        if (getHistory().isEmpty()) {
            return openingGuess();
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        return pickMinimaxGuess();
    }

    /**
     * Finds the guess whose worst-case score leaves the fewest candidates.
     *
     * @return the best guess
     * @author Hyewon Park
     */
    private Code pickMinimaxGuess() {
        // A Set makes "is this guess still a candidate?" a fast lookup.
        Set<Code> candidateSet = new HashSet<>(candidates);
        Code bestGuess = null;
        int bestWorstCase = Integer.MAX_VALUE;
        boolean bestIsCandidate = false;

        for (Code guess : allCodes) {
            int worstCase = worstCaseRemaining(guess);
            boolean isCandidate = candidateSet.contains(guess);

            // Smaller worst case wins. On a tie, prefer a guess that could
            // itself be the secret, since it might win right away.
            if (worstCase < bestWorstCase
                    || (worstCase == bestWorstCase && isCandidate
                        && !bestIsCandidate)) {
                bestGuess = guess;
                bestWorstCase = worstCase;
                bestIsCandidate = isCandidate;
            }
        }
        return bestGuess;
    }

    /**
     * If we played this guess, how many candidates could be left in the
     * worst case?
     *
     * @param guess a code we might play
     * @return size of the biggest group of candidates sharing one score
     * @author Hyewon Park
     */
    private int worstCaseRemaining(Code guess) {
        Map<Feedback, Integer> groupSizes = new HashMap<>();
        for (Code candidate : candidates) {
            Feedback feedback = scorer.score(candidate, guess);
            groupSizes.merge(feedback, 1, Integer::sum);
        }

        int largest = 0;
        for (int size : groupSizes.values()) {
            largest = Math.max(largest, size);
        }
        return largest;
    }

    /**
     * Knuth's opening guess, generalized: first half 1s, second half 2s
     * ("1122" in the classic game).
     *
     * @return the opening guess
     * @author Hyewon Park
     */
    private Code openingGuess() {
        int length = config.getCodeLength();
        int[] digits = new int[length];
        for (int i = 0; i < length; i++) {
            digits[i] = (i < length / 2) ? 1 : 2;
        }
        return CodeSpace.toCode(digits);
    }

    @Override
    public String getName() {
        return "MiniMaxSolver";
    }
}
