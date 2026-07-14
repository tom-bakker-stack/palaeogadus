package Engine.MoveGeneration;

import Engine.Support.Table;
import Engine.Support.Tuple;
import java.util.Random;

/**
 * This class is an implementation of the magic bitboards and relies heavily on the following two resources:
 * <ol>
 *      <li><a href="https://analog-hors.github.io/site/magic-bitboards/">Guide on magic bitboards</a></li>
 *      <li><a href="https://github.com/analog-hors/magic-bitboards-demo/blob/main/magic-gen/src/main.rs#L6">GitHub page of guide 1</a></li>
 * </ol>
 */
public class MagicBitboard{

    static Random rand = new Random(42);

    // How many bits are required to index the moves of the rook
    static int ROOK_INDEX_BITS = Table.COLS + Table.ROWS - 4;
    // Size of the set of moves for the rook
    static int ROOK_TABLE_SIZE = 1 << ROOK_INDEX_BITS;
    // Contains the magic numbers of the rook, i.e position -> magic number
    static long[] ROOK_MAGICS = new long[Table.SIZE];
    // Table to be indexed with magic number and blockers of the form [square][moves]
    static long[][] ROOK_MOVES = new long[Table.SIZE][ROOK_TABLE_SIZE];

    // How many bits are required to index the moves of the bishop
    static int BISHOP_INDEX_BITS = 2*Math.min(Table.COLS, Table.ROWS) - 2;
    // Size of the set of moves for the bishop
    static int BISHOP_TABLE_SIZE = 1 << BISHOP_INDEX_BITS;
    // Contains the magic numbers of the bishop similar as the rook
    static long[] BISHOP_MAGICS = new long[Table.SIZE];
    // Table to be indexed with magic number and blockers of the form [square][moves]
    static long[][] BISHOP_MOVES = new long[Table.SIZE][BISHOP_TABLE_SIZE];

    static{ // Building tables
        buildMagicTable(false);// building for rook
        buildMagicTable(true); // building for bishop
    }

    /**
     * Given the index of the sliding piece, we compute hte magic index and lookup the moves for the rook
     * @param square square on which the sliding piece is located
     * @param occupied the bitboard containing all the occupied squares
     * @return the attack mask of the sliding piece
     */
    public static long getRookMoves(int square, long occupied){
        return ROOK_MOVES[square][getMagicIndex(Table.ROOK_MASK_MAP[square], ROOK_MAGICS[square], getBlockers(square, occupied, false), false)];
    }

    /**
     * Given the index of the sliding piece, we compute hte magic index and lookup the moves for the bishop
     * @param square square on which the sliding piece is located
     * @param occupied the bitboard containing all the occupied squares
     * @return the attack mask of the sliding piece
     */
    public static long getBishopMoves(int square, long occupied){
        return BISHOP_MOVES[square][getMagicIndex(Table.BISHOP_MASK_MAP[square], BISHOP_MAGICS[square], getBlockers(square, occupied, true), true)];
    }

    /**
     * Method to get the blockers given as
     * @param square the square on which the sliding piece is located
     * @param occupied the board marked with occupied pieces
     * @param bishop if true generate for bishop if false generate for rook
     * @return the bitmask of the blocking pieces (occupied & mask)
     */
    static long getBlockers(int square, long occupied, boolean bishop){
        // We can extract mask by looking up from index to
        return bishop ? (occupied & Table.BISHOP_MASK_MAP[square]) : (occupied & Table.ROOK_MASK_MAP[square]);
    }

    /**
     * Extracts the magic index used to look up the move for the sliding pieces
     * @param mask non blocker attack-mask of the sliding piece we want to look up the index for
     * @param magic magic number we will use for the generation of the lookup index
     * @param blockers the positions which block our slider
     * @param bishop if true generate for bishop if false generate for rook
     * @return index of the corresponding move
     */
    static int getMagicIndex(long mask, long magic, long blockers, boolean bishop) {
        return (int)(((blockers & mask) * magic) >>> (64 - (bishop ? BISHOP_INDEX_BITS : ROOK_INDEX_BITS)));
    }

    /**
     * Method to build the magic tables
     * @param bishop if true generate for bishop if false generate for rook
     */
    static void buildMagicTable(boolean bishop){
        for(int i = 0; i < Table.SIZE; i++){
            Tuple<Long, long[]> tuple = buildMagicTable(i, bishop);
            if(bishop){
                BISHOP_MAGICS[i] = tuple.first();
                BISHOP_MOVES[i] = tuple.second();
            }else{
                ROOK_MAGICS[i] = tuple.first();
                ROOK_MOVES[i] = tuple.second();
            }
        }
    }

    /**
     * Method to build the magic tables for a given square
     * @param square square to build the magic table for
     * @param bishop  if true generate for bishop if false generate for rook
     * @return Pair<Magic number, moves>
     */
    static Tuple<Long, long[]> buildMagicTable(int square, boolean bishop){
        long mask = bishop ? Table.BISHOP_MASK_MAP[square] : Table.ROOK_MASK_MAP[square];
        long magic;
        long[] table;
        do{
            // Given we have that magics require low number of active bits we do a simple random of 3 bits
            magic = rand.nextLong() & rand.nextLong() & rand.nextLong();
            // Trying to build the table
            table = buildTable(square, magic, mask, bishop);

        }while (table == null);
        return new Tuple<>(magic, table);
    }

    /**
     * Method to try to build the magic table given a sample magic number
     * @param square square to build the magic table for
     * @param magic the magic number we want to try to build the table for
     * @param mask mask of the square to be used to determine the blockers
     * @param bishop if true generate for bishop if false generate for rook
     * @return null if failed moves if success
     */
    static long[] buildTable(int square, long magic, long mask, boolean bishop){
        // This method is heavily inspired by: https://github.com/analog-hors/magic-bitboards-demo/blob/main/magic-gen/src/main.rs#L6
        long[] result = new long[1 << (bishop ? BISHOP_INDEX_BITS : ROOK_INDEX_BITS)];
        long blockers = 0L;
        long moves, entry;
        int index;
        do{
            // Computing magic index
            index = getMagicIndex(mask, magic, blockers, bishop);
            // Computing moves corresponding to blocker map
            moves = bishop ? getBishopMovesBF(square, blockers) : getRookMovesBF(square, blockers);
            // Extracting index from table
            entry = result[index];

            // if entry does not exist yet: insert
            if (entry == 0L) // either we have, we have at least 4 potential positions as we make the attack mask
                result[index] = moves;
            // else if entry does exist and does not match with moves, this try has failed
            else if(entry != moves) // i.e. we have a collision
                return null;
            // Creating next blockers we need to test
            // Carry Rippler trick to enumerate all subsets of the mask
            // https://www.chessprogramming.org/Traversing_Subsets_of_a_Set
            blockers = (blockers - mask) & mask;
        } while(blockers != 0);
        return result;
    }

    /**
     * Brute force method of generating the moves for the rook, this is used in the generation of the magic tables.
     * @param square square on which the rook is located
     * @param occupied the bitboard containing all the occupancies
     * @return the move mask of the rook
     */
    static long getRookMovesBF(int square, long occupied){
        long moves = 0L;
        long position = Table.INDEX_BITBOARD_MAP[square];
        occupied &= ~position;
        long t, b, l, r;

        boolean left, right, top, bottom;
        left = (position & Table.COLUMN_MASK_MAP[0]) == 0;
        right = (position & Table.COLUMN_MASK_MAP[Table.COLS - 1]) == 0;
        top = (position & Table.ROW_MASK_MAP[Table.ROWS-1]) == 0;
        bottom = (position & Table.ROW_MASK_MAP[0]) == 0;

        for(int i = 1; i < Math.max(Table.COLS, Table.ROWS); i++){
            // Creating moves for all directions
            t = position << i * Table.COLS;
            b = position >> i * Table.COLS;
            r = position << i;
            l = position >> i;

            // For each direction see if we can move on if yes add move to mask if not stop the search in that direction
            if(top){
                moves |= t;
                if((t & occupied) != 0) top = false;
            }
            if(bottom){
                moves |= b;
                if((b & occupied) != 0) bottom = false;
            }
            if(left){
                moves |= l;
                if((l & Table.COLUMN_MASK_MAP[0]) != 0 || (l & occupied) != 0) left = false;
            }
            if(right){
                moves |= r;
                if((r & Table.COLUMN_MASK_MAP[Table.COLS-1]) != 0 || (r & occupied) != 0) right = false;
            }

        }
        return moves & Table.FIELD_MASK;
    }

    /**
     * Brute force method of generating the moves for the bishop, this is used in the generation of the magic tables.
     * @param square square on which the bishop is located
     * @param occupied the bitboard containing all the occupancies
     * @return the move mask of the bishop
     */
    static long getBishopMovesBF(int square, long occupied){
        long moves = 0L;

        // bitmask of position on square
        long position = Table.INDEX_BITBOARD_MAP[square];

        // steps left
        int left = Table.INDEX_COLUMN_MAP[square];
        int right = Table.COLS - Table.INDEX_COLUMN_MAP[square] - 1;

        // the longs in which we store what position we are exploreing
        long nwl, swl, nel, sel;

        // Booleans used for tracking if we are at the edge of the board or have a collision
        boolean nw, sw, ne, se;
        nw = (position & Table.COLUMN_MASK_MAP[0] & Table.ROW_MASK_MAP[Table.ROWS - 1]) == 0;
        sw = (position & Table.COLUMN_MASK_MAP[0] & Table.ROW_MASK_MAP[0]) == 0;
        ne = (position & Table.COLUMN_MASK_MAP[Table.COLS-1] & Table.ROW_MASK_MAP[Table.ROWS - 1]) == 0;
        se = (position & Table.COLUMN_MASK_MAP[Table.COLS-1] & Table.ROW_MASK_MAP[0]) == 0;

        // Essentially Table.createDiagonalMask with collisions
        for(int i = 1; i <= left; i++){
            if(nw){
                // north-west
                nwl = position << (i*Table.COLS - i);
                moves |= nwl;
                if ((nwl & occupied) != 0L) nw = false;
            }
            if(sw){
                // south-west
                swl = position >> (i*Table.COLS + i);
                moves |= swl;
                if ((swl & occupied) != 0L) sw = false;

            }
        }
        for(int i = 1; i <= right; i++){
            if(ne){
                // north-east
                nel = position << (i*Table.COLS + i);
                moves |= nel;
                if((nel & occupied) != 0L) ne = false;
            }
            if(se){
                // south-east
                sel = position >> (i*Table.COLS - i);
                moves |= sel;
                if((sel & occupied) != 0L) se = false;
            }
        }

        return moves & Table.FIELD_MASK;
    }

}
