package GA.Core;

import Engine.Support.Tuple;
import GA.AGA;
import GA.GeneticOperators.ICrossOver;
import GA.GeneticOperators.IMutate;
import GA.GeneticOperators.ISelection;
import GA.GeneticOperators.Operators.DoublePointCrossover;
import GA.GeneticOperators.Operators.RouletteSelector;
import Search.ASearch;
import Search.Heuristics.GeneticEval;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public class GA extends AGA<Integer, Integer> {

    Fitness fitness;
    ISelection<Integer, Integer> selection;
    ICrossOver<Integer, Integer> crossover;
    IMutate<Integer> mutate;

    int LB, UB;

    /**
     * Constructor for the genetic algorithm based on 4 parameters:
     *
     * @param N     maximum number of iterations to run
     * @param Q     population size
     * @param X     number of chromosomes in crossover
     * @param M     number of chromosomes in mutation
     * @param E     number of elites to retain
     * @param s1    search agent to be used for each chromosome
     * @param s2    search to be used for as opposite agent
     * @param G     number of games played in the fitness
     * @param LB    lower bound on the genes
     * @param UB    upper bound on the genes
     */
    public GA(
            int N,
            int Q,
            int X,
            int M,
            int E,
            ASearch s1,
            ASearch s2,
            int G,
            int LB,
            int UB
    ) {
        super(N, Q, X, M, E);
        this.LB = LB; this.UB = UB;
        this.selection = new RouletteSelector<>();
        this.crossover = new DoublePointCrossover<>(this.X, this.selection);
        this.fitness = new Fitness(s1, s2, G);
        this.mutate = new Mutate(M, LB, UB);

    }

    /**
     * Method to create an initial population
     *
     * @return list of chromosomes
     */
    @Override
    public List<Integer[]> init() {
        return IntStream.range(0, this.Q).mapToObj(_ -> this.initChromosome()).toList();
    }

    /**
     * Method to determine whether to terminate the GA
     *
     * @return terminate?
     */
    @Override
    public boolean terminate() {
        return false;
    }

    /**
     * Method to perform the crossover on the population
     *
     * @param population the scored population on which to perform the selection
     * @return offspring; chromosomes after crossover
     */
    @Override
    public List<Integer[]> crossover(List<Tuple<Integer[], Integer>> population) {
        return this.crossover.crossover(population);
    }

    /**
     * Method to score a chromosome, i.e. calculate its fitness
     *
     * @param chromosome to score
     * @return scored population, pairs are used for easy parallel processing
     */
    @Override
    public Tuple<Integer[], Integer> fitness(Integer[] chromosome) {
        return this.fitness.fitness(chromosome);
    }

    /**
     * Method to perform the selection on the population for reproduction
     *
     * @param population the scored population on which to perform the selection
     * @param size       number of chromosomes to select
     * @return parents; list of selected chromosomes
     */
    @Override
    public List<Tuple<Integer[], Integer>> selection(List<Tuple<Integer[], Integer>> population, int size) {
        return this.selection.selection(population, size);
    }

    /**
     * Method to perform the mutation on the population
     *
     * @param offspring mutated offspring
     * @return mutated offspring
     */
    @Override
    public List<Integer[]> mutate(List<Integer[]> offspring) {
        return this.mutate.mutate(offspring);
    }

    Integer[] initChromosome(){
        return rand.ints(GeneticEval.SIZE, this.LB, this.UB+1).boxed().toArray(Integer[]::new);
    }

    @Override
    public List<Tuple<Integer[], Integer>> next() {
        List<Tuple<Integer[], Integer>> result = super.next();
        Tuple<Integer[], Integer> best = result.stream().min(Comparator.comparing(Tuple::second)).get();
        if(this.fitness.beatsBenchmark(best.first())) {
            // it consistently beats the benchmark -> freeze it as the new benchmark
            System.out.println("  new champion found: " + Arrays.toString(best.first()));
            this.fitness.setBestEval(new GeneticEval(Arrays.stream(best.first()).mapToInt(Integer::intValue).toArray()));
        }

        return result;
    }




}
