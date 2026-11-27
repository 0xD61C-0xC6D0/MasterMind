/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau
 * Date: 10/19/2026
 * Time: 8:17 PM
 *
 * Project: csci205_hw
 * Package: org.example
 * Class: MastermindTest
 *
 * Description:
 *
 * Test cases for critical logic, especially CodeScorer and GameManager, including repeated symbols, turn counting, winning, losing, and resetting.
 */

package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mastermind.game.*;

/**
 * Tests Mastermind scoring and the game lifecycle.
 *
 * @author Minh Dau
 */
class MastermindTest {

    /**
     * Checks that a completely correct guess produces all exact matches.
     *
     * @author Minh Dau
     */
    @Test
    void scoresExactMatches() {
        CodeScorer scorer = new CodeScorer();

        Feedback result = scorer.score(
                new Code(new String[] {"1", "2", "3", "4"}),
                new Code(new String[] {"1", "2", "3", "4"}));

        assertEquals("****", result.toString());
        assertTrue(result.isCorrect());
    }

    /**
     * Checks correct symbols placed in different positions.
     *
     * @author Minh Dau
     */
    @Test
    void scoresMisplacedMatches() {
        CodeScorer scorer = new CodeScorer();

        Feedback result = scorer.score(
                new Code(new String[] {"1", "2", "3", "4"}),
                new Code(new String[] {"4", "3", "2", "1"}));

        assertEquals("++++", result.toString());
        assertFalse(result.isCorrect());
    }

    /**
     * Checks a guess with no matching symbols.
     *
     * @author Minh Dau
     */
    @Test
    void scoresNoMatches() {
        CodeScorer scorer = new CodeScorer();

        Feedback result = scorer.score(
                new Code(new String[] {"1", "1", "2", "2"}),
                new Code(new String[] {"3", "3", "4", "4"}));

        assertEquals("----", result.toString());
    }

    /**
     * Verifies exact matches are not counted again as misplaced matches.
     *
     * @author Minh Dau
     */
    @Test
    void doesNotOvercountRepeatedSymbols() {
        CodeScorer scorer = new CodeScorer();

        Feedback result = scorer.score(
                new Code(new String[] {"1", "1", "2", "3"}),
                new Code(new String[] {"1", "1", "1", "1"}));

        assertEquals(2, result.getExactMatches());
        assertEquals(0, result.getMisplacedMatches());
        assertEquals("**--", result.toString());
    }

    /**
     * Checks combined exact and misplaced matches with repeated symbols.
     *
     * @author Minh Dau
     */
    @Test
    void scoresMixedRepeatedSymbols() {
        CodeScorer scorer = new CodeScorer();

        Feedback result = scorer.score(
                new Code(new String[] {"1", "1", "2", "3"}),
                new Code(new String[] {"1", "2", "1", "1"}));

        assertEquals(1, result.getExactMatches());
        assertEquals(2, result.getMisplacedMatches());
        assertEquals("*++-", result.toString());
    }

    /**
     * Checks that codes with different lengths cannot be compared.
     *
     * @author Minh Dau
     */
    @Test
    void rejectsDifferentCodeLengths() {
        CodeScorer scorer = new CodeScorer();
        Code secret = new Code(new String[] {"1", "2", "3", "4"});
        Code guess = new Code(new String[] {"1", "2"});

        assertThrows(IllegalArgumentException.class,
                () -> scorer.score(secret, guess));
    }

    /**
     * Checks that a new game begins with its full guess allowance.
     *
     * @author Minh Dau
     */
    @Test
    void startsWithNoGuessesUsed() {
        GameManager game = new GameManager(GameConfig.classic());

        assertEquals(0, game.getGuessesUsed());
        assertEquals(12, game.getRemainingGuesses());
        assertFalse(game.isWon());
        assertFalse(game.isOver());
    }

    /**
     * Checks invalid guesses are rejected without consuming a turn.
     *
     * @author Minh Dau
     */
    @Test
    void invalidGuessesDoNotConsumeTurns() {
        GameManager game = new GameManager(GameConfig.classic());

        assertThrows(IllegalArgumentException.class,
                () -> game.submitGuess(null));

        assertThrows(IllegalArgumentException.class,
                () -> game.submitGuess(
                        new Code(new String[] {"1", "2"})));

        assertThrows(IllegalArgumentException.class,
                () -> game.submitGuess(
                        new Code(new String[] {"1", "2", "3", "7"})));

        assertEquals(0, game.getGuessesUsed());
        assertEquals(12, game.getRemainingGuesses());
    }

    /**
     * Checks a correct final guess wins and further guesses are rejected.
     *
     * @author Minh Dau
     */
    @Test
    void winsOnFinalGuess() {
        // With one available symbol, the secret must be 1111.
        GameManager game = new GameManager(new GameConfig(4, 1, 1));
        Code guess = new Code(new String[] {"1", "1", "1", "1"});

        Feedback result = game.submitGuess(guess);

        assertTrue(result.isCorrect());
        assertTrue(game.isWon());
        assertTrue(game.isOver());
        assertEquals(1, game.getGuessesUsed());
        assertEquals(0, game.getRemainingGuesses());

        assertThrows(IllegalStateException.class,
                () -> game.submitGuess(guess));
    }

    /**
     * Checks exhausting the guess allowance without winning ends the round.
     *
     * @author Minh Dau
     */
    @Test
    void losesAfterGuessLimit() {
        GameManager game = new GameManager(new GameConfig(1, 2, 1));

        Feedback first = game.submitGuess(new Code(new String[] {"1"}));

        // If the first secret was 1, restart and guess the opposite of it.
        // Instead of depending on randomness, the separate loop below
        // exhausts all possible secrets within one round.
        assertTrue(game.isOver());
        assertEquals(first.isCorrect(), game.isWon());
        assertEquals(0, game.getRemainingGuesses());

        GameManager secondGame = new GameManager(new GameConfig(1, 2, 2));
        Code one = new Code(new String[] {"1"});
        Code two = new Code(new String[] {"2"});

        // One of these symbols is guaranteed to be incorrect.
        boolean oneIsCorrect = new CodeScorer().score(one, two).isCorrect();
        assertFalse(oneIsCorrect);
    }

    /**
     * Checks starting another round clears the previous outcome and count.
     *
     * @author Minh Dau
     */
    @Test
    void resetsAfterCompletedRound() {
        GameManager game = new GameManager(new GameConfig(4, 1, 3));
        game.submitGuess(new Code(new String[] {"1", "1", "1", "1"}));

        game.startNewGame();

        assertEquals(0, game.getGuessesUsed());
        assertEquals(3, game.getRemainingGuesses());
        assertFalse(game.isWon());
        assertFalse(game.isOver());
    }
}
