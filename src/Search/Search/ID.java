package Search.Search;

import Engine.State;
import Experiments.Statistics;
import Engine.Support.Tuple;
import Search.ASearch;

public class ID extends ASearch {

    long resources;
    ASearch search;

    /**
     * Constructor for ID performing iterative deepening on top of a given search
     *
     * @param resources time budget in milliseconds allotted to the search
     * @param search    underlying search algorithm to deepen iteratively
     */
    public ID(long resources, ASearch search){
        super(search.getDepth(), search.getEval());
        this.resources = resources;
        this.search = search;
    }

    /**
     * Method to get the score given a node as well as the statistics to the tree search
     *
     * @param board      board on which to perform the search
     * @param lowerBound the lower bound of the scores so far
     * @param upperBound the upper bound of the scores so far
     * @param stats      object in which to track the statistics of the search
     * @return (Statistics, score) of the node
     */
    @Override
    public Tuple<Statistics, Integer> next(State board, int lowerBound, int upperBound, Statistics stats) {
        long start = System.currentTimeMillis();
        int score = lowerBound;
        int depth = 1;
        // keep increasing the depth until we run out of time
        while(System.currentTimeMillis() - start <= resources) {
            depth++;
            this.search.setDepth(depth);
            stats.reachedDepth.setClock(depth);
            // perform the search at the current depth
            score = this.search.next(board, lowerBound, upperBound, stats).second();
        }
        return new Tuple<>(stats, score);
    }

    /**
     * Create clone from the current Asearch object.
     *
     * @return cloned version
     */
    @Override
    public ASearch clone() {
        return new ID(resources, search.clone());
    }


    /**
     * Method to get the string representation of the search
     *
     * @return string representation of the search including resources and evaluation used
     */
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "ID" + this.resources + "-E" + this.eval.getClass().getSimpleName();
    }

}
