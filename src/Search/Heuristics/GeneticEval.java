package Search.Heuristics;

import Engine.State;
import Search.AEvaluate;

import java.util.Arrays;

public class GeneticEval extends AEvaluate {

    // Material weights
    int[] materialWeightsWhite;
    int materialWeightsBlack;

    // Mobility weights
    int[] mobilityWeightsWhite;
    int mobilityWeightsBlack;

    // Piece square tables all of size 40
    int[] pstBlackPawn;
    int[] pstWhitePawn;
    int[] pstWhiteKing;
    int[] pstWhiteKnight;
    int[] pstWhiteBishop;
    int[] pstWhiteRook;

    int lowerBound;
    int upperBound;

    // 6: material weights
    // 6: mobility weights
    // 6*40: piece square tables
    // 2: lower and upper bound for randomness
    public static final int SIZE = 6 + 6 + 2;

    public GeneticEval(int[] chromosome) {
        assert chromosome.length == SIZE;
        this.fill();
        // Material weights
        System.arraycopy(chromosome, 0, this.materialWeightsWhite, 0, 5);
        this.materialWeightsBlack = chromosome[5];
        // Mobility weights
        System.arraycopy(chromosome, 6, this.mobilityWeightsWhite, 0, 5);
        this.mobilityWeightsBlack = chromosome[11];

        // Lower and upper bounds
        this.lowerBound = Math.min(chromosome[12],  chromosome[13]);
        this.upperBound = Math.max(chromosome[12],  chromosome[13]);

    }

    /**
     * Fill up the arrays/placeholders initially
     */
    void fill(){
        // Initalize
        // Material weight array and mobility array
        this.materialWeightsWhite = new int[5];
        this.mobilityWeightsWhite = new int[5];

        // Scalars
        this.materialWeightsBlack = 0;
        this.mobilityWeightsBlack = 0;

        this.lowerBound = 0;
        this.upperBound = 0;
    }

    /**
     * Method to evaluate the position of the black player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateBlack(State board) {
        return (MaterialEval.materialBlack(board, this.materialWeightsBlack) +
                MobilityEval.mobilityBlack(board, this.mobilityWeightsBlack) +
                (lowerBound < upperBound-1 ? ERandom.evaluateRandom(lowerBound, upperBound) : 0)
        );
    }

    /**
     * Method to evaluate the position of the white player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateWhite(State board) {
        return (MaterialEval.materialWhite(board, this.materialWeightsWhite) +
                MobilityEval.mobilityWhite(board, this.mobilityWeightsWhite) +
                (lowerBound < upperBound-1 ? ERandom.evaluateRandom(lowerBound, upperBound) : 0)
        );
    }

    /**
     * Clone of evaluation function
     *
     * @return the cloned eval
     */
    @Override
    public AEvaluate clone() {
        GeneticEval cloned = new  GeneticEval(new int[SIZE]);
        cloned.materialWeightsWhite = this.materialWeightsWhite;
        cloned.materialWeightsBlack = this.materialWeightsBlack;
        cloned.mobilityWeightsBlack = this.mobilityWeightsBlack;
        cloned.mobilityWeightsWhite = this.mobilityWeightsWhite;
        cloned.lowerBound = this.lowerBound;
        cloned.upperBound = this.upperBound;
        return cloned;
    }

    /**
     * Given a position and corresponding piece square table compute the score
     * @param positions position we want to evaluate
     * @param weights weights to the corresponding piece on the position
     * @return evaluation
     */
    public static int evaluatePieceSquare(long positions, int[] weights){
        int total = 0;
        // for each square
        for(int i = 0; i < weights.length; i++)
            // if a piece is on the square
            if ((positions & (1L << i)) != 0)
                // add to total
                total += weights[i];

        return total;
    }
}
