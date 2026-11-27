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
 * Class: RandomSolver
 *
 * Description:
 * Generates random guesses without using previous feedback.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.GameConfig;

import java.util.Random;

/**
 * Guesses a random code every turn and ignores all feedback.
 * The baseline the other solvers must beat.
 *
 * @author Hyewon Park
 */
public class RandomSolver extends Solver {

    /** Source of random guesses. */
    private final Random random;

    /**
     * Creates a random solver.
     *
     * @param config the game rules
     * @param random the random number generator (pass a seeded one in tests)
     * @author Hyewon Park
     */
    public RandomSolver(GameConfig config, Random random) {
        super(config);
        this.random = random;
    }

    /**
     * Generates a random guess without using previous feedback.
     *
     * @return a random valid code
     * @author Minh Dau
     */
    @Override
    public Code getNextMove() {
        return CodeSpace.randomCode(config, random);
    }

    /**
     * Returns the solver's display name.
     *
     * @return the name used in statistics reports
     * @author Hyewon Park
     */
    @Override
    public String getName() {
        return "RandomSolver";
    }
}
