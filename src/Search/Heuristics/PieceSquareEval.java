package Search.Heuristics;


import Engine.State;
import Search.AEvaluate;

public class PieceSquareEval extends AEvaluate {
    // Vaguely inspired from: https://chess.stackexchange.com/questions/21998/in-chess-engines-a-i-how-are-the-values-for-piece-square-tables-for-simplified

    int[] blackPawnWeights = new int[]{ // we want to push them as far to white side as possible
            AEvaluate.MAX, AEvaluate.MAX, AEvaluate.MAX, AEvaluate.MAX, AEvaluate.MAX,
            9, 9, 9, 9, 9,
            7, 7, 7, 7, 7,
            4, 4, 4, 4, 4,
            1, 1, 1, 1, 1,
            0, 0, 0, 0, 0,
            -1, -1, -1, -1, -1,
            -3, -3, -3, -3, -3,
    };

    int[] whitePawns = new int[]{ // try for center control and promotions
            0, 0, 0, 0, 0,
            0, 0, 0, 0, 0,
            0, 1, 1, 1, 0,
            0, 1, 1, 1, 0,
            1, 2, 3, 2, 1,
            2, 3, 4, 3, 2,
            3, 4, 5, 4, 3,
            10, 10, 10, 10, 10,
    };

    int[] whiteKnights = new int[]{
            -5, -5, -5, -5, -5,
            0, 1, 2, 1, 0,
            1, 2, 3, 2, 1,
            1, 2, 3, 2, 1,
            1, 2, 3, 2, 1,
            1, 1, 2, 1, 1,
            0, 1, 2, 1, 0,
            -1, 0, 1, 0, -1,
    };

    int[] whiteRook = new int[]{
            0, 0, 0, 0, 0,
            5, 5, 5, 5, 5,
            0, 0, 0, 0, 0,
            0, 0, 0, 0, 0,
            0, 0, 0, 0, 0,
            1, 1, 1, 1, 1,
            2, 2, 2, 2, 2,
            5, 5, 5, 5, 5
    };

    int[] whiteBishop = new int[]{
            -1, -1, -1, -1, -1,
            -1, 1, 0, 1, -1,
            -1, 2, 2, 2, -1,
            -1, 2, 3, 2, -1,
            -1, 2, 3, 2, -1,
            -1, 2, 3, 2, -1,
            -1, 1, 2, 1, -1,
            0, 1, 1, 1, 0
    };

    int[] whiteKing = new int[]{
            0, 0, 0, 0, 0,
            0, 1, 1, 1, 0,
            0, 2, 2, 2, 0,
            0, 1, 3, 1, 0,
            0, 1, 3, 1, 0,
            0, 1, 2, 1, 0,
            0, 0, 1, 0, 0,
            0, 0, 0, 0, 0,
    };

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

    /**
     * Method to evaluate the position of the black player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateBlack(State board) {
        return evaluatePieceSquare(board.blackPawns, blackPawnWeights);
    }

    /**
     * Method to evaluate the position of the white player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateWhite(State board) {
        return (
            evaluatePieceSquare(board.whitePawns, whitePawns) +
            evaluatePieceSquare(board.whiteBishop, whiteBishop) +
            evaluatePieceSquare(board.whiteKing, whiteKing) +
            evaluatePieceSquare(board.whiteKnight, whiteKnights) +
            evaluatePieceSquare(board.whiteRook, whiteRook)
        );
    }

    /**
     * Clone of evaluation function
     *
     * @return the cloned eval
     */
    @Override
    public AEvaluate clone() {
        return null;
    }
}
