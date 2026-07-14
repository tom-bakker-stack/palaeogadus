package Search.Heuristics;

import Engine.State;
import Search.AEvaluate;

public class Agg extends AEvaluate {

    AEvaluate[] heuristics;

    /**
     * Constructor for Agg combining multiple heuristics into one evaluation
     *
     * @param heuristics heuristics to aggregate
     */
    public Agg(AEvaluate[] heuristics) {
        this.heuristics = heuristics;
    }


    /**
     * Method to evaluate the position of the black player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    public int evaluateBlack(State board) {
        int total = 0;
        for(AEvaluate heuristic : heuristics)
            total += heuristic.evaluateBlack(board);
        return total;
    }

    /**
     * Method to evaluate the position of the white player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    public int evaluateWhite(State board) {
        int total = 0;
        for(AEvaluate heuristic : heuristics)
            total += heuristic.evaluateWhite(board);
        return total;
    }

    /**
     * Clone of evaluation function
     *
     * @return the cloned eval
     */
    @Override
    public AEvaluate clone() {
        return new Agg(heuristics.clone());
    }
}
