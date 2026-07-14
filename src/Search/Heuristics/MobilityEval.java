package Search.Heuristics;

import Engine.MoveGeneration.AttackMaskGenerator;
import Engine.State;
import Search.AEvaluate;

public class MobilityEval extends AEvaluate {

    int factorWhite = 1;
    int factorBlack = 2;

    /**
     * Method to evaluate the position of the black player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateBlack(State board) {
        return factorBlack*Long.bitCount(AttackMaskGenerator.attackMask(board, false) & board.blackPawns);
    }

    /**
     * Method to evaluate the position of the white player
     *
     * @param board the state to be evaluated
     * @return integer score of the board
     */
    @Override
    public int evaluateWhite(State board) {
        return factorWhite * Long.bitCount(AttackMaskGenerator.attackMask(board, true) & board.whitePawns);
    }

    /**
     * Clone of evaluation function
     *
     * @return the cloned eval
     */
    @Override
    public AEvaluate clone() {
        return new MobilityEval();
    }


    /**
     * Method to compute the mobility score of the white pieces using custom weights
     *
     * @param board   board on which to compute the mobility score
     * @param weights weights for pawn, king, bishop, knight and rook respectively
     * @return weighted mobility score for white
     */
    public static int mobilityWhite(State board, int[] weights) {
        return (
                Long.bitCount(AttackMaskGenerator.getWhitePawnAttack(board.whitePawns))         *  weights[0] +
                Long.bitCount(AttackMaskGenerator.getKing(board.whiteKing))                     *  weights[1] +
                Long.bitCount(AttackMaskGenerator.getBishop(board.whiteBishop, board.occupied)) *  weights[2] +
                Long.bitCount(AttackMaskGenerator.getKnight(board.whiteKnight))                 *  weights[3] +
                Long.bitCount(AttackMaskGenerator.getBishop(board.whiteRook, board.occupied))   *  weights[4]
        );
    }

    /**
     * Method to compute the mobility score of the black pieces using a custom weight
     *
     * @param board  board on which to compute the mobility score
     * @param weight weight applied to the black pawn attacks
     * @return weighted mobility score for black
     */
    public static int mobilityBlack(State board, int weight) {
        return Long.bitCount(AttackMaskGenerator.getBlackPawnAttack(board.blackPawns)) * weight;
    }
}
