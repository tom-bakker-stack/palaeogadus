package Engine.TranspositionTable;

import Engine.State;

import java.util.Arrays;
import java.util.Objects;


public class TranspositionTable {
    // Source: https://www.chessprogramming.org/Transposition_Table

    public static int BITS = 20;
    public static int SIZE = (1 << BITS);

    public TableEntry[] table = new TableEntry[SIZE];


    /**
     * Endpoint to insert a state into the transposition table
     * @param state state which we want to insert
     * @param bestMove best move from this state found in teh search
     * @param bestValue value corresponding to this state
     * @param flag type of entry: (upper bound = 1, equal 0, lower bound = -1)
     * @param height the length of the subtree
     */
    public void insert(State state, int bestMove, int bestValue, byte flag, int height){
        // Zobrist hashing
        long hash = Zobrist.hash(state);

        // extracting primary and secondary
        int index  = primary(hash);
        long secondary = secondary(hash);

        // We the Deep Replacement strategy here
        if(table[index] == null)
            table[index] = new TableEntry(bestValue, flag, bestMove, height, secondary);
        else if(table[index].height < height)
            table[index] = new TableEntry(bestValue, flag, bestMove, height, secondary);

    }

    /**
     * Return the entry of a state in the transposition table, if it does not exist return null
     * @param state state which we want to look up in the table
     * @return the entry if exists else null
     */
    public TableEntry get(State state){
        long hash = Zobrist.hash(state);
        int index  = primary(hash);
        long secondary = secondary(hash);
        TableEntry entry = table[index];
        if(entry != null  && entry.hashKey == secondary)
            return this.table[index];
        return null;
    }

    /**
     * Returns the size of the table, i.e. non-null entries
     * @return size of the table
     */
    public int size(){
        return Arrays.stream(table).filter(Objects::nonNull).toList().size();
    }

    /**
     * Method to generate the primary of the Zobrist hash
     * We use mask with the number of entries we have, where the table size must be a power of 2
     * @param hash the Zobrist hash
     * @return primary or index
     */
    public int primary(long hash){
        return Math.toIntExact(hash & (SIZE - 1));
    }

    /**
     * Method to compute the secondary of the Zobrist hash
     * @param hash the Zobrist hash
     * @return secondary or hash
     */
    public long secondary(long hash){
        return hash >>> BITS;
    }
}
