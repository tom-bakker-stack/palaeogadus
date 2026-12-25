import Experiments.Arena;
import GA.Core.GA;
import GUI.UI;
import Search.AEvaluate;
import Search.ASearch;
import Search.Agent;
import Search.Heuristics.*;
import Search.Search.NegaMaxAB;

import java.io.IOException;


/**
 * Entry point for the chess engine.
 *
 * The first program argument selects what to run:
 *   play  -> open the GUI and play against the search bot (default, no argument)
 *   ga    -> run the genetic algorithm that evolves the evaluation weights
 *   arena -> run a headless agent-versus-agent arena and write the results
 *
 * Examples:
 *   java Main          // opens the board to play
 *   java Main ga       // evolves the evaluation with the GA
 *   java Main arena    // plays a batch of bot-vs-bot games
 */
public class Main {

    // Two evaluation functions: e1 is the richer aggregate, e2 a lighter one
    public static final AEvaluate e1 = new Agg(new AEvaluate[]{new MaterialEval(), new PieceSquareEval(), new MobilityEval(), new ERandom()});
    public static final AEvaluate e2 = new Agg(new AEvaluate[]{new MaterialEval(), new MobilityEval(), new ERandom()});

    // Two search agents at the same depth: equal search (no depth handicap) but enough
    // horizon for tactics, so the evaluation is what decides the games during GA training;
    // shared by the arena and the GA
    static final ASearch s1 = new NegaMaxAB(3, e2);
    static final ASearch s2 = new NegaMaxAB(3, e1);

    static final Agent p1 = new Agent(s1);
    static final Agent p2 = new Agent(s2);

    // Number of games played in the headless arena
    static final int noGames = 100;
    // Folder to which the arena results are written
    static final String resultsPath = "./src/Experiments/Results";


    /**
     * Method to run a headless arena of agent versus agent games.
     *
     * @throws IOException if the results cannot be written to disk
     */
    public static void runArena() throws IOException {
        Arena arena = new Arena(p1, p2);
        long start = System.currentTimeMillis();
        // play the games and write the results to the results folder
        arena.playGames(noGames, resultsPath);
        long end = System.currentTimeMillis();
        System.out.println("Play time: " + (end - start) + "ms");
    }

    /**
     * Method to run the genetic algorithm that evolves the evaluation weights.
     */
    public static void runGA() {
        // N=100 iters, Q=40 pop, X=32 crossover, M=24 mutate, E=5 elites, s1/s2 agents, G=100 games, genes in [-100, 100]
        System.out.println("Running GA");
        GA ga = new GA(100, 40, 32, 24, 5, s1, s2, 100, -100, 100);
        ga.run();
        System.out.println(ga);
    }


    /**
     * Entry point; dispatches on the first argument (play, ga or arena).
     *
     * @param args the mode to run; an empty argument list opens the GUI
     */
    public static void main(String[] args) throws Exception {
        // default to opening the GUI when no mode is given
        String mode = args.length > 0 ? args[0].toLowerCase() : "play";
        switch (mode) {
            case "play"  -> new UI();     // open the board and play against the bot
            case "ga"    -> runGA();      // evolve the evaluation weights
            case "arena" -> runArena();   // headless agent vs agent games
            default      -> System.out.println("Unknown mode '" + mode + "'. Use: play | ga | arena");
        }
    }
}
