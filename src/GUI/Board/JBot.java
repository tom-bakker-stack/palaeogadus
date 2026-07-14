package GUI.Board;


import Experiments.Arena;
import Experiments.MatchSummary;
import Search.AEvaluate;
import Search.Agent;
import Search.Heuristics.*;
import Search.ASearch;
import Search.Search.*;


import java.awt.*;
import java.util.*;
import javax.swing.*;

public class JBot extends JPanel {


    private final BoardController controller;

    private static final long RESOURCES = 10;
    private static final  AEvaluate e1 = new Agg(new AEvaluate[]{new MaterialEval(), new PieceSquareEval(), new MobilityEval(), new ERandom()});

    /**
     * Constructor for JBot
     * @param controller board controller to submit bot moves to
     */
    public JBot(BoardController controller){
        this.controller = controller;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setupRandom(this);
        setupNegaMaxButton(this);
        setupNegaMaxABButton(this);
        setupNegaMaxABTTButton(this);
        setupNegaMaxABQSButton(this);
        setupNegaMaxABTTQSButton(this);
    }

    /**
     * Button to perform a random play
     * @param parent panel to add the button to
     */
     void setupRandom(JPanel parent){
        JButton random = new JButton("Random");
        random.addActionListener(e -> {
            Agent agent = new Agent();
            int move = agent.next(this.controller.state);
            this.controller.move(move);
        });
        parent.add(random);
    }

    /**
     * Button to perform a negamax play
     * @param parent panel to add the button to
     */
    void setupNegaMaxButton(JPanel parent){
        JButton negaMax = new JButton("NegaMax");
        negaMax.addActionListener(e -> {
            Agent agent = new Agent(new NegaMax(5, e1));
            int move = agent.next(this.controller.state);
            this.controller.move(move);
        });
        parent.add(negaMax);
    }

    /**
     * Button to perform a negamax alpha beta play
     * @param parent panel to add the button to
     */
    void setupNegaMaxABButton(JPanel parent){
        JButton negaMax = new JButton("NegaMax AB");
        negaMax.addActionListener(e -> {
            Agent agent = new Agent(new NegaMaxAB(7, e1));
            int move = agent.next(this.controller.state);
            this.controller.move(move);
        });
        parent.add(negaMax);
    }

    /**
     * Button to perform a negamax alpha beta with qs search play
     * @param parent panel to add the button to
     */
    void setupNegaMaxABQSButton(JPanel parent){
        JButton negaMax = new JButton("NegaMax AB QS");
        negaMax.addActionListener(e -> {
            Agent agent = new Agent(new NegaMaxABQS(6, e1));
            int move = agent.next(this.controller.state);
            this.controller.move(move);
        });
        parent.add(negaMax);
    }

    /**
     * Button to perform a negamax alpha beta with transposition tables play
     * @param parent panel to add the button to
     */
    void setupNegaMaxABTTButton(JPanel parent){
        JButton negaMax = new JButton("NegaMax AB TT");
        negaMax.addActionListener(e -> {
            Agent agent = new Agent(new NegaMaxABTT(9, e1));
            int move = agent.next(this.controller.state);
            this.controller.move(move);
        });
        parent.add(negaMax);
    }

    /**
     * Button to perform a negamax alpha beta with transposition tables play and quiescence search
     * @param parent panel to add the button to
     */
    void setupNegaMaxABTTQSButton(JPanel parent){
        JButton negaMax = new JButton("NegaMax AB TT QS");
        negaMax.addActionListener(e -> {
            Agent agent = new Agent(new NegaMaxABTTQS(7, e1));
            int move = agent.next(this.controller.state);
            this.controller.move(move);
        });
        parent.add(negaMax);
    }



}
