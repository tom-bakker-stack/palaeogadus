package GUI.Board;

import Engine.Support.Tuple;
import Engine.Support.Table;
import GUI.Board.Support.PieceSprites;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;

public class JBoardView extends JPanel implements MouseListener {

    public static final int SQUARE_SIZE = 80;
    public static final int MOVE_DIAMETER = SQUARE_SIZE / 3;
    private static final Color WHITE_COLOR = new Color(238, 238, 213);
    private static final Color BLACK_COLOR = new Color(124, 149, 93);
    private final PieceSprites pieces;

    static int PROMOTION_PIECE_SIZE = 2 * SQUARE_SIZE / 3;
    static int PROMOTION_OFFSET_Y = SQUARE_SIZE + ((SQUARE_SIZE - PROMOTION_PIECE_SIZE)/2);
    static int BORDER_ROUNDING = 30;

    private final BoardController controller;

    public JBoardView(BoardController controller) throws Exception {
        super();
        this.pieces = new PieceSprites();
        this.controller = controller;
        addMouseListener(this);
        this.controller.addRefresher(this::repaint);
    }

    // extend the superclass
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        this.paintBoard(g);
        this.paintPieces(g);
        this.paintAttackMask(g);
        this.paintMoves(g);
        this.paintPromotion(g);
        this.paintDraw(g);
        this.paintGameOver(g);
    }

    // 1. Painting Board
    /**
     * Paints in alternating colors the chessboard.
     * @param g Graphics object on which we draw the squares
     */
    private void paintBoard(Graphics g) {
        for (int row = 0; row < Table.ROWS; row++) {
            for (int col = 0; col < Table.COLS; col++) {
                g.setColor((row + col) % 2 == 0 ? WHITE_COLOR : BLACK_COLOR);
                g.fillRect(col * SQUARE_SIZE, row * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE);
            }
        }
    }

    // 2. Painting Pieces
    /**
     * Method to paint the all the pieces on the board, uses the state of the controller to do this
     * @param g Graphics object on which we draw the pieces
     */
    private void paintPieces(Graphics g) {
        // Painting white pawns
        this.paintPiece(g, this.controller.getWhitePawns(), 5);
        // Painting white king
        this.paintPiece(g, this.controller.getWhiteKing(), 0);
        // Painting white bishop
        this.paintPiece(g, this.controller.getWhiteBishop(), 2);
        // Painting white knight
        this.paintPiece(g, this.controller.getWhiteKnight(), 3);
        // Painting white rook
        this.paintPiece(g, this.controller.getWhiteRook(), 4);
        // Painting black pawns
        this.paintPiece(g, this.controller.getBlackPawns(), 11);

    }

    /**
     * Method to paint a unique piece onto the canvas
     * @param g Graphics object on which we draw this piece
     * @param position x, y position on the chess board i.e. (0,5) -> A5, (1, 6) -> B6, etc...
     * @param id the id of the piece we are drawing in these positions
     */
    private void paintPiece(Graphics g, List<Tuple<Integer, Integer>> position, int id){
        position
        .stream()
        .map(JBoardView::scaleCoordinates)
        .forEach(p -> {
            g.drawImage(pieces.getPiece(id), p.first(), p.second(), SQUARE_SIZE, SQUARE_SIZE, this);
        });
    }

    // 3. Painting Moves
    /**
     * Method to paint the moves, if the controller contains move we want need to paint -> paint them.
     * @param g Graphics object on which we draw the moves
     */
    private void paintMoves(Graphics g) {
        // Getting moves and mapping them to this coordinate system
        List<Tuple<Integer, Integer>> moves = controller.getMoves().stream().map(JBoardView::scaleCoordinates).toList();
        // if there exist moves we paint them
        if(!moves.isEmpty()){
            moves.forEach(move -> {
                g.setColor(Color.DARK_GRAY);
                g.fillOval(move.first() + MOVE_DIAMETER, move.second() + MOVE_DIAMETER, MOVE_DIAMETER, MOVE_DIAMETER);
            });
        }
    }
    
    /**
     * Method to draw the promotion pieces in case of a promotion
     * @param g Graphics object on which we draw the promotion pieces
     */
    private void paintPromotion(Graphics g) {
        // Background bar
        if(controller.promotionPosition == null) return;
        int root = computePromotionRoot();
        g.setColor(WHITE_COLOR);

        // painting background rec
        g.fillRoundRect(root, SQUARE_SIZE,
                PROMOTION_PIECE_SIZE * 4, SQUARE_SIZE,
                BORDER_ROUNDING, BORDER_ROUNDING);

        // king
        g.drawImage(pieces.getPiece(0), //king
                root, PROMOTION_OFFSET_Y,
                PROMOTION_PIECE_SIZE, PROMOTION_PIECE_SIZE, this);

        // bishop
        g.drawImage(pieces.getPiece(2),
                root + PROMOTION_PIECE_SIZE, PROMOTION_OFFSET_Y,
                PROMOTION_PIECE_SIZE, PROMOTION_PIECE_SIZE, this);

        // knight
        g.drawImage(pieces.getPiece(3),
                root + PROMOTION_PIECE_SIZE * 2, PROMOTION_OFFSET_Y,
                PROMOTION_PIECE_SIZE, PROMOTION_PIECE_SIZE, this);

        // rook
        g.drawImage(pieces.getPiece(4),
                root + PROMOTION_PIECE_SIZE * 3, PROMOTION_OFFSET_Y,
                PROMOTION_PIECE_SIZE, PROMOTION_PIECE_SIZE, this);
    }

    /**
     * Method to paint the moves, if the controller contains move we want need to paint -> paint them.
     * @param g Graphics object on which we draw the moves
     */
    private void paintAttackMask(Graphics g) {
        if(!this.controller.paintAttackMask()) return;
        // Getting moves and mapping them to this coordinate system
        List<Tuple<Integer, Integer>> moves = controller.getAttackMask().stream().map(JBoardView::scaleCoordinates).toList();
        // if there exist moves we paint them
        if(!moves.isEmpty()){
            moves.forEach(move -> {
                g.setColor(Color.RED);
                g.fillOval(move.first() + MOVE_DIAMETER, move.second() + MOVE_DIAMETER, MOVE_DIAMETER, MOVE_DIAMETER);
            });
        }
    }

    /**
     * Compute the starting point of the box in which we draw the promotions
     * @return the x position of the starting point
     */
    int computePromotionRoot(){
        return Math.max(Math.min(scaleCoordinates(controller.promotionPosition).first() - (int)(1.5*PROMOTION_PIECE_SIZE), (Table.COLS-1)*SQUARE_SIZE), 0);
    }

    /**
     * Compute the X domain in which we draw the promotion pieces
     * @return X domain
     */
    Tuple<Integer, Integer> promotionX(){
        int root = computePromotionRoot();
        return new Tuple<>(root, root + 4*PROMOTION_PIECE_SIZE);
    }

    /**
     * Compute the Y domain in which we draw the promotion pieces
     * @return Y domain
     */
    Tuple<Integer, Integer> promotionY(){
        return new Tuple<>(SQUARE_SIZE, SQUARE_SIZE*2);
    }

    /**
     * Given a pair (x,y) coordinates on the chessboard this method scales them to fit to the board we are painting
     * @param coordinate (x,y) coordinates on the chessboard
     * @return scaled coordinate by SQUARE_SIZE
     */
    private static Tuple<Integer, Integer> scaleCoordinates(Tuple<Integer, Integer> coordinate){
        return new Tuple<>(coordinate.first()*SQUARE_SIZE, (Table.ROWS - 1 - coordinate.second())*SQUARE_SIZE);
    }

    /**
     * Given a pair (x,y) coordinates on the Canvas, inverse scale to match the chessboard (x, y) coordinate system.
     * @param coordinate (x,y) coordinates on the canvas
     * @return inverse scaled coordinate by SQUARE_SIZE
     */
    private static Tuple<Integer, Integer> scaleInvCoordinates(Tuple<Integer, Integer> coordinate){
        return new Tuple<>(coordinate.first()/SQUARE_SIZE, Table.ROWS - 1 - (coordinate.second()/SQUARE_SIZE));
    }

    /**
     * Invoked when the mouse button has been clicked (pressed
     * and released) on a component.
     * @param e the event to be processed
     */
    @Override
    public void mouseClicked(MouseEvent e) {}

    /**
     * Invoked when a mouse button has been pressed on a component.
     * @param e the event to be processed
     */
    @Override
    public void mousePressed(MouseEvent e) {
        // get coordinates of the mouse press
        Tuple<Integer, Integer> position = new Tuple<>(e.getX(), e.getY());

        if(controller.promotionPosition != null){
            // Getting promtion bounds
            Tuple<Integer, Integer> promotionBoundX = promotionX();
            Tuple<Integer, Integer> promotionBoundY = promotionY();

            // We might update coordinates if we are in here
            if( position.first() >= promotionBoundX.first() &&
                position.first() <= promotionBoundX.second() &&
                position.second() >= promotionBoundY.first() &&
                position.second() <= promotionBoundY.second()){
                // We have a selection in bounds, then determingin what piec eis easy
                int piece = (position.first() - promotionBoundX.first() )/PROMOTION_PIECE_SIZE;
                position = new Tuple<>(piece, -1);
            }else{
                // scale to board coordinate
                position = scaleInvCoordinates(position);
            }

        }else{
            // scale to board coordinate
            position = scaleInvCoordinates(position);
        }

        // call our controller with the input
        this.controller.call(position);
        // After each interaction repaint
        this.repaint();

    }

    /**
     * Game over graphics, this method was done by CHATGPT!
     * @param g graphcis object to paint on
     */
    private void paintGameOver(Graphics g) {
        if (this.controller.state.gameOver()) {
            int width = SQUARE_SIZE * Table.COLS;
            int height = SQUARE_SIZE * Table.ROWS;

            Font font = new Font("Arial", Font.BOLD, 30);
            g.setFont(font);
            FontMetrics fm = g.getFontMetrics();

            String text1 = "GAME OVER";
            String text2 = this.controller.state.whiteTurn ? "Black Won" : "White Won";

            int text1Width = fm.stringWidth(text1);
            int text2Width = fm.stringWidth(text2);
            int textHeight = fm.getAscent();

            int x1 = (width - text1Width) / 2;
            int x2 = (width - text2Width) / 2;
            int y1 = (height - textHeight) / 2;
            int y2 = y1 + textHeight + 20;

            // Draw shadow for readability
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(text1, x1 + 3, y1 + 3);
            g.drawString(text2, x2 + 3, y2 + 3);

            // Draw main text
            g.setColor(new Color(255, 0, 0));
            g.drawString(text1, x1, y1);
            g.setColor(this.controller.state.whiteTurn ? Color.BLACK : Color.WHITE);
            g.drawString(text2, x2, y2);
        }
    }

    /**
     * Draw graphics, this method was done by CHATGPT!
     * @param g graphcis object to paint on
     */
    private void paintDraw(Graphics g) {
        // todo this was genAI
        if (this.controller.state.draw() && !this.controller.state.gameOver()) {
            int width = SQUARE_SIZE * Table.COLS;
            int height = SQUARE_SIZE * Table.ROWS;

            Font font = new Font("Arial", Font.BOLD, 30);
            g.setFont(font);
            FontMetrics fm = g.getFontMetrics();

            String text1 = "DRAW";

            int text1Width = fm.stringWidth(text1);
            int textHeight = fm.getAscent();

            int x1 = (width - text1Width) / 2;
            int y1 = (height - textHeight) / 2;

            // Draw shadow for readability
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(text1, x1 + 3, y1 + 3);

            // Draw main text
            g.setColor(new Color(255, 0, 0));
            g.drawString(text1, x1, y1);
            g.setColor(this.controller.state.whiteTurn ? Color.BLACK : Color.WHITE);
        }
    }

    /**
     * Invoked when a mouse button has been released on a component.
     * @param e the event to be processed
     */
    @Override
    public void mouseReleased(MouseEvent e) {}

    /**
     * Invoked when the mouse enters a component.
     * @param e the event to be processed
     */
    @Override
    public void mouseEntered(MouseEvent e) {}

    /**
     * Invoked when the mouse exits a component.
     * @param e the event to be processed
     */
    @Override
    public void mouseExited(MouseEvent e) {}
}
