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
 * Class: Code
 *
 * Description:
 *
 * Represents an ordered sequence of symbols used as a secret or guess.
 */

package org.mastermind.game;

/**
 * Represents an ordered sequence of Mastermind symbols.
 *
 * @author Minh Dau with chagpt help
 */
public class Code {

    /** The symbols in their original order. */
    private final String[] symbols;

    /**
     * Creates a code from a defensive copy of the supplied symbols.
     *
     * @param symbols the ordered symbols
     * @throws IllegalArgumentException if the array is null or empty,
     *         or contains null or blank symbols
     * @author Minh Dau with chagpt help
     */
    public Code(String[] symbols) {
        if (symbols == null || symbols.length == 0) {
            throw new IllegalArgumentException(
                    "A code must contain at least one symbol.");
        }

        this.symbols = symbols.clone();

        for (String symbol : this.symbols) {
            if (symbol == null || symbol.isBlank()) {
                throw new IllegalArgumentException(
                        "Symbols cannot be null or blank.");
            }
        }
    }

    /**
     * Returns the symbol at an index.
     *
     * @param index the zero-based position
     * @return the symbol at that position
     * @throws IndexOutOfBoundsException if the index is outside the code
     * @author Minh Dau with chagpt help
     */
    public String getSymbol(int index) {
        return symbols[index];
    }

    /**
     * Returns the code length.
     *
     * @return number of symbols
     * @author Minh Dau with chagpt help
     */
    public int getLength() {
        return symbols.length;
    }

    /**
     * Joins the symbols into a display string.
     *
     * @return the code as text
     * @author Minh Dau with chagpt help
     */
    @Override
    public String toString() {
        return String.join("", symbols);
    }
}