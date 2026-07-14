package Engine;


import Engine.MoveGeneration.MoveGenerator;
import Engine.Support.Table;
import Search.Agent;
import Search.Heuristics.MaterialEval;
import Search.Search.NegaMaxAB;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class State{

    public boolean whiteTurn;

    public long occupied, white;
    public long whitePawns, whiteKnight, whiteBishop, whiteRook, whiteKing, blackPawns;
    public byte enPassant;

    public int[] moves;
    public int[] noMoves = {0};


    public State(){
        this(getRandomOrder());
    }

    /**
     * Start sequence:
     *  1. knight
     *  2. bishop
     *  3. rook
     *  4. king
     * @param startSequence as depicted above
     */
    public State(int[] startSequence){

        //White start
        this.whiteTurn = true;

        // Second row is filled with white pawns
        this.whitePawns = Table.ROW_MASK_MAP[1];

        // Top 3 rows are filled with black pawns at the start
        this.blackPawns = Table.ROW_MASK_MAP[Table.ROWS-1] | Table.ROW_MASK_MAP[Table.ROWS-2] | Table.ROW_MASK_MAP[Table.ROWS-3];

        // These are randomly generated
        this.whiteKnight = Table.INDEX_BITBOARD_MAP[startSequence[0]];
        this.whiteBishop = Table.INDEX_BITBOARD_MAP[startSequence[1]];
        this.whiteRook = Table.INDEX_BITBOARD_MAP[startSequence[2]];
        this.whiteKing = Table.INDEX_BITBOARD_MAP[startSequence[3]];

        // setting occupied which is easy
        this.occupied = this.whitePawns | this.blackPawns | this.whiteRook | this.whiteKing | this.whiteKnight |  this.whiteBishop;
        this.white  = this.whitePawns | this.whiteRook | this.whiteKing | this.whiteKnight |  this.whiteBishop;

        this.generateMoves();
    }

    /**
     * Constructor for a shallow copy of an existing state
     * @param board state to copy
     */
    public State(State board){

        //White start
        this.whiteTurn = board.whiteTurn;

        // Very simple clone
        this.whitePawns = board.whitePawns;
        this.blackPawns = board.blackPawns;
        this.whiteKnight = board.whiteKnight;
        this.whiteBishop = board.whiteBishop;
        this.whiteRook = board.whiteRook;
        this.whiteKing = board.whiteKing;

        this.occupied = board.occupied;
        this.white = board.white;
        this.enPassant = board.enPassant;

        this.moves = board.moves;

        this.noMoves = board.noMoves;
    }

    /**
     * Method to check whether the game has ended
     * @return game over?
     */
    public boolean gameOver(){
        return this.blackPawns == 0L || (blackPawns & Table.ROW_MASK_MAP[0]) != 0 || this.white == 0;
    }

    /**
     * Method to check whether the side to move has no legal moves
     * @return draw?
     */
    public boolean draw(){
        return this.getNoMoves() == 0;
    }

    /**
     * Method to perform a move on the state, updating pieces, captures, promotions and en passant
     * @param move encoded move to perform
     */
    public void doMove(int move){
        if(move == 0) throw new Error("Cannot Have null move!");
        int from = MoveGenerator.from(move);
        int to = MoveGenerator.to(move);
        byte captured = MoveGenerator.pieceCaptured(move);
        byte typeofMove = MoveGenerator.kindOfMove(move);
        long mask = Table.INDEX_BITBOARD_MAP[to];

        // updating mask of moving piece
        if(contains(this.whitePawns, from))
            this.whitePawns = move(this.whitePawns, from, to);
        else if(contains(this.blackPawns, from))
            this.blackPawns = move(this.blackPawns, from, to);
        else if(contains(this.whiteKnight, from))
            this.whiteKnight = move(this.whiteKnight, from, to);
        else if(contains(this.whiteBishop, from))
            this.whiteBishop = move(this.whiteBishop, from, to);
        else if(contains(this.whiteRook, from))
            this.whiteRook = move(this.whiteRook, from, to);
        else if(contains(this.whiteKing, from))
            this.whiteKing = move(this.whiteKing, from, to);

        if(captured != MoveGenerator.EMPTY) {
            if (captured == MoveGenerator.BLACK_PAWN)
                this.blackPawns &= ~mask;
            else if (captured == MoveGenerator.WHITE_PAWN)
                this.whitePawns &= ~mask;
            else if (captured == MoveGenerator.WHITE_KNIGHT)
                this.whiteKnight &= ~mask;
            else if (captured == MoveGenerator.WHITE_BISHOP)
                this.whiteBishop &= ~mask;
            else if (captured == MoveGenerator.WHITE_ROOK)
                this.whiteRook &= ~mask;
            else if (captured == MoveGenerator.WHITE_KING)
                this.whiteKing &= ~mask;
        }

        if(typeofMove == MoveGenerator.KNIGHT_PROMOTION || typeofMove == MoveGenerator.KNIGHT_PROMO_CAPTURE) {
            this.whiteKnight |= mask;
            this.whitePawns &= ~mask;
        }
        else if(typeofMove == MoveGenerator.BISHOP_PROMOTION || typeofMove == MoveGenerator.BISHOP_PROMO_CAPTURE) {
            this.whiteBishop |= mask;
            this.whitePawns &= ~mask;
        }
        else if(typeofMove == MoveGenerator.ROOK_PROMOTION || typeofMove == MoveGenerator.ROOK_PROMO_CAPTURE) {
            this.whiteRook |= mask;
            this.whitePawns &= ~mask;
        }
        else if(typeofMove == MoveGenerator.KING_PROMOTION || typeofMove == MoveGenerator.KING_PROMO_CAPTURE) {
            this.whiteKing |= mask;
            this.whitePawns &= ~mask;
        }
        else if(typeofMove == MoveGenerator.EN_PASSANT) {
            this.whitePawns &= ~(mask << Table.COLS);
            this.enPassant = 0;
        } else if(typeofMove == MoveGenerator.DOUBLE_PAWN_PUSH) {
            if((((mask >> 1) | (mask << 1)) & blackPawns) != 0)
                // setting flag for en passant if we have a double pawn push
                this.enPassant = (byte) (1 << Table.INDEX_COLUMN_MAP[to]);
        }else{
            this.enPassant = 0;
        }


        // reversing roles and updating occupancies
        this.whiteTurn = !this.whiteTurn;
        this.occupied = getOccupied();
        this.white = getWhite();
    }

    /**
     * Method to undo a move on the state, reverting pieces, captures, promotions and en passant
     * @param move encoded move to undo
     */
    public void unDoMove(int move){
        int to = MoveGenerator.from(move);
        int from = MoveGenerator.to(move);

        byte captured = MoveGenerator.pieceCaptured(move);
        byte typeofMove = MoveGenerator.kindOfMove(move);

        long fromMask = Table.INDEX_BITBOARD_MAP[from];
        long toMask = Table.INDEX_BITBOARD_MAP[to];

        // updating mask of moving piece
        if(contains(this.whitePawns, from))
            this.whitePawns = move(this.whitePawns, from, to);
        else if(contains(this.blackPawns, from))
            this.blackPawns = move(this.blackPawns, from, to);
        else if(contains(this.whiteKnight, from))
            this.whiteKnight = move(this.whiteKnight, from, to);
        else if(contains(this.whiteBishop, from))
            this.whiteBishop = move(this.whiteBishop, from, to);
        else if(contains(this.whiteRook, from))
            this.whiteRook = move(this.whiteRook, from, to);
        else if(contains(this.whiteKing, from))
            this.whiteKing = move(this.whiteKing, from, to);

        if(captured != MoveGenerator.EMPTY) {
            if (captured == MoveGenerator.BLACK_PAWN)
                this.blackPawns |= fromMask;
            else if (captured == MoveGenerator.WHITE_PAWN)
                this.whitePawns |= fromMask;
            else if (captured == MoveGenerator.WHITE_KNIGHT)
                this.whiteKnight |= fromMask;
            else if (captured == MoveGenerator.WHITE_BISHOP)
                this.whiteBishop |= fromMask;
            else if (captured == MoveGenerator.WHITE_ROOK)
                this.whiteRook |= fromMask;
            else if (captured == MoveGenerator.WHITE_KING)
                this.whiteKing |= fromMask;
        }

        if(typeofMove == MoveGenerator.KNIGHT_PROMOTION || typeofMove == MoveGenerator.KNIGHT_PROMO_CAPTURE) {
            this.whiteKnight &= ~toMask;
            this.whitePawns |= toMask;
        }
        else if(typeofMove == MoveGenerator.BISHOP_PROMOTION || typeofMove == MoveGenerator.BISHOP_PROMO_CAPTURE) {
            this.whiteBishop &= ~toMask;
            this.whitePawns |= toMask;
        }
        else if(typeofMove == MoveGenerator.ROOK_PROMOTION || typeofMove == MoveGenerator.ROOK_PROMO_CAPTURE) {
            this.whiteRook &= ~toMask;
            this.whitePawns |= toMask;
        }
        else if(typeofMove == MoveGenerator.KING_PROMOTION || typeofMove == MoveGenerator.KING_PROMO_CAPTURE) {
            this.whiteKing &= ~toMask;
            this.whitePawns |= toMask;
        }
        else if(typeofMove == MoveGenerator.EN_PASSANT) {
            this.whitePawns |= (fromMask << Table.COLS);
            this.enPassant = (byte) (1 << Table.INDEX_COLUMN_MAP[from]);
        }else if(typeofMove == MoveGenerator.DOUBLE_PAWN_PUSH) {
            this.enPassant = 0;
        }

        // reversing roles and updating occupancies
        this.whiteTurn = !this.whiteTurn;
        this.occupied = getOccupied();
        this.white = getWhite();
    }

    /**
     * Method to generate the legal moves for the current state and store them
     */
    public void generateMoves(){
        this.moves = MoveGenerator.generate(this, this.noMoves);
    }

    public int getNoMoves() {
        return this.noMoves[0];
    }

    /**
     * Method to recompute the occupied bitboard from the individual piece bitboards
     * @return occupied bitboard
     */
    long getOccupied(){
        return this.whitePawns | this.blackPawns | this.whiteRook | this.whiteKing | this.whiteKnight |  this.whiteBishop;
    }

    /**
     * Method to recompute the white bitboard from the individual piece bitboards
     * @return white bitboard
     */
    long getWhite(){
        return this.whitePawns | this.whiteRook | this.whiteKing | this.whiteKnight |  this.whiteBishop;
    }


    /**
     * Method to move a piece within a bitboard from one square to another
     * @param mask bitboard containing the piece
     * @param from origin square
     * @param to destination square
     * @return updated bitboard
     */
    static long move(long mask, int from, int to){
        return (mask | Table.INDEX_BITBOARD_MAP[to]) & ~Table.INDEX_BITBOARD_MAP[from];
    }

    /**
     * Method to check whether a bitboard has a piece on a given square
     * @param mask bitboard to check
     * @param from square to check
     * @return contains piece?
     */
    static boolean contains(long mask, int from){
        return (mask & Table.INDEX_BITBOARD_MAP[from]) != 0;
    }


    /**
     * Simple To string Method this was CHATGPT generated!!!!
     * @return string representation
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // print ranks top-down
        for (int row = Table.ROWS - 1; row >= 0; row--) {
            sb.append(row + 1).append(" "); // rank label
            for (int col = 0; col < Table.COLS; col++) {
                int sq = row * Table.COLS + col;
                long bit = Table.INDEX_BITBOARD_MAP[sq];

                char piece = '.';
                if ((whitePawns & bit) != 0) piece = 'P';
                else if ((blackPawns & bit) != 0) piece = 'p';
                else if ((whiteKnight & bit) != 0) piece = 'N';
                else if ((whiteBishop & bit) != 0) piece = 'B';
                else if ((whiteRook & bit) != 0) piece = 'R';
                else if ((whiteKing & bit) != 0) piece = 'K';

                sb.append(piece).append(" ");
            }
            sb.append("\n");
        }

        // build file letters dynamically
        sb.append("  ");
        for (int col = 0; col < Table.COLS; col++) {
            sb.append((char) ('a' + col)).append(" ");
        }
        sb.append("\n");

        sb.append("Turn: ").append(whiteTurn ? "White" : "Black").append("\n");
        return sb.toString();
    }

    /**
     * Method to generate a random starting order for knight, bishop, rook and king
     * @return array of 4 shuffled starting positions
     */
    static int[] getRandomOrder(){
        List<Integer> firstRow = Arrays.asList(0, 1, 2, 3, 4);
        Collections.shuffle(firstRow);
        return firstRow.subList(0, 4).stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Method to generate a random, mid-game state by playing a greedy agent against itself
     * @return randomly generated state
     */
    public static State generateRandomState(){
        Random rand = new Random();
        State state = new State();
        Agent greedy = new Agent();
        int MIN = 0, MAX = 40, move;

        for (int j = 0; j < rand.nextInt(MIN, MAX); j++) {
            move = greedy.next(state);
            state.doMove(move);
            if(state.gameOver() || state.draw()) break;
        }
        return state;
    }

}
