package GA.GeneticOperators.Operators;


import Engine.Support.Tuple;
import GA.AGA;
import GA.GeneticOperators.ISelection;

import java.util.List;
import java.util.stream.IntStream;

public class RouletteSelector<C extends Number, S extends Number & Comparable<S>> implements ISelection<C, S> {

    public RouletteSelector() {}

    /**
     * Roulette Wheel Selection
     * @param population the scored population on which to perform the selection
     * @param size number of chromosomes to select
     * @return parents; list of selected chromosomes
     */
    @Override
    public List<Tuple<C[], S>> selection(List<Tuple<C[], S>> population, int size) {
        return sample(Tuple.unZip(population).second(), size).stream().map(population::get).toList();
    }

    /**
     * Method to sample from a list of scores using the roulette wheel format
     * @param scores scores we use in our roulette wheel selection
     * @param samples number of samples we require
     * @return indices of the scores we have sampled
     */
    public static <E extends Number> List<Integer> sample(List<E> scores, int samples){
        // lower scores are better, so the weight of a score is its distance to the worst score
        double worst = scores.stream().mapToDouble(Number::doubleValue).max().getAsDouble();
        // Will store the scores
        double[] ranges = new double[scores.size()];
        // Initialise first value
        ranges[0] = worst - scores.getFirst().doubleValue();
        // cumsum
        for (int i = 1; i < ranges.length; i++)
            ranges[i] = ranges[i-1] + worst - scores.get(i).doubleValue();
        // uniformly sampling the
        return IntStream.range(0, samples).map(_ -> sample(ranges)).boxed().toList();
    }

    /**
     * Given an array of scores, cumulatively summed we sample based on this
     * @param cumScores scores in cumulative form we use as our probability
     * @return the index of the sampled value
     */
    static int sample(double[] cumScores){
        // uniformly sampling an index from our probabilistic ranges
        double value = AGA.rand.nextDouble(0, cumScores[cumScores.length-1] + 1);
        for(int i = 0; i < cumScores.length; i++)
            if(value <= cumScores[i])
                return i;
        return cumScores.length - 1;
    }

}
