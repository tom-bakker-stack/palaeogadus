package Search;


import Engine.State;
import Experiments.Statistics;
import Engine.Support.Tuple;

public abstract class ASearch {

    protected AEvaluate eval;
    protected int depth;

    public ASearch(int depth, AEvaluate eval) {
        this.eval = eval;
        this.depth = depth;
    }

    /**
     * Search a given position and return the best move
     * @param board board on which to perform the search
     * @return score of the node
     */
    public int score(State board){
        return this.next(board).second();
    }

    /**
     * Method to get the score given a node as well as the statistics to the tree search
     * @param board board on which to perform the search
     * @return (Statistics, score) of the node
     */
    public Tuple<Statistics, Integer> next(State board){
        return this.next(board, -Integer.MAX_VALUE, Integer.MAX_VALUE, new Statistics());
    }

    /**
     * Search a given position and return the best move
     * @param board board on which to perform the search
     * @param lowerBound the lower bound of the scores so far
     * @param upperBound the upper bound of the scores so far
     * @return score of the node
     */
    public int score(State board, int lowerBound, int upperBound){
        return this.next(board, lowerBound, upperBound, new Statistics()).second();
    }

    /**
     * Setter for the depth of the search engine
     * @param depth desired depth from root to leaf nodes
     */
    public void setDepth(int depth) {
        this.depth = depth;
    }

    /** Getter for the depth of the search engine */
    public int getDepth() {
        return this.depth;
    }

    /**
     * Setter for the evaluation function of the search
     * @param eval evaluation function to be used
     */
    public void setEval(AEvaluate eval) {
        this.eval = eval;
    }

    /** Getter for the evaluation function of the search engine */
    public AEvaluate getEval() {
        return this.eval;
    }

    /**
     * Method to get the score given a node as well as the statistics to the tree search
     * @param board board on which to perform the search
     * @param lowerBound the lower bound of the scores so far
     * @param upperBound the upper bound of the scores so far
     * @param stats object in which to track the statistics of the search
     * @return (Statistics, score) of the node
     */
    public abstract Tuple<Statistics, Integer> next(State board, int lowerBound, int upperBound, Statistics stats);

    /**
     * Create clone from the current Asearch object.
     * @return cloned version
     */
    public abstract ASearch clone();

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "-D" + this.depth + "-E" + this.eval.getClass().getSimpleName();
    }
}
