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
 * Class: GeneticAlgorithmSolver
 *
 * Description:
 * Uses a genetic algorithm to find promising Mastermind guesses.
 *
 * *****************************************
 */

package org.mastermind.solver;

import org.mastermind.game.Code;
import org.mastermind.game.GameConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;



/**
 * Evolves a population of codes toward ones that agree with every score so
 * far, then plays one of those. Uses {@link GeneticOperators} for crossover
 * and mutation and {@link FitnessEvaluator} to rate codes. Based on the
 * approach of Berghman, Goossens and Leus (2009).
 *
 * @author Hyewon Park
 * @see <a href="https://en.wikipedia.org/wiki/Mastermind_(board_game)">
 *      Mastermind (Wikipedia)</a>
 */
public class GeneticAlgorithmSolver extends Solver {

    /** Codes in each generation. */
    private static final int POPULATION_SIZE = 150;

    /** Give up evolving a turn after this many generations. */
    private static final int MAX_GENERATIONS = 100;

    /** Stop early once this many eligible codes are found. */
    private static final int MAX_ELIGIBLE = 60;

    /** How many random codes compete in each tournament selection. */
    private static final int TOURNAMENT_SIZE = 3;

    /** Chance that a child gets one random symbol changed. */
    private static final double MUTATION_RATE = 0.03;

    /** Chance that a child gets two positions swapped. */
    private static final double PERMUTATION_RATE = 0.03;

    /** Chance that a child gets a slice reversed. */
    private static final double INVERSION_RATE = 0.02;

    /** Shared random number generator. */
    private final Random random;

    /** Crossover, mutation, permutation and inversion. */
    private final GeneticOperators operators;

    /** Rates how well a code fits the history. */
    private final FitnessEvaluator fitness;

    /**
     * Fitness values already worked out this turn. There are only k^n
     * distinct codes, so remembering them saves a lot of repeated scoring.
     */
    private final Map<Code, Integer> fitnessCache;

    /**
     * Creates a genetic algorithm solver.
     *
     * @param config the game rules
     * @param random the random number generator (seeded in tests)
     * @author Hyewon Park
     */
    public GeneticAlgorithmSolver(GameConfig config, Random random) {
        super(config);
        this.random = random;
        this.operators = new GeneticOperators(config, random);
        this.fitness = new FitnessEvaluator(scorer);
        this.fitnessCache = new HashMap<>();
    }

    @Override
    public Code getNextMove() {
        if (getHistory().isEmpty()) {
            return openingGuess();
        }

        Set<Code> eligible = evolveEligibleCodes();
        if (eligible.isEmpty()) {
            // Rare: evolution found nothing consistent this turn.
            return CodeSpace.randomCode(config, random);
        }
        List<Code> choices = new ArrayList<>(eligible);
        return choices.get(random.nextInt(choices.size()));
    }

    /**
     * The fixed first guess: "1123" in the classic game. Generalized as
     * all 1s, then a 2, then a 3 in the last position.
     *
     * @return the opening guess
     * @author Hyewon Park
     */
    private Code openingGuess() {
        int length = config.getCodeLength();
        int maxSymbol = config.getNumSymbols();
        int[] digits = new int[length];
        for (int i = 0; i < length; i++) {
            digits[i] = 1;
        }
        if (length >= 2) {
            digits[length - 2] = Math.min(2, maxSymbol);
        }
        if (length >= 1) {
            digits[length - 1] = Math.min(3, maxSymbol);
        }
        return CodeSpace.toCode(digits);
    }

    /**
     * Returns a code's fitness against the current history, reusing the
     * value if it was already worked out this turn.
     *
     * @param code the code to rate
     * @return its fitness (0 means consistent with every score)
     * @author Hyewon Park
     */
    private int fitnessOf(Code code) {
        return fitnessCache.computeIfAbsent(code,
                c -> fitness.evaluate(c, getHistory()));
    }

    /**
     * Checks whether this code was already played in the current game.
     *
     * @param code the code to check
     * @return true if it has been guessed before
     * @author Hyewon Park
     */
    private boolean alreadyPlayed(Code code) {
        for (Move move : getHistory()) {
            if (move.getGuess().equals(code)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Runs generations and collects codes that are consistent with every
     * score so far (fitness 0).
     *
     * @return the eligible codes found
     * @author Hyewon Park
     */
    private Set<Code> evolveEligibleCodes() {
        // The history changed since last turn, so old fitness values are stale.
        fitnessCache.clear();

        List<Code> population = new ArrayList<>();
        for (int i = 0; i < POPULATION_SIZE; i++) {
            population.add(CodeSpace.randomCode(config, random));
        }

        Set<Code> eligible = new LinkedHashSet<>();
        int generation = 0;
        while (generation < MAX_GENERATIONS && eligible.size() < MAX_ELIGIBLE) {
            population = nextGeneration(population);
            for (Code code : population) {
                if (fitnessOf(code) == 0
                        && !alreadyPlayed(code)) {
                    eligible.add(code);
                }
            }
            generation++;
        }
        return eligible;
    }

    /**
     * Builds the next generation from the current one.
     *
     * @param population the current generation
     * @return the next generation, same size
     * @author Hyewon Park
     */
    private List<Code> nextGeneration(List<Code> population) {
        List<Code> next = new ArrayList<>(POPULATION_SIZE);
        while (next.size() < POPULATION_SIZE) {
            Code mother = selectParent(population);
            Code father = selectParent(population);
            Code child = operators.crossover(mother, father);

            if (random.nextDouble() < MUTATION_RATE) {
                child = operators.mutate(child);
            }
            if (random.nextDouble() < PERMUTATION_RATE) {
                child = operators.permute(child);
            }
            if (random.nextDouble() < INVERSION_RATE) {
                child = operators.invert(child);
            }
            next.add(child);
        }
        return next;
    }

    /**
     * Tournament selection: pick a few codes at random and return the one
     * with the best (lowest) fitness.
     *
     * @param population the current generation
     * @return a parent code
     * @author Hyewon Park
     */
    private Code selectParent(List<Code> population) {
        Code best = null;
        int bestFitness = Integer.MAX_VALUE;
        for (int i = 0; i < TOURNAMENT_SIZE; i++) {
            Code contender = population.get(random.nextInt(population.size()));
            int score = fitnessOf(contender);
            if (score < bestFitness) {
                best = contender;
                bestFitness = score;
            }
        }
        return best;
    }

    @Override
    public String getName() {
        return "GeneticAlgorithmSolver";
    }
}
