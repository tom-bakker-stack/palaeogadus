package Engine.Support;

public record TriTuple<E, F, G>(E first, F second, G third){
    /**
     * String representation of the triple
     * @return string representation
     */
    @Override
    public String toString() {
        return "(" + first + ", " + second + ", " + third + ")";
    }
}
