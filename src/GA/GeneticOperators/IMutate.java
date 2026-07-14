package GA.GeneticOperators;

import java.util.List;

public interface IMutate<C extends Number>{

    /**
     * Method to perform the mutation on the population
     * @return mutated offspring
     */
    List<C[]> mutate(List<C[]> offspring);
}
