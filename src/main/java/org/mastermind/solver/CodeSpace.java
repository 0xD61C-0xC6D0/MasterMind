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
 * Class: CodeSpace
 *
 * Description:
 * Generates all possible codes and random codes
 * that follow the configured game rules.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.GameConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Helpers for building codes that follow a game's rules: every possible
 * code, or a random one. Keeps this out of the individual solvers.
 *
 * @author Hyewon Park
 */
public final class CodeSpace {

    /** Utility class; not meant to be created. */
    private CodeSpace() {
    }

    /**
     * Lists every possible code (k^n of them; 1296 for the classic game).
     *
     * @param config the game rules
     * @return all codes, in a fixed order
     * @author Hyewon Park
     */
    public static List<Code> allCodes(GameConfig config) {
        int length = config.getCodeLength();
        int maxSymbol = config.getNumSymbols();
        List<Code> codes = new ArrayList<>();

        // Count like a car odometer whose digits run 1..k.
        int[] digits = new int[length];
        Arrays.fill(digits, 1);
        while (true) {
            codes.add(toCode(digits));

            int position = length - 1;
            while (position >= 0 && digits[position] == maxSymbol) {
                digits[position] = 1;
                position--;
            }
            if (position < 0) {
                return codes;
            }
            digits[position]++;
        }
    }

    /**
     * Makes a random code; repeated symbols allowed.
     *
     * @param config the game rules
     * @param random the random number generator to use
     * @return a random code
     * @author Hyewon Park
     */
    public static Code randomCode(GameConfig config, Random random) {
        int[] digits = new int[config.getCodeLength()];
        for (int i = 0; i < digits.length; i++) {
            digits[i] = random.nextInt(config.getNumSymbols()) + 1;
        }
        return toCode(digits);
    }

    /**
     * Turns an array of digits into a Code.
     *
     * @param digits the digits, each 1..k
     * @return the matching code
     * @author Hyewon Park
     */
    public static Code toCode(int[] digits) {
        String[] symbols = new String[digits.length];
        for (int i = 0; i < digits.length; i++) {
            symbols[i] = Integer.toString(digits[i]);
        }
        return new Code(symbols);
    }
}
