package Experiments;

import Engine.State;
import Search.Agent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class Arena{

    private Agent alpha, bravo;

    private boolean flipped;


    /**
     * Constructor for Arena
     * @param alpha first agent to compete
     * @param bravo second agent to compete
     */
    public Arena(Agent alpha, Agent bravo) {
        this.alpha = alpha;
        this.bravo = bravo;
        this.flipped = false;
    }

    /**
     * Method to play a single game between alpha and bravo, swapping colours if flipped
     * @return summary of the moves and statistics collected during the game
     */
    public MatchSummary play(){
        State board = new State();
        board.generateMoves();

        Statistics stats;
        MatchSummary summary =  new MatchSummary();
        int move;
        long startTime = System.currentTimeMillis();
        while(!board.gameOver() && !board.draw()){
            stats = new Statistics();
            if(board.whiteTurn){
                if(flipped)
                    move = bravo.next(board, stats);
                else
                    move = alpha.next(board, stats);
            }else{
                if(flipped)
                    move = alpha.next(board, stats);
                else
                    move = bravo.next(board, stats);
            }
            board.doMove(move);
            summary.update(move);
            summary.update(stats);
            board.generateMoves();
        }
        long endTime = System.currentTimeMillis();

        summary.settime(endTime - startTime);
        // updating winner
        if(board.gameOver())
            if(board.whiteTurn && !flipped)
                summary.setWinner("Loss");
            else
                summary.setWinner("Win");
        else summary.setWinner("Draw");

        return summary;
    }

    /**
     * Method to swap which agent plays white and which plays black
     */
    public void flip(){
        flipped = !flipped;
    }

    /**
     * Method to play a single game without collecting statistics
     * @param alpha agent playing white
     * @param bravo agent playing black
     * @return 0 if white wins, 1 for a draw, 2 if black wins
     */
    public static int playGame(Agent alpha, Agent bravo){
        State state = new State();
        state.generateMoves();
        int move;
        while(!state.gameOver() && !state.draw()){
            if(state.whiteTurn){
                move = alpha.next(state);
            }else{
                move = bravo.next(state);
            }
            state.doMove(move);
            state.generateMoves();
        }
        return state.gameOver() ? (state.whiteTurn ? 2 : 0) : 1;

    }

    /**
     * Method to play N games, split evenly between default and flipped colours, and write them to disk
     * @param N number of games to play
     * @param path root folder to write the game results to
     * @throws IOException error writing the results
     */
    public void playGames(int N, String path) throws IOException {
        /*
            Play N Games:
                - N/2 as white
                - N/2 as black
            Write:
                ../path/(bot name1) vs (bot name2)
                    / default
                        game_1.json
                    /flipped
                        game_1.json
         */
        // Creating folders
        Path root = Paths.get(path, this.alpha.toString() + "_" + this.bravo.toString());
        System.out.println("Root: " + root.toString());
        Path def = Path.of(root.toString(), "default"), flip = Path.of(root.toString(), "flipped");
        Files.createDirectories(root);
        Files.createDirectories(def);
        Files.createDirectories(flip);

        // Playing matches
        List<MatchSummary> matches = Stream.generate(this::play).limit(N/2).toList();
        this.flip();
        List<MatchSummary> flipped = Stream.generate(this::play).limit(N/2).toList();

        // Writing the files
        for(int i = 1; i - 1 < N/2; i++) {
            matches.get(i - 1).write(Paths.get(def.toString(), "game_" + i + ".json").toString());
            flipped.get(i - 1).write(Paths.get(flip.toString(), "game_" + i + ".json").toString());
        }

    }

}
