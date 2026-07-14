package GA.Test;

import Engine.Support.Tuple;
import GA.AGA;
import GA.GeneticOperators.Operators.DoublePointCrossover;
import GA.GeneticOperators.ICrossOver;
import GA.GeneticOperators.ISelection;
import GA.GeneticOperators.Operators.RouletteSelector;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Simple GA to obtain a binary string just for testing purposes
 */
public class NumGA extends AGA<Integer, Integer> {


    ICrossOver<Integer, Integer> crossOver;
    ISelection<Integer, Integer> selection;

    Integer[] target;

    int chromosomeSize;

    /**
     * Constructor for NumGA
     *
     * @param target target bit string the population is evolving towards
     */
    public NumGA(Integer[] target) {
        super(100, target.length * 2, target.length, target.length, target.length/2);
        this.target         = target;
        this.chromosomeSize = this.target.length;
        this.selection = new RouletteSelector<>();
        this.crossOver = new DoublePointCrossover<>(this.X, selection);
    }

    /**
     * Random binary initialisation
     * @return the initial population
     */
    @Override
    public List<Integer[]> init() {
        return IntStream.range(0, this.Q)
                .mapToObj(i ->
                    IntStream.range(0, this.chromosomeSize)
                    .mapToObj(_ -> rand.nextInt(0, 2))
                    .toArray(Integer[]::new)
                )
                .toList();
    }


    /**
     * Binary mutation of the offspring
     * @param offspring offspring onw hich to perform mutation
     * @return mutated offspring
     */
    @Override
    public List<Integer[]> mutate(List<Integer[]> offspring) {
        rand.ints(this.M, 0, offspring.size()).forEach(index -> {
            offspring.set(index,
                Arrays.stream(offspring.get(index))
                        .map(g ->
                            rand.nextDouble() < (double) 1 /(offspring.get(index).length - 1) ? rand.nextInt(2) : g
                        ).toArray(Integer[]::new)
            );
        });
        return offspring;
    }

    /**
     * Simple distance measure between target and chromosome
     * @param chromosome to compute fitness for
     * @return (chromosome, fitness) tuple
     */
    @Override
    public Tuple<Integer[], Integer> fitness(Integer[] chromosome) {
        return new Tuple<>(chromosome,
                IntStream.range(0, chromosome.length)
                .map(i -> Math.abs(this.target[i] - chromosome[i]))
                .sum()
        );
    }

    /**
     * If we have perfect match return
     * @return terminate
     */
    @Override
    public boolean terminate() {
        return this.population != null && this.population.getFirst().second() == 0;
    }

    // Methods which are just a wrapper around crossover and sselection classes
    @Override
    public List<Integer[]> crossover(List<Tuple<Integer[], Integer>> population) {
        return this.crossOver.crossover(population);
    }

    @Override
    public List<Tuple<Integer[], Integer>> selection(List<Tuple<Integer[], Integer>> population, int size) {
        return this.selection.selection(population, size);
    }


    public static void main(String[] args) {
        // random bit string
        Integer[] target = new Integer[]{
                1, 0, 1, 1, 0, 1, 0, 0,
                1, 1, 0, 1, 0, 1, 1, 0,
                0, 1, 1, 0, 1, 0, 0, 1,
                1, 0, 1, 1, 0, 1, 0, 1
        };
        // setting up ga with this target
        NumGA test = new NumGA(target);
        test.run();
        // results in json format
        System.out.println(test);
    }


}
