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
 * Class: GameConfig
 *
 * Description:
 *
 * Stores the code length, number of available symbols, and maximum guesses.
 */

package org.mastermind.game;

/**
 * Stores the settings for a Mastermind game.
 *
 * @author Minh Dau with chatgpt help
 */
public class GameConfig {

    /** Number of positions in each code. */
    private final int codeLength;

    /** Number of available symbols, numbered from one. */
    private final int numSymbols;

    /** Maximum number of valid guesses per round. */
    private final int maxGuesses;

    /**
     * Creates a game configuration.
     *
     * @param codeLength number of code positions
     * @param numSymbols number of available symbols
     * @param maxGuesses maximum number of guesses
     * @throws IllegalArgumentException if any setting is not positive
     * @author Minh Dau with chatgpt help
     */
    public GameConfig(int codeLength, int numSymbols, int maxGuesses) {
        if (codeLength <= 0 || numSymbols <= 0 || maxGuesses <= 0) {
            throw new IllegalArgumentException(
                    "All game settings must be positive.");
        }

        this.codeLength = codeLength;
        this.numSymbols = numSymbols;
        this.maxGuesses = maxGuesses;
    }

    /**
     * Creates the classic four-position, six-symbol, twelve-guess settings.
     *
     * @return classic game settings
     * @author Minh Dau with chatgpt help
     */
    public static GameConfig classic() {
        return new GameConfig(4, 6, 12);
    }

    /**
     * Returns the code length.
     *
     * @return number of code positions
     * @author Minh Dau with chatgpt help
     */
    public int getCodeLength() {
        return codeLength;
    }

    /**
     * Returns the number of available symbols.
     *
     * @return symbol count
     * @author Minh Dau with chatgpt help
     */
    public int getNumSymbols() {
        return numSymbols;
    }

    /**
     * Returns the guess limit.
     *
     * @return maximum guesses per round
     * @author Minh Dau with chatgpt help
     */
    public int getMaxGuesses() {
        return maxGuesses;
    }
}