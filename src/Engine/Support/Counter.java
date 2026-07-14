package Engine.Support;

/**
 * Given java does not allow for c like passing of primitive types/pointers,
 * this is used for tracking nodes visited, transpositions etc.
 */
public class Counter {


    int clock = 0;

    public void increaseClock(){
        clock++;
    }

    public int getClock(){
        return clock;
    }

    public void setClock(int clock){
        this.clock = clock;
    }
}
