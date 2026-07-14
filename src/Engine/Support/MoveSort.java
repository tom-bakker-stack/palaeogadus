package Engine.Support;

import Engine.MoveGeneration.MoveGenerator;
import Search.IMoveOrder;

public class MoveSort implements IMoveOrder {
    //Implementation of psuedo code: https://en.wikipedia.org/wiki/Quicksort


    /**
     * Method to recursively sort the moves in descending order of move kind
     * @param A array of moves to sort
     * @param lo lower bound of the range to sort
     * @param hi upper bound of the range to sort
     */
    public static void quicksort(int[] A, int lo, int hi){
        if (lo >= hi) return;

        // get next pivot index
        int partition = partition(A, lo, hi);

        // sort partitions
        quicksort(A, lo, partition - 1); // left
        quicksort(A, partition + 1, hi); // right
    }


    /**
     * Method to partition the moves around a pivot (the move kind of the last element)
     * @param A array of moves to partition
     * @param lo lower bound of the range to partition
     * @param hi upper bound of the range to partition, also holds the pivot
     * @return final index of the pivot
     */
    static int partition(int[] A, int lo, int hi){
        int pivot = MoveGenerator.kindOfMove(A[hi]);
        int i = lo;
        for(int j = lo; j < hi; j++){
            if(MoveGenerator.kindOfMove(A[j]) > pivot) {
                swap(A, i, j);
                i++;
            }
        }
        swap(A, i, hi);
        return i;
    }

    /**
     * Method to swap two integers in an array based on indices i, j
     * @param A the array in which to swap the values
     * @param i position of value one
     * @param j position of value two
     */
    static void swap(int[] A, int i, int j){
        int temp = A[j];
        A[j] = A[i];
        A[i] = temp;
    }

    /**
     * Given a set of moves order according to this classes policy
     *
     * @param moves moves we want to order (unordered)
     * @param noMoves size of the array
     */
    @Override
    public void order(int[] moves, int noMoves) {
        quicksort(moves, 0, noMoves - 1);
    }
}
