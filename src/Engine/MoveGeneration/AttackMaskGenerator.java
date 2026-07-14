package Engine.MoveGeneration;

import Engine.State;
import Engine.Support.Table;

import java.util.stream.IntStream;

public class AttackMaskGenerator {

    // Array containing the knight attack grid
    private static final long[] knightAttackTable = createKnightAttackTable();


    public static long attackMask(State state, boolean whiteTurn){
        if(whiteTurn)
            return (
                    AttackMaskGenerator.getWhitePawnAttack(state.whitePawns) |
                    AttackMaskGenerator.getKing(state.whiteKing) |
                    AttackMaskGenerator.getRook(state.whiteRook, state.occupied) |
                    AttackMaskGenerator.getBishop(state.whiteBishop, state.occupied)
            );
        return (AttackMaskGenerator.getBlackPawnAttack(state.blackPawns));
    }

    public static long getBlackPawnPassive(long position){ // Only pawns therefore simple naming scheme
        // Simple one step forward
        if(position == 0) return 0L;
        return (position  >> Table.COLS) & Table.FIELD_MASK;
    }

    public static long getBlackPawnAttack(long position){ // Only pawns therefore simple naming scheme
        long moves = 0L;
        /*
            We are required to test 2 attack positions:
            1. South-West: we can only move here if there is an opponent there
            2. South-East: we can only move here if there is an opponent there
         */
        if(position == 0) return 0L;
        // 1. South West
        moves |= ((position & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) >> (Table.COLS - 1));
        // 2. South East
        moves |= ((position & ~Table.COLUMN_MASK_MAP[0]) >> (Table.COLS + 1));
        return moves & Table.FIELD_MASK;
    }

    public static long getWhitePawnPassive(long position, long occupied){
        /*
            We are required to test 3 potential positions:
            1. North: we can only move here if this is an empty square
            2. North-North: we can only move here if the pawns are on their first/initial row
         */
        if(position == 0) return 0L;
        long moves = 0L;
        // 1. North
        moves |= (((position) << Table.COLS));
        // 2. 2*North if on the starting row
        moves |= ((position & Table.ROW_MASK_MAP[1] & ~((occupied & Table.ROW_MASK_MAP[2]) >> Table.COLS)) << Table.COLS*2);
        // Masking out
        return moves & Table.FIELD_MASK;
    }

    public static long getWhitePawnAttack(long position){
         /*
            We are required to test 2 potential positions:
            1. North-West: we can only move here if there is an opponent there
            2. North-East: we can only move here if there is an opponent there
         */
        if(position == 0) return 0L;
        long moves = 0L;
        // 1. North West
        moves |= ((position & ~Table.COLUMN_MASK_MAP[0]) << (Table.COLS - 1));
        // 2. North East
        moves |= ((position & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) << (Table.COLS + 1));
        return moves & Table.FIELD_MASK;
    }

    public static long getKing(long position){
        if(position == 0) return 0L;
        // We are required to test 8 potential positions
        long moves = 0L;
        // 1. North
        moves |= ((position) << Table.COLS);
        // 2. North East
        moves |= (position  & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) << (Table.COLS + 1);
        // 3. East
        moves |= (position & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) << 1;
        // 4. South East
        moves |= (position & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) >> (Table.COLS - 1);
        // 5. South
        moves |= (position) >> Table.COLS;
        // 6. South West
        moves |= (position & ~Table.COLUMN_MASK_MAP[0]) >> (Table.COLS + 1);
        // 7. West
        moves |= (position & ~Table.COLUMN_MASK_MAP[0]) >> 1;
        // 8. North West
        moves |= (position & ~Table.COLUMN_MASK_MAP[0]) << (Table.COLS - 1);

        // Prune out the moves which attack a friendly piece
        return moves & Table.FIELD_MASK;
    }

    public static long getKnight(long position){
        if(position == 0) return 0L;
        // Take the least significant bit, this is the one for which we compute the moves
        int index = Long.numberOfTrailingZeros(position);
        // Prune out the moves which attack a friendly piece
        return (knightAttackTable[index]) & Table.FIELD_MASK;
    }

    public static long getRook(long position, long occupancy){
        if(position == 0) return 0L;
        // Take the least significant bit, this is the one for which we compute the moves
        int index = Long.numberOfTrailingZeros(position);
        if(index >= 40) {
            System.out.println(position);
            System.out.println("ROOK: Shizzle going on that should not happen!");
        }
        // Prune out the moves which attack a friendly piece
        return MagicBitboard.getRookMoves(index, occupancy) & Table.FIELD_MASK;
    }

    public static long getBishop(long position, long occupancy){
        if(position == 0) return 0L;
        // Take the least significant bit, this is the one for which we compute the moves
        int index = Long.numberOfTrailingZeros(position);
        // Prune out the moves which attack a friendly piece
        return MagicBitboard.getBishopMoves(index, occupancy) & Table.FIELD_MASK;
    }

    static long[] createKnightAttackTable(){
        // For each position we generate the moves, after done this once we can easily look up its value
        return IntStream
                .range(0, Table.COLS*Table.ROWS) // For each position
                .mapToLong(i -> { // Compute Pseudo Legal Moves
                    long moves = 0L;
                    long position = Table.INDEX_BITBOARD_MAP[i];
                    // 1. North-North East
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) << (Table.COLS*2 + 1);
                    // 2. North East-East
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[Table.COLS-2] & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) << (Table.COLS + 2);
                    // 3. South East-East
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[Table.COLS-2] & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) >> (Table.COLS - 2);
                    // 4. South-South East
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[Table.COLS - 1]) >> (Table.COLS*2 - 1);
                    // 5. South-South West
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[0]) >> (Table.COLS*2 + 1);
                    // 6. South West-West
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[1] & ~Table.COLUMN_MASK_MAP[0]) >> (Table.COLS + 2);
                    // 7. North West-West
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[1] & ~Table.COLUMN_MASK_MAP[0]) << (Table.COLS - 2);
                    // 8. North-North West
                    moves |= (position  & ~Table.COLUMN_MASK_MAP[0]) << (Table.COLS*2 - 1);
                    return moves & Table.FIELD_MASK;
                })
                .toArray();
    }

}
