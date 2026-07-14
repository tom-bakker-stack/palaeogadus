package GA;

import Engine.Support.Tuple;

import javax.xml.transform.Source;
import java.util.*;

/**
 * Interface for the genetic algorithm
 * Pseudo code was use from <a href="https://www.cs.cmu.edu/Groups/AI/html/faqs/ai/genetic/part2/faq-doc-2.html">here</a>
 * @param <C> data type of the genes in the chromosome
 * @param <S> data type of the score
 */
public abstract class AGA<C extends Number, S extends Number & Comparable<S>>
implements  IGA<C, S>
{

    public static Random rand = new Random();

    /** The population in the form of: (chromosome, score) pairs*/
    protected List<Tuple<C[], S>> population; //

    /** Storing the history of the GA */
    protected List<Tuple<C[], S>> elites;

    /** Maximum Number of Iterations*/
    protected int N;

    /** Population size */
    protected int Q;

    /** Number of chromosomes to perform crossover */
    protected int X;

    /** Number of chromosomes to mutate in the new population*/
    protected int M;

    /** Number of elites to retain **/
    protected int E;

    /**
     * Constructor for the genetic algorithm based on 4 parameters:
     * @param N maximum number of iterations to run
     * @param Q population size
     * @param X number of chromosomes in crossover
     * @param M number of chromosomes in mutation
     * @param E number of elites to retain
     */
    public AGA(int N, int Q, int X, int M, int E) {
        this.N = N;
        this.X = X;
        this.Q = Q;
        this.M = M;
        this.E = E;
        this.elites = new ArrayList<>();
    }

    /**
     * Scoring a population, which is can be done in parallel
     * @param offspring / population to score
     * @return (chromosome, score) pairs
     */
    public List<Tuple<C[], S>> score(List<C[]> offspring){
        // .parrallel() could speed up process
        return offspring.stream().map(this::fitness).toList();
    }

    /**
     * Single iteration of the genetic algorithm
     * @return new scored offspring
     */
    public List<Tuple<C[], S>> next(){
        // Simple implementation of the 4 stages of a GA
        List<Tuple<C[], S>> offspring = score(mutate(crossover(population)));
        List<Tuple<C[], S>> selected = selection(offspring, this.Q-this.X);
        // elitism: keep the top E chromosomes, but replay them so their fitness is
        // re-scored against the current (possibly updated) benchmark rather than kept stale
        List<Tuple<C[], S>> elites = score(this.population.subList(0, this.E).stream().map(Tuple::first).toList());
        // 4. evaluation
        return Tuple.linearize(elites, Tuple.linearize(offspring, selected));
    }

    /**
     * Method which performs the operation as per genetic algorithm
     */
    public void run(){
        // initialise population
        this.population = this.score(this.init());
        this.elites.add(this.population.getFirst());

        // announce how this run is configured
        System.out.println("Running GA: " + this.N + " generations, population " + this.Q + " (crossover " + this.X + ", mutation " + this.M + ", elites " + this.E + ")");

        // running GA until max iterations or termination criterion
        for(int i = 0; i < this.N; i ++) {
            long start = System.currentTimeMillis();

            if (this.terminate()) break;
            // Create new population
            this.population = this.next();
            long end = System.currentTimeMillis();

            // Sort by fitness
            this.population.sort(Comparator.comparing(Tuple::second));
            // Cap the population size based on fitness
            this.population = this.population.subList(0, this.Q);
            //Inserting into our elites
            this.elites.add(this.population.getFirst());

            // report the generation, its best fitness so far and how long it took
            System.out.println("Generation " + (i + 1) + "/" + this.N + " | best fitness " + this.population.getFirst().second() + " | " + (end - start) + " ms");
            System.out.println("  best chromosome: " + Arrays.toString(this.population.getFirst().first()));
        }

        // summarise the best solution found across all generations
        Tuple<C[], S> best = this.elites.stream().min(Comparator.comparing(Tuple::second)).get();
        System.out.println("GA finished. Best fitness " + best.second() + " with chromosome " + Arrays.toString(best.first()));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        // adding meta parameters
        sb.append("{\"N\": ").append(N).append(",\n");
        sb.append("\"Q\": ").append(Q).append(",\n");
        sb.append("\"X\": ").append(X).append(",\n");
        sb.append("\"M\": ").append(M).append(",\n");
        sb.append("\"E\": ").append(E).append(",\n");
        // Adding results from each iteration
        sb.append("\"results\": [\n");
        for(int i = 0; i < elites.size(); i++) {
            sb.append("{\n");
            sb.append("\t\"iteration\": ").append(i).append(",\n");
            sb.append("\t\"fitness\": ").append(elites.get(i).second()).append(",\n");
            sb.append("\t\"chromosome\": ").append(Arrays.toString(elites.get(i).first()));
            sb.append("\t\n}");
            if(i < elites.size()-1)
                sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }
}
