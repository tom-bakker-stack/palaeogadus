package Engine.TranspositionTable;

public class TableEntry{

    // Value of the node
    public int score;

    /*
        - Exact value -> 0
        - Lower bound -> -1
        - Upper bound -> 1
     */
    public byte flag;

    // Best move from this node
    public int move;

    // The effective subtree length
    public int height;

    // The hash key of the position, i.e. the last N bits of the Zobrist hash
    public long hashKey;

    /**
     * Constructor for a transposition table entry
     * @param score value of the node
     * @param flag exact, lower bound or upper bound
     * @param move best move from this node
     * @param height effective subtree length
     * @param hashKey hash key of the position
     */
    public TableEntry(int score, byte flag, int move, int height, long hashKey){
        this.score = score;
        this.flag = flag;
        this.move = move;
        this.height = height;
        this.hashKey = hashKey;
    }

}
