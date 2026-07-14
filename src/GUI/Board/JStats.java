package GUI.Board;

import Search.AEvaluate;
import Search.Heuristics.MaterialEval;
import Search.Heuristics.MobilityEval;
import Search.Heuristics.PieceSquareEval;

import javax.swing.*;

public class JStats extends JPanel {
    private final BoardController controller;
    private final JLabel turnLabel;
    private final JLabel mobilityEvalLabel, materialEvalLabel, pieceSquareEval;
    private final JLabel movesLabel;
    private final JLabel gameOverLabel;
    private final JLabel winnerLabel;

    private static final AEvaluate[] eval = {new MaterialEval(), new MobilityEval(), new PieceSquareEval()};

    /**
     * Constructor for JStats
     * @param controller board controller to read the game state from
     */
    public JStats(BoardController controller) {
        this.controller = controller;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        turnLabel = new JLabel("Turn: -");
        mobilityEvalLabel = new JLabel("Mobility: -");
        materialEvalLabel = new JLabel("Material: -");
        pieceSquareEval = new JLabel("Piece Square: -");

        movesLabel = new JLabel("Moves: 0");
        gameOverLabel = new JLabel("Game over: -");
        winnerLabel = new JLabel("Winner: -");

        this.refresh();

        add(turnLabel);
        add(mobilityEvalLabel);
        add(materialEvalLabel);
        add(pieceSquareEval);
        add(movesLabel);
        add(gameOverLabel);

        this.controller.addRefresher(this::refresh);
    }

    /**
     * Compute the statistics for a given position, mainly used in the debugging process
     */
    public void refresh() {
        turnLabel.setText("Turn: " + (controller.state.whiteTurn ? "White" : "Black"));
        materialEvalLabel.setText("Material: " + eval[0].evaluate(this.controller.state));
        mobilityEvalLabel.setText("Mobility: " + eval[1].evaluate(this.controller.state));
        pieceSquareEval.setText("Piece Square: " + eval[2].evaluate(this.controller.state));
        movesLabel.setText("Moves: " + controller.getHistorySize());
        gameOverLabel.setText("Playing");
        if(controller.state.gameOver()) {
            gameOverLabel.setText("Game Over");
            winnerLabel.setText(controller.state.whiteTurn ? "White" : "Black");
        }
        else if(controller.state.draw()) {
            gameOverLabel.setText("Draw");
        }

    }
}