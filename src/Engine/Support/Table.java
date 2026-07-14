package Engine.Support;

import java.util.stream.IntStream;
import java.util.stream.LongStream;

public class Table {

    public static int COLS                  = 5;
    public static int ROWS                  = 8;
    public static int SIZE                  = ROWS * COLS;

    public static long[] COLUMN_MASK_MAP    = createColumnMaskMap();
    public static long[] ROW_MASK_MAP       = createRowMaskMap();

    public static int[] INDEX_COLUMN_MAP    = createIndexColumnMap();
    public static int[] INDEX_ROW_MAP       = createIndexRowMap();
    public static long[] INDEX_BITBOARD_MAP = createIndexBoardMap();

    public static long[] ROOK_MASK_MAP      = createRookMaskMap();
    public static long[] BISHOP_MASK_MAP    = createBishopMaskMap();

    public static long FIELD_MASK           = (1L << SIZE) - 1;

    /**
     * Method to build the bitmask for each column on the board
     * @return array mapping column index to its bitmask
     */
    private static long[] createColumnMaskMap(){
        return IntStream.range(0, COLS)
                .mapToLong(Table::maskColumn)
                .toArray();
    }

    /**
     * Method to build the bitmask for each row on the board
     * @return array mapping row index to its bitmask
     */
    private static long[] createRowMaskMap(){
        return IntStream.range(0, ROWS)
                .mapToLong(Table::maskRow)
                .toArray();
    }

    /**
     * Method to build the bitmask for a single row
     * @param row row index to mask
     * @return bitmask with every bit on that row set
     */
    static long maskRow(int row) {
        // Ensure we are within bounds as well as do not overflow beyond standard long size of 64
        if (row < 0 || row >= ROWS || SIZE > 64)
            throw new IllegalArgumentException();
        // We insert the binary string with length 'width' with an offset of 'row*width' from the start
        return ((1L << COLS) - 1) << COLS*row;
    }

    /**
     * Method to build the bitmask for a single column
     * @param column column index to mask
     * @return bitmask with every bit on that column set
     */
    static long maskColumn(int column) {
        // Ensure we are within bounds as well as do not overflow beyond standard long size of 64
        if (column < 0 || column >= COLS || SIZE > 64)
            throw new IllegalArgumentException();

        // Simple for loop for which we insert at each row (width * row index + offset) a bit
        return LongStream
                .range(0, ROWS)
                .reduce(column, (res, i) -> res | (1L << (COLS*i + column))) - column;
    }

    /**
     * Method to map every board index to its column
     * @return array mapping index to column
     */
    private static int[] createIndexColumnMap(){
        return IntStream
                .range(0, SIZE)
                .map( i -> (i - COLS*(i / COLS)))
                .toArray();
    }

    /**
     * Method to map every board index to its row
     * @return array mapping index to row
     */
    private static int[] createIndexRowMap(){
        return IntStream
                .range(0, SIZE)
                .map( i -> i/COLS)
                .toArray();
    }

    /**
     * Method to map every board index to its bitboard representation
     * @return array mapping index to bitboard
     */
    private static long[] createIndexBoardMap(){
        return IntStream
                .range(0, SIZE)
                .mapToLong(i -> 1L << i)
                .toArray();
    }

    /**
     * Method to build the rook attack mask (rank and file, minus borders) for every index
     * @return array mapping index to rook mask
     */
    private static long[] createRookMaskMap(){
        long[] result = new long[SIZE];
        for(int i = 0; i < SIZE; i++){
            // Insertint the large mask
            result[i] = COLUMN_MASK_MAP[INDEX_COLUMN_MAP[i]] | ROW_MASK_MAP[INDEX_ROW_MAP[i]];

            // Removing position
            result[i] &= ~INDEX_BITBOARD_MAP[i];

            // Remove borders -> we go from 2^(width + height - 2) possible state to 2^(width + height - 4) states
            if (INDEX_ROW_MAP[i] != ROWS - 1) // not top row
                result[i] &= ~ROW_MASK_MAP[ROWS - 1];
            if (INDEX_ROW_MAP[i] != 0) // not bottom row
                result[i] &= ~ROW_MASK_MAP[0];
            if (INDEX_COLUMN_MAP[i] != 0) // not left column
                result[i] &= ~COLUMN_MASK_MAP[0];
            if (INDEX_COLUMN_MAP[i] != COLS - 1) // not right column
                result[i] &= ~COLUMN_MASK_MAP[COLS - 1];
        }

        return result;
    }

    /**
     * Method to build the bishop attack mask (diagonals, minus borders) for every index
     * @return array mapping index to bishop mask
     */
    private static long[] createBishopMaskMap(){
        long[] result = new long[SIZE];
        for(int i = 0; i < SIZE; i++)
            result[i] = createDiagonalMask(i);
        return result;
    }

    /**
     * Method to build the diagonal bitmask for a single board position
     * @param position index for which we want the diagonal mask
     * @return diagonal mask with borders removed
     */
    static long createDiagonalMask(int position){
        long result = 0L;
        long seed = INDEX_BITBOARD_MAP[position];

        // steps left
        int left = INDEX_COLUMN_MAP[position];
        int right = COLS - INDEX_COLUMN_MAP[position] - 1;
        int bottom = INDEX_ROW_MAP[position];
        int top = ROWS - INDEX_ROW_MAP[position];

        for(int i = 1; i <= Math.min(left, top); i++)
            result |= seed << (i*COLS - i); // top left
        for(int i = 1; i <= Math.min(left, bottom); i++)
            result |= seed >> (i*COLS + i); // bottom left
        for (int i = 1; i <= Math.min(right, top); i++)
            result |= seed << (i*COLS + i); // top right
        for (int i = 1; i <= Math.min(right, bottom); i++)
            result |= seed >> (i*COLS - i); // bottom right


        return result & ~(COLUMN_MASK_MAP[0] | COLUMN_MASK_MAP[COLS - 1] | ROW_MASK_MAP[0] | ROW_MASK_MAP[ROWS - 1]);
    }

}
