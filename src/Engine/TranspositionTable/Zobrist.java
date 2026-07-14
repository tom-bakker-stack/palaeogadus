package Engine.TranspositionTable;

import Engine.MoveGeneration.MoveGenerator;
import Engine.State;
import Engine.Support.Table;

import java.util.Random;
import java.util.stream.IntStream;

public class Zobrist {
    //Source: https://www.chessprogramming.org/Zobrist_Hashing

    private final static Random RAND = new Random(876578657);


    public final static long BLACK_TURN = generate();

    public final static long EN_PASSANT = generate();

    public final static long[] WHITE_PAWN   = generateArr(Table.SIZE);
    public final static long[] BLACK_PAWN   = generateArr(Table.SIZE);
    public final static long[] WHITE_KNIGHT = generateArr(Table.SIZE);
    public final static long[] WHITE_BISHOP = generateArr(Table.SIZE);
    public final static long[] WHITE_ROOK   = generateArr(Table.SIZE);
    public final static long[] WHITE_KING   = generateArr(Table.SIZE);


    /**
     * Simple implementation of Zobrist hashing:
     *  Given a hashing function hash(piece, position)
     *  for all pieces (p_i, pos_i):
     *      overall hash = hash(p_1, pos_1) xor ... xor hash(p_n, pos_n) xor hash(en passant) xor hash(white turn)
     * @param state state we want to generate the Zobrist hash for
     * @return the hashed value
     */
    public static long hash(State state){
        long hash = 0;
        // Hashing pieces
        for(int bit : getOneBits(state.whitePawns))
            hash ^= WHITE_PAWN[bit];
        for(int bit : getOneBits(state.whiteBishop))
            hash ^= WHITE_BISHOP[bit];
        for(int bit : getOneBits(state.whiteKnight))
            hash ^= WHITE_KNIGHT[bit];
        for(int bit : getOneBits(state.whiteKing))
            hash ^= WHITE_KING[bit];
        for(int bit : getOneBits(state.whiteRook))
            hash ^= WHITE_ROOK[bit];
        for(int bit : getOneBits(state.blackPawns))
            hash ^= BLACK_PAWN[bit];
        // Hashing en passant
        if(state.enPassant != 0)
            hash ^= EN_PASSANT;

        // Hashing turn
        if(!state.whiteTurn)
            hash ^= BLACK_TURN;

        return hash;
    }
    /**
     * Method to generate an array of random ints to be used in the hashing
     * @param size of the random array we require
     * @return int array filled with random variables
     */
     static long[] generateArr(int size){
        return IntStream.range(0, size).mapToLong(_ -> generate()).toArray();
    }

    /**
     * Generate a single random int
     * @return rando mint
     */
    static long generate(){
        return RAND.nextLong();
    }

    /**
     * Method to extract the positions of all set bits in a bitboard
     * @param value bitboard to extract set bits from
     * @return array of set bit positions
     */
    static int[] getOneBits(long value){
        int[] result = new int[Long.bitCount(value)];
        for(int i = 0; i < result.length; i++){
            result[i] = Long.numberOfTrailingZeros(value);
            value &= value - 1;
        }
        return result;
    }

}
