package GA.GeneticOperators;

import Engine.Support.Tuple;

import java.util.List;

public interface ICrossOver<C extends Number, S extends Number & Comparable<S>>{

    /**
     * Method to perform the crossover on the population
     * @param population the scored population on which to perform the selection
     * @return offspring; chromosomes after crossover
     */
    List<C[]> crossover(List<Tuple<C[], S>> population);

}
