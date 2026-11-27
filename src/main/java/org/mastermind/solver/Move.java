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
 * Class: Move
 *
 * Description:
 * Stores a submitted guess and its scoring feedback.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.Feedback;

/**
 * One row on the board: a guess a solver played and the score it got back.
 *
 * @author Hyewon Park
 */
public class Move {

    /** The code the solver played. */
    private final Code guess;

    /** The score the game returned for that guess. */
    private final Feedback feedback;

    /**
     * Creates a record of one played guess.
     *
     * @param guess    the code that was played
     * @param feedback the score it received
     * @author Hyewon Park
     */
    public Move(Code guess, Feedback feedback) {
        this.guess = guess;
        this.feedback = feedback;
    }

    /**
     * Returns the code that was played.
     *
     * @return the submitted guess
     * @author Hyewon Park
     */
    public Code getGuess() {
        return guess;
    }

    /**
     * Returns the feedback received for the guess.
     *
     * @return the recorded feedback
     * @author Hyewon Park
     */
    public Feedback getFeedback() {
        return feedback;
    }
}
