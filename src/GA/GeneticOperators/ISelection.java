package GA.GeneticOperators;

import Engine.Support.Tuple;

import java.util.List;

public interface ISelection<C extends Number, S extends Number & Comparable<S>> {

    /**
     * Method to perform the selection on the population for reproduction
     * @param population the scored population on which to perform the selection
     * @param size number of chromosomes to select
     * @return parents; list of selected chromosomes
     */
    List<Tuple<C[], S>> selection(List<Tuple<C[], S>> population, int size);

}
