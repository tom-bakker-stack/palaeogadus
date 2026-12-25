package Search.Heuristics;

import Engine.State;
import Search.AEvaluate;

import java.util.concurrent.ThreadLocalRandom;

public class ERandom extends AEvaluate {

    int LOWER_BOUND = -3;
    int UPPER_BOUND = 3;

    /**
     * Method to evaluate the position of the black player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateBlack(State board) {
        return evaluateRandom(LOWER_BOUND, UPPER_BOUND);
    }

    /**
     * Method to evaluate the position of the white player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateWhite(State board) {
        return evaluateRandom(LOWER_BOUND, UPPER_BOUND);
    }

    /**
     * Clone of evaluation function
     *
     * @return the cloned eval
     */
    @Override
    public AEvaluate clone() {
        return new ERandom();
    }

    /**
     * Method to generate a random evaluation score within the given bounds
     *
     * @param lowerBound the lower bound of the random score
     * @param upperBound the upper bound of the random score
     * @return random integer score between the bounds
     */
    public static int evaluateRandom(int lowerBound, int upperBound) {
        try{
            // one generator per thread, because parallel games wait for a shared one
            return ThreadLocalRandom.current().nextInt(lowerBound, upperBound+1);
        }catch (Exception e){
            // bounds invalid, fall back to 0
            System.out.println(e.getMessage());
            System.out.println(Math.abs(Math.abs(lowerBound) - Math.abs(upperBound)));
            return 0;

        }
    }

}
