package Search;

import Engine.State;
import Experiments.Statistics;
import Engine.Support.Tuple;

import java.util.*;

public class Agent {

    ASearch search;
    Random rand = new Random();
    private float epsilon;

    /**
     * Constructor for Agent with no search, resulting in random play
     */
    public Agent(){
        this.search = null;
    }

    /**
     * Constructor for Agent using a given search algorithm with no epsilon-greedy randomness
     *
     * @param search search algorithm used to select moves
     */
    public Agent(ASearch search){
        this.search = search;
        epsilon = -1;
    }

    /**
     * Constructor for Agent using a given search algorithm with epsilon-greedy randomness
     *
     * @param search  search algorithm used to select moves
     * @param epsilon probability of playing a random move instead of the search result
     */
    public Agent(ASearch search, float epsilon){
        this.search = search;
        this.epsilon = epsilon;
    }


    /**
     * Given a state get the next move in the int format
     * @param board state for which we want to get the next move
     * @return the move agent wants to play
     */
    public int next(State board){
        return this.next(board, new Statistics());
    }

    /**
     * Given a state get the next move in the int format whilst updating the provided stats object
     * @param board state for which we want to get the next move
     * @param stats if we want to keep track of the statistics we call this method
     * @return the move agent wants to play
     */
    public int next(State board, Statistics stats){
        if(this.search != null)
            stats.reachedDepth.setClock(this.search.depth);
        // generating moves
        board.generateMoves();
        // Storing them in temp variable
        int[] moves = Arrays.copyOf(board.moves, board.getNoMoves());
        // Epsilon greedy bot if we specify epsilon
        if(this.epsilon > 0)
            if(rand.nextFloat(0, 1) <  this.epsilon)
                return moves[rand.nextInt(moves.length)];
        // random play if no search is set
        if(this.search == null)
            return moves[rand.nextInt(0, moves.length)];
        // Keeping track of the scores
        Tuple<Statistics, Integer> result;
        int score;
        int bestScore = Integer.MIN_VALUE;
        long start = System.currentTimeMillis();
        // List containing the moves we will choose from
        List<Integer> movePool = new ArrayList<>();
        for(int move : moves){
            board.doMove(move);
            // result tuple
            // -MAX_VALUE, because -MIN_VALUE overflows and breaks the alpha-beta window
            result = search.next(board, -Integer.MAX_VALUE, Integer.MAX_VALUE, stats);
            // Take negated score
            score = -result.second();
            board.unDoMove(move);
            if(score > bestScore) {
                bestScore = score;
                movePool = new ArrayList<>();
                movePool.add(move);
            } else if(score == bestScore) {
                movePool.add(move);
            }
        }
        long end = System.currentTimeMillis();
        stats.time = (end - start);
        Collections.shuffle(movePool);
        return movePool.getFirst();
    }

    /**
     * Method to clone the agent
     *
     * @return the cloned agent
     */
    public Agent clone(){
        if(this.search == null) return new Agent();
        if(this.epsilon == 0) return new Agent(this.search.clone());
        return new Agent(this.search.clone(), this.epsilon);
    }

    /**
     * Method to get the string representation of the agent
     *
     * @return string representation of the underlying search
     */
    @Override
    public String toString() {
        return this.search.toString();
    }

}
