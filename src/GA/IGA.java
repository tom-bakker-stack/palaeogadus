package GA;

import Engine.Support.Tuple;
import GA.GeneticOperators.ICrossOver;
import GA.GeneticOperators.IFitness;
import GA.GeneticOperators.IMutate;
import GA.GeneticOperators.ISelection;

import java.util.List;

public interface IGA<C extends Number, S extends Number & Comparable<S>>
        extends
        ISelection<C, S>,
        ICrossOver<C, S>,
        IMutate<C>,
        IFitness<C, S>
{
    /**
     * Method to create an initial population
     * @return list of chromosomes
     */
    List<C[]> init();

    /**
     * Method which performs the operation as per genetic algorithm
     */
    void run();

    /**
     * Single iteration of the genetic algorithm
     * @return new scored offspring
     */
    List<Tuple<C[], S>> next();

    /**
     * Method to determine whether to terminate the GA
     * @return terminate?
     */
    boolean terminate();
}
