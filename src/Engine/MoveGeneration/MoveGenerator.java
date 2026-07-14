package Engine.MoveGeneration;

import Engine.State;
import Engine.Support.MoveSort;
import Engine.Support.Table;

import java.util.Arrays;
import java.util.function.BiFunction;
import java.util.function.Function;

public class MoveGenerator {

    // Piece ID's
    public static byte EMPTY        = 0b000;
    public static byte WHITE_PAWN   = 0b001;
    public static byte BLACK_PAWN   = 0b010;
    public static byte WHITE_KNIGHT = 0b011;
    public static byte WHITE_BISHOP = 0b100;
    public static byte WHITE_ROOK   = 0b101;
    public static byte WHITE_KING   = 0b110;

    // Upper bound constant on the move array size
    static int MOVES_UPPER_BOUND = 64; // 5*4 (default) + 15(promotion) for pawns + 6 for knight + 13 for rook + 8 for bishop > 15*3

    // Move flags (4 bits) - https://www.chessprogramming.org/Encoding_Moves - move ordering
    public static final byte QUIET                  = 0b0000;
    public static final byte DOUBLE_PAWN_PUSH       = 0b0001;
    public static final byte CAPTURE                = 0b0100;
    public static final byte EN_PASSANT             = 0b0101;
    public static final byte KING_PROMOTION         = 0b1000;
    public static final byte KNIGHT_PROMOTION       = 0b1001;
    public static final byte BISHOP_PROMOTION       = 0b1010;
    public static final byte ROOK_PROMOTION         = 0b1011;
    public static final byte KING_PROMO_CAPTURE     = 0b1100;
    public static final byte KNIGHT_PROMO_CAPTURE   = 0b1101;
    public static final byte BISHOP_PROMO_CAPTURE   = 0b1110;
    public static final byte ROOK_PROMO_CAPTURE     = 0b1111;


    private static final MoveSort moveSort = new MoveSort();

    public static boolean useSort = true;


    /**
     * Method to generate all legal moves for the side to move in a given state
     * @param state state for which we want to generate moves
     * @param index single element array used to return the number of moves generated
     * @return array of encoded moves
     */
    public static int[] generate(State state, int[] index){
        index[0] = 0;
        int[] moves = new int[MOVES_UPPER_BOUND];

        if(state.whiteTurn){
            index[0] = generate(state, moves, index[0], state.whiteKnight, AttackMaskGenerator::getKnight);
            index[0] = generate(state, moves, index[0], state.whiteKing, AttackMaskGenerator::getKing);
            index[0] = generate(state, moves, index[0], state.whiteBishop, AttackMaskGenerator::getBishop);
            index[0] = generate(state, moves, index[0], state.whiteRook, AttackMaskGenerator::getRook);
            index[0] = generateWhitePawn(state, moves, index[0]);
        }else{
            index[0] = generateBlackPawn(state, moves, index[0]);
        }
        if(useSort) moveSort.order(moves, index[0]);
        return moves;
    }

    /**
     * Method to encode a move into a single int
     * @param from origin square
     * @param to destination square
     * @param pieceCaptured piece id of the captured piece, empty if none
     * @param kindOfMove move flag as defined above
     * @return encoded move
     */
    public static int encode(int from, int to, byte pieceCaptured, byte kindOfMove){
        return from | (to << 6) | (pieceCaptured << 12) | (kindOfMove << 15);
    }

    /**
     * Method to extract the origin square from an encoded move
     * @param move encoded move
     * @return origin square
     */
    public static int from(int move){
        return move & 63;
    }

    /**
     * Method to extract the destination square from an encoded move
     * @param move encoded move
     * @return destination square
     */
    public static int to(int move){
        return (move >> 6) & 63;
    }

    /**
     * Method to extract the captured piece id from an encoded move
     * @param move encoded move
     * @return piece id of the captured piece
     */
    public static byte pieceCaptured(int move){
        return (byte) ((move >> 12) & 7);
    }

    /**
     * Method to extract the move flag from an encoded move
     * @param move encoded move
     * @return move flag
     */
    public static byte kindOfMove(int move){
        return (byte) ((move >> 15) & 15);
    }

    /**
     * Method to generate all white pawn moves, including double pushes and promotions
     * @param state state for which we want to generate moves
     * @param moves array to fill with encoded moves
     * @param index current index into the moves array
     * @return updated index into the moves array
     */
    static int generateWhitePawn(State state, int[] moves, int index){
        long board = state.whitePawns; // copy else we update board state
        byte capture;
        int from, to; // storing from and to position of the pawn
        long mask; // storing the maks of the pawn
        while (board != 0){ // at most 5 times
            from = Long.numberOfTrailingZeros(board);
            // Passive attacks
            mask = (
                AttackMaskGenerator.getWhitePawnPassive(1L << from, state.occupied) & ~state.occupied
                |
                AttackMaskGenerator.getWhitePawnAttack(1L << from) & state.blackPawns
            );
            while(mask != 0){ // at most 4 times -> north and north
                to = Long.numberOfTrailingZeros(mask); // get move
                capture = getPiece(state, to);
                // promotion
                if(Table.INDEX_ROW_MAP[to] == Table.ROWS - 1){
                    // some move ordering is done here in essence
                    moves[index++] = encode(from, to, capture, (capture != EMPTY) ? ROOK_PROMO_CAPTURE : ROOK_PROMOTION);
                    moves[index++] = encode(from, to, capture, ((capture != EMPTY) ? BISHOP_PROMO_CAPTURE : BISHOP_PROMOTION));
                    moves[index++] = encode(from, to, capture, (capture != EMPTY) ? KNIGHT_PROMO_CAPTURE : KNIGHT_PROMOTION);
                    moves[index++] = encode(from, to, capture, (capture != EMPTY) ? KING_PROMO_CAPTURE : KING_PROMOTION);
                }else{
                    // if we have a double pawn push
                    if (to == from + 2 * Table.COLS) moves[index++] = encode(from, to, EMPTY, DOUBLE_PAWN_PUSH);
                    // we have a default move
                    else moves[index++] = encode(from, to, capture, (capture != EMPTY) ? CAPTURE : QUIET);
                }
                mask &= mask - 1; // update mask again
            }
            board &= board - 1; // clear LSB https://www.geeksforgeeks.org/dsa/turn-off-the-rightmost-set-bit/
        }
        return index;
    }

    /**
     * Method to generate all black pawn moves, including en passant captures
     * @param state state for which we want to generate moves
     * @param moves array to fill with encoded moves
     * @param index current index into the moves array
     * @return updated index into the moves array
     */
    static int generateBlackPawn(State state, int[] moves, int index){
        long board = state.blackPawns; // copy else we update board state
        byte capture;
        int from, to; // storing from and to position of the pawn
        long mask; // storing the maks of the pawn
        long epMask = (state.whitePawns & ((long) state.enPassant << Table.COLS * 3)) >> Table.COLS;// stores the pawns one row back
        while (board != 0){ // at most 15 times
            from = Long.numberOfTrailingZeros(board);
            // Passive attacks
            mask = (
                    (AttackMaskGenerator.getBlackPawnPassive(1L << from) & ~state.occupied)
                    |
                    (AttackMaskGenerator.getBlackPawnAttack(1L << from) & (state.white | epMask))
            );

            while(mask != 0){ // at most 3 times -> north and north
                to = Long.numberOfTrailingZeros(mask); // get move
                capture = getPiece(state, to);
                if(capture != EMPTY){ // capture or ep capture
                    moves[index++] = encode(from, to, capture,  CAPTURE);
                }else{ // default move
                    if(((1L << to) & epMask) != 0 )
                        moves[index++] = encode(from, to, capture, EN_PASSANT);
                    else
                        moves[index++] = encode(from, to, capture, QUIET);
                }
                mask &= mask - 1; // update mask again
            }
            board &= board - 1; // clear LSB https://www.geeksforgeeks.org/dsa/turn-off-the-rightmost-set-bit/
        }
        return index;
    }

    /**
     * Method to generate moves for pieces with a fixed attack pattern (knight and king)
     * @param state state for which we want to generate moves
     * @param moves array to fill with encoded moves
     * @param index current index into the moves array
     * @param board bitboard of the pieces to generate moves for
     * @param function attack mask function for the piece type
     * @return updated index into the moves array
     */
    //knight and king
    static int generate(State state, int[] moves, int index, long board, Function<Long, Long> function) {
        int from; long mask;
        while (board != 0) {
            from = Long.numberOfTrailingZeros(board);
            mask = function.apply(1L << from) & ~state.white;
            index = gather(state, moves, index, from, mask);
            board &= board - 1; // clear LSB
        }
        return index;
    }

    /**
     * Method to generate moves for sliding pieces (rook and bishop)
     * @param state state for which we want to generate moves
     * @param moves array to fill with encoded moves
     * @param index current index into the moves array
     * @param board bitboard of the pieces to generate moves for
     * @param function attack mask function for the piece type, given piece and occupancy
     * @return updated index into the moves array
     */
    //rook and bishop
    static int generate(State state, int[] moves, int index, long board, BiFunction<Long, Long, Long> function) {
        int from; long mask;
        while (board != 0) {
            from = Long.numberOfTrailingZeros(board);
            mask = function.apply(1L << from, state.occupied) & ~state.white;
            index = gather(state, moves, index, from, mask);
            board &= board - 1; // clear LSB
        }
        return index;
    }

    /**
     * Method to encode every set bit in an attack mask as a move from a given square
     * @param state state for which we want to generate moves
     * @param moves array to fill with encoded moves
     * @param index current index into the moves array
     * @param from origin square
     * @param mask attack mask to map to moves
     * @return updated index into the moves array
     */
    // Map mask to move
    static int gather(State state, int[] moves, int index, int from, long mask) {
        int to; byte capture;
        while (mask != 0) {
            to = Long.numberOfTrailingZeros(mask);
            capture = getPiece(state, to);
            // encoding move and adding to move array
            moves[index++] = encode(from, to, capture, (capture != EMPTY) ? CAPTURE : QUIET);
            mask &= mask - 1; // clear LSB https://www.geeksforgeeks.org/dsa/turn-off-the-rightmost-set-bit/
        }
        return index;
    }


    /**
     * Method to extract the piece id given a state and position
     * @param state state for which we want to extract the piece id
     * @param index position for which we want to extract the piece id
     * @return piece id
     */
    public static byte getPiece(State state, int index){
        if((state.occupied & Table.INDEX_BITBOARD_MAP[index]) == 0) return EMPTY;
        else if((state.blackPawns & Table.INDEX_BITBOARD_MAP[index]) != 0) return BLACK_PAWN;
        else if((state.whitePawns & Table.INDEX_BITBOARD_MAP[index]) != 0) return WHITE_PAWN;
        else if((state.whiteBishop & Table.INDEX_BITBOARD_MAP[index]) != 0) return WHITE_BISHOP;
        else if((state.whiteKnight & Table.INDEX_BITBOARD_MAP[index]) != 0) return WHITE_KNIGHT;
        else if((state.whiteKing & Table.INDEX_BITBOARD_MAP[index]) != 0) return WHITE_KING;
        else if((state.whiteRook & Table.INDEX_BITBOARD_MAP[index]) != 0) return WHITE_ROOK;
        else return EMPTY;
    }

}
