package Search.Search;

import Engine.State;
import Engine.Support.Tuple;
import Experiments.Statistics;
import Search.AEvaluate;
import Search.ASearch;

import java.util.Arrays;

public class NegaMaxABQS extends ASearch {


    public NegaMaxABQS(int depth, AEvaluate eval) {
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
        int score = negaMaxAB(board, this.depth, lowerBound, upperBound, this.eval, stats, board.whiteTurn);
        return new Tuple<>(stats, score);
    }

    /**
     * Create clone from the current Asearch object.
     *
     * @return cloned version
     */
    @Override
    public ASearch clone() {
        return new NegaMaxABQS(this.depth, this.eval.clone());
    }

    /**
     * Implementation of NegaMax with alpha beta pruning
     * @param board     state which we want to evaluate
     * @param depth     distance to leaf nodes
     * @param alpha     lower bound
     * @param beta      upper bound
     * @param evaluator heuristic to be used
     * @param stats     object which we update to keep track of the statistics
     * @return score of the node
     */
    static int negaMaxAB(State board, int depth, int alpha, int beta, AEvaluate evaluator, Statistics stats, boolean white) {
        // updating visited count
        stats.visited.increaseClock();
        if (depth == 0 || board.gameOver())
            return NegaMaxABTTQS.quiescence(board, alpha, beta, evaluator, stats);
        // generate moves
        board.generateMoves();
        if(board.draw())
            return evaluator.evaluate(board);

        // initialise score
        int score, bestScore = Integer.MIN_VALUE;

        // Storing them in temp variable
        int[] moves = Arrays.copyOf(board.moves, board.getNoMoves());
        // En passant needs to be stored here as well
        byte ep = board.enPassant;

        for (int move : moves) {
            // perform move
            board.doMove(move);
            // score the updated state
            score = -negaMaxAB(board, depth - 1, -beta, -Math.max(alpha, bestScore), evaluator, stats, white);
            // undo move
            board.unDoMove(move);
            // Resetting en passant
            board.enPassant = ep;
            // Testing for best score as well as storing move for insertion into table
            if (score > bestScore) {
                bestScore = score;
                if (score >= beta) { // Beta cutoff
                    stats.cutOffs.increaseClock();
                    break;
                }
            }
        }
        return bestScore;
    }



}
