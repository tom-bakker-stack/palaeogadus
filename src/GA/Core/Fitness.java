package GA.Core;

import Engine.Support.Tuple;
import Experiments.Arena;
import GA.GeneticOperators.IFitness;
import Search.AEvaluate;
import Search.ASearch;
import Search.Agent;
import Search.Heuristics.GeneticEval;
import Search.Heuristics.MaterialEval;

import java.util.Arrays;
import java.util.stream.IntStream;

public class Fitness implements IFitness<Integer, Integer> {

    // games in the match that decides whether the benchmark is replaced
    static final int MATCH = 1000;

    public int N;
    Agent a1, a2;
    public ASearch s1, s2;
    AEvaluate bestEval;

    /**
     * Constructor for Fitness
     *
     * @param s1 search algorithm used to evaluate chromosomes
     * @param s2 search algorithm used as the benchmark opponent
     * @param N  number of games to play per fitness evaluation
     */
    public Fitness(ASearch s1, ASearch s2, int N) {
        this.bestEval = new MaterialEval();
        this.s1 = s1;
        this.s2 = s2;
        this.N = N;

        this.a1 = new Agent(s1);
        // small epsilon keeps some variation between games without gifting easy wins
        this.a2 = new Agent(s2, 0.1f);
    }

    /**
     * Method to set the evaluation function used by the benchmark opponent
     *
     * @param bestEval evaluation function to use as the benchmark
     */
    public void setBestEval(AEvaluate bestEval) {
        this.bestEval = bestEval;
        this.s2.setEval(bestEval);
    }

    /**
     * Method to score a chromosome, i.e. calculate its fitness
     * For this chess variant this will be:
     * 1. play:
     *      - N/2 games as white
     *      - N/2 games as black
     * 2. track:
     *      - W: Win
     *      - L: Loss
     *      - D: Draw
     * 3. Fitness
     *      - W + 2/D
     *
     * @param chromosome to score
     * @return scored population, pairs are used for easy parallel processing
     */
    @Override
    public Tuple<Integer[], Integer> fitness(Integer[] chromosome) {
        int[] c = Arrays.stream(chromosome).mapToInt(Integer::intValue).toArray();
        GeneticEval e = new GeneticEval(c);

        s1.setEval(e);

        // lower is better: 0 means all games won, 2*N means all games lost
        return new Tuple<>(chromosome, play(a2, N));
    }

    /**
     * Method to play n games against an opponent, half as white and half as black
     *
     * @param opponent agent to play against
     * @param n        number of games
     * @return points lost: 0 means all games won, 2*n means all games lost
     */
    int play(Agent opponent, int n) {
        return IntStream.concat(
                IntStream.range(0, n/2).parallel().map(_ -> Arena.playGame(a1, opponent)),
                IntStream.range(0, n/2).parallel().map(_ -> 2 - Arena.playGame(opponent, a1))
        ).sum();
    }

    /**
     * Method to test whether a chromosome consistently beats the benchmark:
     * at least 55% of the points in a new match, without random moves from the benchmark
     *
     * @param chromosome to test
     * @return consistently better?
     */
    public boolean beatsBenchmark(Integer[] chromosome) {
        s1.setEval(new GeneticEval(Arrays.stream(chromosome).mapToInt(Integer::intValue).toArray()));
        return play(new Agent(s2), MATCH) <= 0.45 * 2 * MATCH;
    }

}
