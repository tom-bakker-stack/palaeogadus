package GA.Core;

import Engine.Support.TriTuple;
import Engine.Support.Tuple;
import Experiments.Arena;
import Search.Agent;
import Search.Heuristics.GeneticEval;
import Search.Search.NegaMaxAB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;


public class TournamentFitness {

    int N;

    /**
     * Constructor for TournamentFitness
     *
     * @param N number of games to play per fitness evaluation
     */
    public TournamentFitness(int N) {
        this.N = N;
    }

    /**
     * Method to score a population via tournament play (not yet implemented)
     *
     * @param pool population of chromosomes to score
     * @return scored population
     */
    public List<Tuple<Integer[], Integer>> fitness(List<Integer[]> pool){
        return null;
    }


    /**
     * Method to randomly pair up chromosomes from the population
     *
     * @param pool population of chromosomes to pair
     * @return pairs of chromosomes to compete against each other
     */
    public static List<Tuple<Integer[], Integer[]>> createPairs(List<Integer[]> pool){
        List<Integer> indices = new ArrayList<>(IntStream.range(0, pool.size()).boxed().toList());
        // shuffling indices so pairing is random
        Collections.shuffle(indices);
        return IntStream.range(0, pool.size()/2)
                .mapToObj(i -> new Tuple<>(
                        pool.get(indices.get(i*2)),
                        pool.get(indices.get(i*2 + 1))
                ))
                .toList();
    }

    /**
     * Method to create an agent from a chromosome
     *
     * @param chromosome chromosome to build the agent's evaluation function from
     * @return agent using the chromosome's evaluation function
     */
    public static Agent getAgent(int[] chromosome){
        return new Agent(new NegaMaxAB(3, new GeneticEval(chromosome)));
    }

    /**
     * Method to play out a tournament between paired chromosomes
     *
     * @param pairs pairs of chromosomes to play against each other
     * @return results; chromosome pairs with their game outcome
     */
    public static List<TriTuple<int[], int[], Integer>> playTournament(List<Tuple<Integer[], Integer[]>> pairs){
        return pairs.stream()
                .map(TournamentFitness::simplify)
                .map(pair -> new TriTuple<>(pair.first(), pair.second(), play(pair.first(), pair.second())))
                .toList();
    }

    /**
     * Method to unbox a chromosome pair from boxed Integer arrays into primitive int arrays
     *
     * @param pair tuple of boxed chromosomes
     * @return the same pair as primitive int arrays
     */
    public static Tuple<int[], int[]> simplify(Tuple<Integer[], Integer[]> pair){
        return new Tuple<>(
                Arrays.stream(pair.first()).mapToInt(Integer::intValue).toArray(),
                Arrays.stream(pair.second()).mapToInt(Integer::intValue).toArray()
        );
    }

    /**
     * Method to play a chromosome pair against each other, alternating colours
     *
     * @param c1 first chromosome
     * @param c2 second chromosome
     * @return combined score of both games from c1's perspective
     */
    public static int play(int[] c1, int[] c2){
        Agent a = getAgent(c1), b = getAgent(c2);
        // playing both colours to cancel out first-move advantage
        return 4 - (Arena.playGame(a, b) + (2 - Arena.playGame(b, a)));
    }
}
