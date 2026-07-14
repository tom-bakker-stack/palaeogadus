package Search.Heuristics;


import Engine.State;
import Search.AEvaluate;

public class MaterialEval extends AEvaluate {

    // Inspired from: https://www.chessprogramming.org/Point_Value
    final static int BLACK_PAWN = 20;
    final static int PAWN = 10;
    final static int KING = 20;
    final static int BISHOP = 35;
    final static int KNIGHT = 35;
    final static int ROOK = 52;


    /**
     * Method to evaluate the position of the black player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateBlack(State board) {
        return Long.bitCount(board.blackPawns) * BLACK_PAWN;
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
            Long.bitCount(board.whitePawns) * PAWN +
            Long.bitCount(board.whiteKing) * KING +
            Long.bitCount(board.whiteBishop) * BISHOP +
            Long.bitCount(board.whiteKnight) * KNIGHT +
            Long.bitCount(board.whiteRook) * ROOK
        );
    }

    /**
     * Clone of evaluation function
     *
     * @return the cloned eval
     */
    @Override
    public AEvaluate clone() {
        return new MaterialEval();
    }

    /**
     * Method to compute the material score of the white pieces using custom weights
     *
     * @param board   board on which to compute the material score
     * @param weights weights for pawn, king, bishop, knight and rook respectively
     * @return weighted material score for white
     */
    public static int materialWhite(State board, int[] weights){
        return (
            Long.bitCount(board.whitePawns)  *  weights[0] +
            Long.bitCount(board.whiteKing)   *  weights[1] +
            Long.bitCount(board.whiteBishop) *  weights[2] +
            Long.bitCount(board.whiteKnight) *  weights[3] +
            Long.bitCount(board.whiteRook)   *  weights[4]
        );
    }

    /**
     * Method to compute the material score of the black pieces using a custom weight
     *
     * @param board  board on which to compute the material score
     * @param weight weight applied to the black pawns
     * @return weighted material score for black
     */
    public static int materialBlack(State board, int weight){
        return Long.bitCount(board.blackPawns) * weight;
    }

}