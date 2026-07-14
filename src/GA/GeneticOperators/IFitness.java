package GA.GeneticOperators;

import Engine.Support.Tuple;

public interface IFitness<C extends Number, S extends Number & Comparable<S>>{

    /**
     * Method to score a chromosome, i.e. calculate its fitness
     * @param chromosome to score
     * @return scored population, pairs are used for easy parallel processing
     */
    Tuple<C[], S> fitness(C[] chromosome);
}
