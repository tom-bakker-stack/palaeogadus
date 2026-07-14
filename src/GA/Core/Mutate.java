package GA.Core;

import GA.AGA;
import GA.GeneticOperators.IMutate;

import java.util.Arrays;
import java.util.List;

public class Mutate implements IMutate<Integer> {
    int M, LB, UB, STEP;

    /**
     * Mutation operation for a chromosome
     * @param M number of chromosomes to mutate
     * @param LB lower bound on the mutation operator
     * @param UB upper bound on the mutation operator
     */
    public Mutate(int M, int LB, int UB) {
        this.M = M;
        this.LB = LB;
        this.UB = UB;
        // step size for a single mutation: a tenth of the gene range, at least 1
        this.STEP = Math.max(1, (UB - LB) / 10);
    }

    /**
     * Method to perform the mutation on the population
     * Random uniform mutation on subpopulation
     *
     * @param offspring, mutated offspring
     * @return mutated offspring
     */
    @Override
    public List<Integer[]> mutate(List<Integer[]> offspring) {
        AGA.rand.ints(M, 0, offspring.size())
                .forEach(idx -> offspring.set(idx, mutate(offspring.get(idx))));
        return offspring;
    }


    /**
     * Method which mutates a single chromosome by nudging genes within their bounds
     * @param chromosome to mutate
     * @return mutated chromosome
     */
    Integer[] mutate(Integer[] chromosome) {
        return Arrays.stream(chromosome)
                // each gene mutates with probability 1/length
                .map(g -> AGA.rand.nextDouble() < (double) 1 / chromosome.length ?
                    perturb(g) : g
                ).toArray(Integer[]::new);
    }

    /**
     * Method to nudge a single gene by a small +/- step, clamped to [LB, UB]
     * @param gene gene value to perturb
     * @return perturbed gene kept within the bounds
     */
    int perturb(int gene) {
        // random step in [-STEP, STEP], then clamp so we stay within the gene bounds
        int step = AGA.rand.nextInt(-this.STEP, this.STEP + 1);
        return Math.clamp(gene + step, this.LB, this.UB);
    }
}
