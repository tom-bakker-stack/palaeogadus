package GUI.Board;

import Engine.TranspositionTable.Zobrist;
import javax.swing.*;
import java.awt.*;

public class JNavigation extends JPanel {
    private final BoardController controller;

    /**
     * Constructor for JNavigation
     * @param controller board controller to navigate through the game history
     */
    public JNavigation(BoardController controller) {
        this.controller = controller;

        // Set the main panel's layout to vertical BoxLayout
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Create navPanel with horizontal BoxLayout for Back and Forward buttons
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.X_AXIS));
        this.setupBackButton(navPanel);
        this.setupForwardButton(navPanel);
        // Center the navPanel in the main panel
        navPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(navPanel);

        // Add vertical spacing for neatness
        this.add(Box.createVerticalStrut(10));

        this.setupStartButton();
        this.setupPaintAttackMask();
        this.setupBoardStateLabel();

    }


    /**
     * Button to step back one move in the history
     * @param parent panel to add the button to
     */
    void setupBackButton(JPanel parent) {
        JButton back = new JButton("Back");
        back.addActionListener(e -> {
            this.controller.back();
        });
        parent.add(back);
    }

    /**
     * Button to step forward one move in the history
     * @param parent panel to add the button to
     */
    void setupForwardButton(JPanel parent) {
        JButton forward = new JButton("Forward");
        forward.addActionListener(e -> {
            this.controller.forward();
        });
        parent.add(forward);
    }

    /**
     * Button to rewind back to the start of the game
     */
    void setupStartButton() {
        JButton start = new JButton("Go to Start");
        start.addActionListener(e -> {
            this.controller.back();
            this.controller.start();
        });
        this.add(start);
    }

    /**
     * Checkbox to toggle painting of the attack mask on the board
     */
    void setupPaintAttackMask() {
        JCheckBox paintAttackMask = new JCheckBox("Paint attack mask?");
        paintAttackMask.addActionListener(e -> {
            this.controller.setPaintAttackMask();
            this.controller.refresh();
        });
        this.add(paintAttackMask);
    }

    /**
     * Label showing the Zobrist hash of the current board state
     */
    void setupBoardStateLabel() {
        JLabel boardStateLabel = new JLabel(""+ Zobrist.hash(this.controller.state));
        this.add(boardStateLabel);
    }

}