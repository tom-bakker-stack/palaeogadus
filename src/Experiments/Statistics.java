package Experiments;

import Engine.Support.Counter;

import java.io.Serializable;

public class Statistics implements Serializable {


    public Counter visited = new Counter();
    public Counter cutOffs = new Counter();
    public Counter transpositions = new Counter();
    public Counter reachedDepth = new Counter();

    /** Runtime in MS */
    public long time = 0;


    /**
     * Method to serialise the statistics into a JSON fragment
     * @return json fragment of the collected statistics
     */
    @Override
    public String toString() {
        return "\"visited\": " + visited.getClock() + ", "
                + "\"maxDepth\": " + reachedDepth.getClock() + ", "
                + "\"cutOffs\": " + cutOffs.getClock() + ", "
                + "\"transpositions\": " + transpositions.getClock() + ", "
                + "\"runtime\": " + time;
    }

}
