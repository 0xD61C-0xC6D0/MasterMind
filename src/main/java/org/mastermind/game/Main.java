/* *****************************************
 * CSCI 205 - Software Engineering and Design
 * Fall 2026
 *
 * Name: Hyewon Park
 * Date: 10/19/2026
 * Time: 6:34 PM
 *
 * Project: csci205_hw
 * Package: org.example
 * Class: Main
 *
 * Description: Entry point that builds the game objects and starts the UI.
 *
 * ****************************************
 */

package org.mastermind.game;

import java.util.Scanner;

/**
 * Entry point for the Mastermind console game.
 *
 * @author Hyewon Park
 */
public class Main {

    /**
     * Creates the game configuration, game manager, and console UI,
     * then starts the game.
     *
     * @param args command-line arguments (not used)
     * @author Hyewon Park
     */
    public static void main(String[] args) {
        GameConfig config = GameConfig.classic();
        GameManager game = new GameManager(config);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleUi ui = new ConsoleUi(game, config, scanner);
            ui.run();
        }
    }
}