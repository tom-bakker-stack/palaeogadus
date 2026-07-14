package Engine.Support;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public record Tuple<E, F>(E first, F second) {

    /**
     * String representation of the pair
     * @return string representation
     */
    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }

    /**
     * Method to swap the first and second element of the pair
     * @return swapped pair
     */
    public Tuple<F, E> swap(){
        return new Tuple<>(this.second(), this.first());
    }

    /**
     * Method to split a list of pairs into a pair of lists
     * @param sequence list of pairs to unzip
     * @return pair of lists
     */
    public static <E, F> Tuple<List<E>, List<F>> unZip(List<Tuple<E, F>> sequence) {
        return new Tuple<>(
                sequence.stream().map(Tuple::first).toList(),
                sequence.stream().map(Tuple::second).toList()
        );
    }

    /**
     * Method to combine two equally sized lists into a list of pairs
     * @param a first list
     * @param b second list
     * @return list of pairs
     */
    public static <E, F> List<Tuple<E, F>> zip(List<E> a, List<F> b) {
        assert a.size() == b.size();
        return IntStream.range(0, a.size())
                .mapToObj(i -> new Tuple<>(a.get(i), b.get(i)))
                .toList();
    }

    /**
     * Method to flatten a list of pairs into a single list
     * @param pairs list of pairs to linearize
     * @return flattened list
     */
    public static <E> List<E> linearize(List<Tuple<E, E>> pairs){
        List<E> result = new ArrayList<>(pairs.size()*2);
        pairs.forEach(pair -> {
            result.add(pair.first());
            result.add(pair.second());
        });
        return result;
    }

    /**
     * Method to concatenate two lists of pairs
     * @param a first list of pairs
     * @param b second list of pairs
     * @return concatenated list of pairs
     */
    public static <E, F> List<Tuple<E, F>> linearize(List<Tuple<E, F>> a, List<Tuple<E, F>> b){
        List<Tuple<E, F>> result = new ArrayList<>(a.size()*b.size());
        result.addAll(a);
        result.addAll(b);
        return result;
    }

}

