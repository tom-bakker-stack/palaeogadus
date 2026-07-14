package Search.Search;

import Engine.State;
import Experiments.Statistics;
import Engine.Support.Tuple;
import Search.AEvaluate;
import Search.ASearch;

import java.util.Arrays;

public class NegaMax extends ASearch {

    public NegaMax(int depth, AEvaluate eval) {
        super(depth, eval);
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
        int score = negaMax(board, this.depth, this.eval, stats);
        return new Tuple<>(stats, score);
    }

    /**
     * Create clone from the current Asearch object.
     *
     * @return cloned version
     */
    @Override
    public ASearch clone() {
        return new NegaMax(this.depth, this.eval.clone());
    }

    /**
     * Implementation of the raw NegaMax algorithm
     * @param board     state which we want to evaluate
     * @param depth     distance to leaf nodes
     * @param evaluator heuristic to be used
     * @param stats     object which we update to keep track of the statistics
     * @return score of the node
     */
    static int negaMax(State board, int depth, AEvaluate evaluator, Statistics stats) {
        // updating visited count
        stats.visited.increaseClock();
        if (depth == 0 || board.gameOver())
            return evaluator.evaluate(board);
        // initialise score
        int score, bestScore = Integer.MIN_VALUE;
        // generate moves
        board.generateMoves();
        if(board.draw())
            return evaluator.evaluate(board);
        // Storing them in temp variable
        int[] moves = Arrays.copyOf(board.moves, board.getNoMoves());
        // En passant needs to be stored here as well
        byte ep = board.enPassant;
        for (int move : moves) {
            // perform move
            board.doMove(move);
            // score the updated state
            score = -negaMax(board, depth - 1, evaluator, stats);
            // undo move
            board.unDoMove(move);
            // Resetting en passant
            board.enPassant = ep;
            // keep track of best score
            bestScore = Math.max(bestScore, score);
        }
        return bestScore;
    }
}
