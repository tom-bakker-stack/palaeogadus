package Experiments;

import Engine.MoveGeneration.MoveGenerator;
import Engine.Support.Writer;

import java.util.ArrayList;
import java.util.List;

public class MatchSummary extends Writer {

    private final List<Statistics> stats;

    private final List<Integer> moves;

    String winner;

    long time;


    /**
     * Constructor for MatchSummary
     */
    public MatchSummary() {
        stats = new ArrayList<>();
        moves = new ArrayList<>();
    }

    public void update(Statistics stats) {
        this.stats.add(stats);
    }

    public void update(int move){
        this.moves.add(move);
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public void settime(long time) {
        this.time = time;
    }

    /**
     * Method to serialise the match into a JSON document
     * @return json document describing the winner, runtime and each move played
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"winner\": ").append("\"").append(this.winner).append("\"").append(",\n");
        sb.append("\"runtime\": ").append(this.time).append(",\n");
        sb.append("\"match_summary\": [\n");
        for (int i = 0; i < moves.size(); i++) {
            int move = moves.get(i);
            sb.append("\t{")
            .append(stats.get(i))
            .append(", \"from\": ").append(MoveGenerator.from(move)).append(", ")
            .append("\"to\": ").append(MoveGenerator.to(move)).append(", ")
            .append("\"captured\": ").append(MoveGenerator.pieceCaptured(move)).append(", ")
            .append("\"kind_of_move\": ").append(MoveGenerator.kindOfMove(move));

            // no trailing comma on the last entry
            if(moves.size() == i+1) sb.append("}\n");
            else sb.append("},\n");
        }
        sb.append("]\n}");

        return sb.toString();
    }
}
