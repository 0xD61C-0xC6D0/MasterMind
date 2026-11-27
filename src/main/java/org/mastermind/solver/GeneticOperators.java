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
 * Class: GeneticOperators
 *
 * Description:
 * Provides crossover, mutation, permutation, and inversion operations.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.GameConfig;

import java.util.Random;



/**
 * The ways a genetic algorithm makes new codes from old ones.
 * Each method returns a new Code and never changes its inputs.
 *
 * @author Hyewon Park
 */
public class GeneticOperators {

    /** The game rules (code length, symbol range). */
    private final GameConfig config;

    /** Random number generator. */
    private final Random random;

    /**
     * Creates genetic operators using the supplied rules and random generator.
     *
     * @param config the game rules
     * @param random the random number generator
     * @author Hyewon Park
     */
    public GeneticOperators(GameConfig config, Random random) {
        this.config = config;
        this.random = random;
    }

    /**
     * One-point crossover: the child takes positions before a random cut
     * from one parent and the rest from the other.
     *
     * @param mother a parent
     * @param father a parent
     * @return the child
     * @author Hyewon Park
     */
    public Code crossover(Code mother, Code father) {
        String[] child = symbolsOf(mother);
        String[] fatherSymbols = symbolsOf(father);
        if (child.length < 2) {
            return new Code(child);
        }
        int cut = 1 + random.nextInt(child.length - 1);
        for (int i = cut; i < child.length; i++) {
            child[i] = fatherSymbols[i];
        }
        return new Code(child);
    }

    /**
     * Replaces one random position with a random symbol 1..k.
     *
     * @param code the original
     * @return the mutated copy
     * @author Hyewon Park
     */
    public Code mutate(Code code) {
        String[] symbols = symbolsOf(code);
        int position = random.nextInt(symbols.length);
        symbols[position] =
                Integer.toString(random.nextInt(config.getNumSymbols()) + 1);
        return new Code(symbols);
    }

    /**
     * Swaps the symbols at two random positions.
     *
     * @param code the original
     * @return the permuted copy
     * @author Hyewon Park
     */
    public Code permute(Code code) {
        String[] symbols = symbolsOf(code);
        int first = random.nextInt(symbols.length);
        int second = random.nextInt(symbols.length);
        String temp = symbols[first];
        symbols[first] = symbols[second];
        symbols[second] = temp;
        return new Code(symbols);
    }

    /**
     * Reverses the symbols between two random positions.
     *
     * @param code the original
     * @return the inverted copy
     * @author Hyewon Park
     */
    public Code invert(Code code) {
        String[] symbols = symbolsOf(code);
        int start = random.nextInt(symbols.length);
        int end = random.nextInt(symbols.length);
        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }
        while (start < end) {
            String temp = symbols[start];
            symbols[start] = symbols[end];
            symbols[end] = temp;
            start++;
            end--;
        }
        return new Code(symbols);
    }

    /**
     * Copies a code's symbols into a new array that can be changed freely.
     *
     * @param code the code to copy
     * @return its symbols, in order
     * @author Hyewon Park
     */
    private static String[] symbolsOf(Code code) {
        String[] symbols = new String[code.getLength()];
        for (int i = 0; i < symbols.length; i++) {
            symbols[i] = code.getSymbol(i);
        }
        return symbols;
    }
}
