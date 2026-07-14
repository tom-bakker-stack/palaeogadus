package GA.GeneticOperators.Operators;

import Engine.Support.Tuple;
import GA.AGA;
import GA.GeneticOperators.ICrossOver;
import GA.GeneticOperators.ISelection;


import java.util.List;

public class DoublePointCrossover<C extends Number, S extends Number & Comparable<S>> implements ICrossOver<C, S> {

    /** Number of chromosomes to perform crossover */
    int X;

    /** Selection mechanism used to pick the pairs */
    ISelection<C, S> selection;

    /**
     * Constructor for DoublePointCrossover
     *
     * @param X         number of chromosomes to perform crossover on
     * @param selection selection mechanism used to pick the pairs
     */
    public DoublePointCrossover(int X, ISelection<C, S> selection) {
        this.X = X;
        this.selection = selection;
    }

    /**
     * Method to perform double point crossover
     * @param population the scored population on which to perform the selection
     * @return offspring; chromosomes after crossover
     */
    @Override
    public List<C[]> crossover(List<Tuple<C[], S>> population) {
        // Selecting parents
        List<Tuple<C[], C[]>> pairs = Tuple.zip(
                this.selection.selection(population, X/2).stream().map(Tuple::first).toList(),
                this.selection.selection(population, X/2).stream().map(Tuple::first).toList()
        );
        // Performing crossover
        return Tuple.linearize(pairs.stream().map(this::crossover).toList());
    }

    /**
     * Method to perform the double point crossover on a single chromosome pair
     * @param pair (chromosome, chromosome) to perform the crossover on
     * @return the offspring
     */
    public Tuple<C[], C[]> crossover(Tuple<C[], C[]> pair) {
        // place-holder for offspring
        C[] c1 = pair.first().clone();
        C[] c2 = pair.second().clone();
        // ensuring dimensions match
        assert c1.length == c2.length;

        // Picking crossover points
        Tuple<Integer, Integer> indices = new Tuple<>(AGA.rand.nextInt(c1.length),  AGA.rand.nextInt(c2.length));
        if(indices.first() > indices.second())
            indices = indices.swap();
        else if(indices.first().equals(indices.second()))
            indices = new  Tuple<>(indices.first(), indices.second() + 1);

        // Performing the crossover
        System.arraycopy(pair.first(), indices.first(), c2,  indices.first(), c2.length - indices.second());
        System.arraycopy(pair.second(), indices.first(), c1,  indices.first(), c1.length - indices.second());

        return new Tuple<>(c1, c2);
    }
}
