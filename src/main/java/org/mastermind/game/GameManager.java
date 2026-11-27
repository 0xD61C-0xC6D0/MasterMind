/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Minh Dau and Hyewon
 * Date: 10/19/2026
 * Time: 3:10 AM
 *
 *
 * Project: csci205_hw
 * Package: org.example
 * Class: GameManager
 *
 * Description:
 *
 * Generates the secret, validates guesses, tracks remaining turns, and determines whether the player wins or loses.
 */

package org.mastermind.game;

import java.util.Random;

/**
 * Manages the secret, guesses, and outcome of a Mastermind round.
 *
 * @author Minh Dau with chatgpt help
 */
public class GameManager {

    /** Settings used for every round. */
    private final GameConfig config;

    /** Scores guesses against the secret. */
    private final CodeScorer scorer;

    /** Generates random secret symbols. */
    private final Random random;

    /** The secret for the current round. */
    private Code secretCode;

    /** Number of valid guesses submitted in the current round. */
    private int guessesUsed;

    /** Whether the player has guessed the secret correctly. */
    private boolean won;

    /** Whether the configured guess limit applies to this game. */
    private final boolean enforceGuessLimit;

    /**
     * Creates a game manager with the configured guess limit.
     *
     * @param config the game settings
     * @author Minh Dau
     */
    public GameManager(GameConfig config) {
        this(config, true);
    }

    /**
     * Creates a game manager with an optional guess limit.
     *
     * @param config the game settings
     * @param enforceGuessLimit whether to enforce the configured guess limit
     * @throws IllegalArgumentException if config is null
     * @author Minh Dau
     */
    public GameManager(GameConfig config, boolean enforceGuessLimit) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "Game configuration cannot be null.");
        }

        this.config = config;
        this.enforceGuessLimit = enforceGuessLimit;
        scorer = new CodeScorer();
        random = new Random();
        startNewGame();
    }

    /**
     * Starts a fresh round with a new secret and no guesses used.
     *
     * @author Minh Dau with chatgpt help
     */
    public void startNewGame() {
        secretCode = generateSecretCode();
        guessesUsed = 0;
        won = false;
    }

    /**
     * Generates a secret using numeric symbols from one to numSymbols.
     * Repeated symbols are allowed.
     *
     * @return the generated secret
     * @author Minh Dau with chatgpt help
     */
    private Code generateSecretCode() {
        String[] symbols = new String[config.getCodeLength()];

        for (int i = 0; i < symbols.length; i++) {
            int value = random.nextInt(config.getNumSymbols()) + 1;
            symbols[i] = Integer.toString(value);
        }

        return new Code(symbols);
    }

    /**
     * Validates and scores a guess, consuming one turn.
     *
     * @param guess the player's guess
     * @return feedback for the guess
     * @throws IllegalStateException if the round has already ended
     * @throws IllegalArgumentException if the guess is null, has the wrong
     *         length, or contains an unavailable symbol
     * @author Minh Dau with chatgpt help
     */
    public Feedback submitGuess(Code guess) {
        if (isOver()) {
            throw new IllegalStateException("The round has already ended.");
        }

        validateGuess(guess);

        Feedback feedback = scorer.score(secretCode, guess);
        guessesUsed++;
        won = feedback.isCorrect();

        return feedback;
    }

    /**
     * Checks that a guess follows the configured numeric symbol rules.
     *
     * @param guess the guess to validate
     * @throws IllegalArgumentException if the guess is invalid
     * @author Minh Dau with chatgpt help
     */
    private void validateGuess(Code guess) {
        if (guess == null || guess.getLength() != config.getCodeLength()) {
            throw new IllegalArgumentException(
                    "Guess must contain " + config.getCodeLength()
                            + " symbols.");
        }

        for (int i = 0; i < guess.getLength(); i++) {
            String symbol = guess.getSymbol(i);
            int value;

            try {
                value = Integer.parseInt(symbol);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Invalid symbol: " + symbol, e);
            }

            if (value < 1 || value > config.getNumSymbols()
                    || !symbol.equals(Integer.toString(value))) {
                throw new IllegalArgumentException(
                        "Symbol must be between 1 and "
                                + config.getNumSymbols() + ": " + symbol);
            }
        }
    }

    /**
     * Returns the number of guesses used.
     *
     * @return valid guesses submitted this round
     * @author Minh Dau with chatgpt help
     */
    public int getGuessesUsed() {
        return guessesUsed;
    }

    /**
     * Returns the unused guess allowance.
     *
     * @return number of guesses remaining
     * @author Minh Dau with chatgpt help
     */
    public int getRemainingGuesses() {
        return config.getMaxGuesses() - guessesUsed;
    }

    /**
     * Checks whether the player won.
     *
     * @return true if the secret was guessed correctly
     * @author Minh Dau with chatgpt help
     */
    public boolean isWon() {
        return won;
    }

    /**
     * Checks whether the player won or reached an enforced guess limit.
     *
     * @return true if the round has ended
     * @author Minh Dau
     */
    public boolean isOver() {
        return won || (enforceGuessLimit
                && guessesUsed >= config.getMaxGuesses());
    }
}