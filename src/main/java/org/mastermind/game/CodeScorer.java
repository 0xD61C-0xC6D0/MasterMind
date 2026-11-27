/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau and Hyewon
 * Date: 10/19/2026
 * Time: 3:09 AM
 *
 * Project: csci205_hw
 * Package: org.example
 * Class: CodeScorer
 *
 * Description:
 *
 * Compares a guess with the secret and counts exact and misplaced matches without double-counting symbols.
 */

package org.mastermind.game;

import java.util.HashMap;
import java.util.Map;

/**
 * Compares guesses with secrets without counting symbols more than once.
 *
 * @author Minh Dau with chatgpt help
 */
public class CodeScorer {

    /**
     * Scores a guess against a secret of the same length.
     *
     * @param secret the answer code
     * @param guess the player's guess
     * @return the scoring feedback
     * @throws IllegalArgumentException if either code is null
     *         or their lengths differ
     * @author Minh Dau with chatgpt help
     */
    public Feedback score(Code secret, Code guess) {
        if (secret == null || guess == null) {
            throw new IllegalArgumentException("Codes cannot be null.");
        }

        if (secret.getLength() != guess.getLength()) {
            throw new IllegalArgumentException(
                    "Secret and guess must have the same length.");
        }

        int exactMatches = 0;
        int misplacedMatches = 0;
        Map<String, Integer> remainingSymbols = new HashMap<>();

        // Count exact matches and collect unmatched secret symbols.
        for (int i = 0; i < secret.getLength(); i++) {
            String secretSymbol = secret.getSymbol(i);

            if (secretSymbol.equals(guess.getSymbol(i))) {
                exactMatches++;
            } else {
                remainingSymbols.put(
                        secretSymbol,
                        remainingSymbols.getOrDefault(secretSymbol, 0) + 1);
            }
        }

        // Match only guess positions that were not exact matches.
        for (int i = 0; i < guess.getLength(); i++) {
            String guessSymbol = guess.getSymbol(i);

            if (secret.getSymbol(i).equals(guessSymbol)) {
                continue;
            }

            int available = remainingSymbols.getOrDefault(guessSymbol, 0);

            if (available > 0) {
                misplacedMatches++;
                remainingSymbols.put(guessSymbol, available - 1);
            }
        }

        return new Feedback(
                exactMatches, misplacedMatches, secret.getLength());
    }
}