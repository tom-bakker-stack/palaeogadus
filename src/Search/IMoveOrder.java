package Search;

public interface IMoveOrder {

    /**
     * Given a set of moves order according to this classes policy
     * @param moves moves we want to order (unordered)
     * @param noMoves number of moves in the array
     */
    void order(int[] moves, int noMoves);
}
