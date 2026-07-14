package GUI;

import Engine.State;
import Engine.Support.Table;
import GUI.Board.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class UI extends JFrame implements KeyListener {


    JPanel controlPanel;
    JPanel gamePanel;

    JBot botPanel;
    JNavigation navigationPanel;
    JStats statsPanel;

    BoardController boardController;


    public UI() throws Exception {
        super("palaeogadus");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.setupController();
        this.setupGamePanel();
        this.setupControlPanel();
        this.setup();

    }

    void setupController(){
        boardController = new BoardController(new State());
    }

    void setupGamePanel() throws Exception {
        this.gamePanel = new JBoardView(this.boardController);
        this.add(this.gamePanel, BorderLayout.CENTER);
    }

    void setupControlPanel() throws Exception {
        this.controlPanel = new JPanel();
        this.controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        this.botPanel = new JBot(this.boardController);
        this.navigationPanel = new JNavigation(this.boardController);
        this.statsPanel = new JStats(this.boardController);

        this.controlPanel.add(navigationPanel);
        this.controlPanel.add(botPanel);
        this.controlPanel.add(statsPanel);

        this.add(controlPanel, BorderLayout.EAST);
    }

    void setup(){
        this.pack();
        this.setSize(JBoardView.SQUARE_SIZE* Table.COLS + 350, JBoardView.SQUARE_SIZE * Table.ROWS + 30);
        this.setVisible(true);

        this.addKeyListener(this);
        this.setFocusable(true);
        this.requestFocusInWindow();
    }


    /**
     * Invoked when a key has been typed.
     * See the class description for {@link KeyEvent} for a definition of
     * a key typed event.
     *
     * @param e the event to be processed
     */
    @Override
    public void keyTyped(KeyEvent e) {
    }

    /**
     * Invoked when a key has been pressed.
     * See the class description for {@link KeyEvent} for a definition of
     * a key pressed event.
     *
     * @param e the event to be processed
     */
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT  -> boardController.back();
            case KeyEvent.VK_RIGHT -> boardController.forward();
            case KeyEvent.VK_S     -> boardController.start();
        }
    }

    /**
     * Invoked when a key has been released.
     * See the class description for {@link KeyEvent} for a definition of
     * a key released event.
     *
     * @param e the event to be processed
     */
    @Override
    public void keyReleased(KeyEvent e) {

    }
}
