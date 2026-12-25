package Search;

import Engine.State;

public abstract class AEvaluate {

    public static final int MAX = Integer.MAX_VALUE - 1;
    public static final int MIN = -MAX;


    /**
     * Evaluate a given board position
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    public int evaluate(State board) {
        if(board.gameOver()) return MIN;
        else if(board.draw()) return 0;
        else return (board.whiteTurn ? 1 : -1) * (evaluateWhite(board) - evaluateBlack(board));
    }

    /**
     * Method to evaluate the position of the black player
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    public abstract int evaluateBlack(State board);

    /**
     * Method to evaluate the position of the white player
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    public abstract int evaluateWhite(State board);

    /**
     * Clone of evaluation function
     * @return the cloned eval
     */
    public abstract AEvaluate clone();

}
