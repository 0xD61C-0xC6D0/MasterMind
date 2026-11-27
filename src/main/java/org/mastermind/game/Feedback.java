/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau and Hyewon
 * Date: 10/19/2026
 * Time: 3:10 AM
 *
 * Project: csci205_hw
 * Package: org.example
 * Class: Feedback
 *
 * Description:
 *
 * Stores the match counts and formats them using *, +, and -.
 */

package org.mastermind.game;

/**
 * Stores and formats the result of scoring a guess.
 *
 * @author Minh Dau with chatgpt help
 */
public class Feedback {

    /** Number of symbols in the correct positions. */
    private final int exactMatches;

    /** Number of correct symbols in incorrect positions. */
    private final int misplacedMatches;

    /** Number of positions in the code. */
    private final int codeLength;

    /**
     * Creates feedback for a guess.
     *
     * @param exactMatches number of exact matches
     * @param misplacedMatches number of misplaced matches
     * @param codeLength number of code positions
     * @throws IllegalArgumentException if the counts are invalid
     * @author Minh Dau with chatgpt help
     */
    public Feedback(int exactMatches, int misplacedMatches, int codeLength) {
        if (codeLength <= 0 || exactMatches < 0 || misplacedMatches < 0
                || (long) exactMatches + misplacedMatches > codeLength) {
            throw new IllegalArgumentException("Invalid feedback counts.");
        }

        this.exactMatches = exactMatches;
        this.misplacedMatches = misplacedMatches;
        this.codeLength = codeLength;
    }

    /**
     * Returns the exact match count.
     *
     * @return number of exact matches
     * @author Minh Dau with chatgpt help
     */
    public int getExactMatches() {
        return exactMatches;
    }

    /**
     * Returns the misplaced match count.
     *
     * @return number of misplaced matches
     * @author Minh Dau with chatgpt help
     */
    public int getMisplacedMatches() {
        return misplacedMatches;
    }

    /**
     * Checks whether every position matches.
     *
     * @return true if the guess is completely correct
     * @author Minh Dau with chatgpt help
     */
    public boolean isCorrect() {
        return exactMatches == codeLength;
    }

    /**
     * Formats exact matches, misplaced matches, and unmatched positions.
     *
     * @return feedback containing stars, plus signs, and hyphens
     * @author Minh Dau with chatgpt help
     */
    @Override
    public String toString() {
        int unmatched = codeLength - exactMatches - misplacedMatches;

        return "*".repeat(exactMatches)
                + "+".repeat(misplacedMatches)
                + "-".repeat(unmatched);
    }
}