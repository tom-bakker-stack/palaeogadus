package Search.Search;

import Engine.State;
import Experiments.Statistics;
import Engine.Support.Tuple;
import Engine.TranspositionTable.TableEntry;
import Engine.TranspositionTable.TranspositionTable;
import Search.AEvaluate;
import Search.ASearch;

import java.util.Arrays;

public class NegaMaxABTT extends ASearch {

    TranspositionTable tt;


    public NegaMaxABTT(int depth, AEvaluate eval) {
        super(depth, eval);
        this.resetTT();
    }

    public void resetTT() {
        this.tt = new TranspositionTable();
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
        int score = negaMaxABTT(board, this.depth, lowerBound, upperBound, this.eval, this.tt, stats);
        return new Tuple<>(stats, score);
    }

    /**
     * Create clone from the current Asearch object.
     *
     * @return cloned version
     */
    @Override
    public ASearch clone() {
        return new NegaMaxABTT(this.depth, this.eval.clone());
    }

    /**
     * Implementation of NegaMAx with Alpha Beta pruning as well as transposition table
     *
     * @param board     state which we want to evaluate
     * @param depth     distance to leaf nodes
     * @param alpha     lower bound
     * @param beta      upper bound
     * @param evaluator heuristic to be used
     * @param tt        transposition table to use
     * @param stats     object which we update to keep track of the statistics
     * @return score of the node
     */
    static int negaMaxABTT(State board, int depth, int alpha, int beta, AEvaluate evaluator, TranspositionTable tt, Statistics stats) {
        // updating visited count
        stats.visited.increaseClock();
        TableEntry entry = tt.get(board); // retrieving entry
        int height = entry == null ? -1 : entry.height; // setting our height
        if(height >= depth &&  entry != null) {
            stats.transpositions.increaseClock();
            if(entry.flag == 0) // fully seen before
                return entry.score;
            if(entry.flag == -1) // narrowing window
                alpha = Math.max(alpha, entry.score);
            if(entry.flag == 1) // narrowing window
                beta = Math.min(beta, entry.score);
            if(alpha >= beta) { // forward prune
                stats.cutOffs.increaseClock();
                return entry.score;
            }
        }
        if (depth == 0 || board.gameOver()) // terminal node
            return evaluator.evaluate(board);

        // init required vars
        int score, move = Integer.MIN_VALUE;
        byte ep = board.enPassant;
        boolean jump = false;

        if(height >= 0){ // try best move from table first if possible
            move = entry.move;
            board.doMove(move);
            score = -negaMaxABTT(board, depth - 1, -beta, -alpha, evaluator, tt, stats);
            board.unDoMove(move);
            board.enPassant = ep;
            if(score >= beta) { // omit move generation
                stats.cutOffs.increaseClock();
                jump = true;
            }
        }else{ // no cutoff so move on
            score = Integer.MIN_VALUE;
        }
        if(!jump) {
            // place holder values
            int value;
            // move gen
            board.generateMoves();
            if (board.getNoMoves() == 0)
                return evaluator.evaluate(board);
            int[] moves = Arrays.copyOf(board.moves, board.getNoMoves());

            for (int mv : moves) {
                if (entry != null && mv == entry.move) // skip move if seen before
                    continue;

                // simple AB
                board.doMove(mv);
                value = -negaMaxABTT(board, depth - 1, -beta, -Math.max(alpha, score), evaluator, tt, stats);
                board.unDoMove(mv);
                board.enPassant = ep;

                // store best value
                if(value > score) {
                    score = value;
                    move = mv;
                    if(score >= beta) {
                        stats.cutOffs.increaseClock();
                        break;
                    }
                }
            }
        }

        // creating flag
        byte flag = 0;
        if(score <= alpha)
            flag = 1;
        if(score >= beta)
            flag = -1;

        // insert in tt if possible
        if(height <= depth && move != Integer.MIN_VALUE)
            tt.insert(board, move, score, flag, depth);
        return score;
    }

}
