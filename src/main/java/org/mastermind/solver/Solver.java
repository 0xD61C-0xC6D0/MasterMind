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
 * Class: Solver
 *
 * Description:
 * Defines shared solver behavior and maintains guess history.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.CodeScorer;
import org.mastermind.game.Feedback;
import org.mastermind.game.GameConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A computer codebreaker. The game asks it for a guess with
 * {@link #getNextMove()}, then tells it the score with
 * {@link #updateScore(Code, Feedback)}. A solver never sees the secret.
 *
 * @author Hyewon Park
 */
public abstract class Solver {

    /** The rules of the game being solved (code length, symbols). */
    protected final GameConfig config;

    /** Used to score candidate codes against each other, never the secret. */
    protected final CodeScorer scorer;

    /** Every guess played so far this game, with its score. */
    private final List<Move> history;

    /**
     * Creates a solver for games with the given rules.
     *
     * @param config the game rules
     * @author Hyewon Park
     */
    protected Solver(GameConfig config) {
        this.config = config;
        this.scorer = new CodeScorer();
        this.history = new ArrayList<>();
    }

    /**
     * Gets ready for a brand-new game.
     *
     * @author Hyewon Park
     */
    public void reset() {
        history.clear();
        onReset();
    }

    /**
     * Records the score the game gave for the last guess.
     *
     * @param guess    the guess that was played
     * @param feedback the score it received
     * @author Hyewon Park
     */
    public void updateScore(Code guess, Feedback feedback) {
        history.add(new Move(guess, feedback));
        onScore(guess, feedback);
    }

    /**
     * Chooses the next code to play.
     *
     * @return the next guess
     */
    public abstract Code getNextMove();

    /**
     * Returns the solver's display name.
     *
     * @return the name used in statistics reports
     * @author Hyewon Park
     */
    public abstract String getName();

    /**
     * Hook for subclasses that keep extra state between games.
     * Does nothing by default.
     *
     * @author Hyewon Park
     */
    protected void onReset() {
    }

    /**
     * Hook for subclasses that react to each score.
     * Does nothing by default.
     *
     * @param guess    the guess that was played
     * @param feedback the score it received
     * @author Hyewon Park
     */
    protected void onScore(Code guess, Feedback feedback) {
    }

    /**
     * Returns a read-only view of the current game's history.
     *
     * @return the recorded guesses and their feedback
     * @author Hyewon Park
     */
    protected List<Move> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Checks whether a candidate agrees with every recorded score.
     *
     * @param candidate a possible secret
     * @return true if consistent with all previous feedback
     * @author Minh Dau
     */
    protected boolean isConsistent(Code candidate) {
        for (Move move : history) {
            Feedback predicted = scorer.score(candidate, move.getGuess());
            Feedback actual = move.getFeedback();

            if (predicted.getExactMatches() != actual.getExactMatches()
                    || predicted.getMisplacedMatches()
                    != actual.getMisplacedMatches()) {
                return false;
            }
        }

        return true;
    }
}
