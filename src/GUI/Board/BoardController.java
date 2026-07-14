package GUI.Board;

import Engine.MoveGeneration.MoveGenerator;
import Engine.State;
import Engine.Support.TriTuple;
import Engine.Support.Tuple;
import Engine.Support.Table;

import java.util.*;

public class BoardController {


    State state;
    List<
        TriTuple<
            Tuple<Integer, Integer>, // From coordinates
            Tuple<Integer, Integer>, // To coordinate
            Integer // integer encoding of this move, which is used in the state
        >
    > moves;

    public Tuple<Integer, Integer> promotionPosition;

    Tuple<Integer, Integer> scope;

    private List<Integer> encodedMoves;
    private List<Integer> bufferMoves;
    private List<Runnable> r;

    private boolean paintAttackMask;


    public BoardController(State state) {
        this.reset();
        this.state = state;
        this.r = new ArrayList<>();
        this.paintAttackMask = false;
    }

    /**
     * Method poses as access point of the controller, controller will update state solely based on x, y coordinates
     * of the mouse in the JBoardView.
     * Responsible for:
     * <ol>
     *     <li>Computing moves</li>
     *     <li>Performing moves</li>
     *     <li>Updating state</li>
     * </ol>
     * @param coordinate (x, y) coordinate on the board which has been pressed
     */
    public void call(Tuple<Integer, Integer> coordinate){
        if(this.state.gameOver() || this.state.draw()){
            this.reset();
            this.refresh();
            return;
        }
        // generate moves if they do not exist yet
        if(this.moves == null)
            this.updateMoves();
        if(this.scope == null) // we insert the explore move
            this.explore(coordinate);
        else// we try to perform the move
            this.move(coordinate);
    }

    /**
     * If we press a square and there is no move in scope,
     * this method sets the scope, which is later used to filter out moves which should not be painted.
     * @param coordinate (x, y) coordinate of the FROM position
     */
    void explore(Tuple<Integer, Integer> coordinate){
        this.scope = (this.state.occupied & (1L << coordinateToIndex(coordinate))) != 0 ? coordinate : null;
    }

    /**
     * If we press a square and there is a move in scope,
     * this method test if we can move to this position and updates the state accordingly.
     * @param coordinate (x, y) coordinate of the FROM position

     */
    void move(Tuple<Integer, Integer> coordinate){
        // extracting encoded move from coordinate
        List<Integer> move = (coordinate.second() == -1) ? this.getMove(coordinate.first()) : this.getMove(coordinate);
        // if move exists
        if (move.size() == 1) { // the move is done
            this.move(move.getFirst());
        } else if (move.size() > 1) { // we have a promotion
            this.promotionPosition = coordinate;
            return;
        }else{// move does not exist, try to reset scope with new coordinate
            this.explore(coordinate);
        }
        this.promotionPosition = null;
    }

    /**
     * General endpoint to perform a move, given the int encododing, bots will use this method as well as the human player
     * @param move encoded move you want to perform
     */
    public void move(int move){
        // we split the save here so we remove the buffered ones
        this.bufferMoves = new ArrayList<>();
        // updating history
        this.encodedMoves.add(move);
        // updating state
        this.state.doMove(move);
        // updating new set of moves
        this.updateMoves();
        // resetting scope & moves
        this.scope = null;
        this.refresh();
    }

    /**
     * Reset all variables and state, in case of game over or press on reset
     */
    void reset(){
        this.state = new State();
        this.moves = null;
        this.scope = null;
        this.promotionPosition = null;
        this.encodedMoves = new ArrayList<>();
        this.bufferMoves = new ArrayList<>();
    }

    /**
     * Method to move backward 1 move if possible
     */
    public void back(){
        if(this.encodedMoves.isEmpty()) return;
        // Get the latest move
        int move = this.encodedMoves.getLast();
        // undo the move
        this.state.unDoMove(move);
        // Recomputing possible moves
        this.updateMoves();
        // update the buffer zone in case we want to go forward
        this.bufferMoves.add(move);
        // remove from encoded
        this.encodedMoves.removeLast();
        this.refresh();
    }

    /**
     * Method to move forward 1 move if possible
     */
    public void forward(){
        if(this.bufferMoves.isEmpty()) return;
        // Get the move from the buffermoves move
        int move = this.bufferMoves.getLast();
        // undo the move
        this.state.doMove(move);
        // Recomputing possible moves
        this.updateMoves();
        // insert into the encodedMoves
        this.encodedMoves.add(move);
        // update the buffer zone in case we want to go forward
        this.bufferMoves.removeLast();

        this.refresh();
    }

    /**
     * Start method will move all the moves so you can replay
     */
    public void start(){
        for(int i = 0; i < this.bufferMoves.size(); i++)
            this.back();
    }

    public int getHistorySize(){
        return this.encodedMoves.size();
    }

    /**
     * Notifies other components when a refresh happens
     */
    void refresh(){
        this.r.forEach(Runnable::run);
    }

    /**
     * Set runnable which forces repaint if the case
     * @param r the repaint method
     */
    public void addRefresher(Runnable r){
        this.r.add(r);
    }

    /**
     * Method which yields the moves which can be painted on the board.
     * @return the moves which should be painted on the board / are in active consideration.
     */
    public List<Tuple<Integer, Integer>> getMoves() {
        // if there is no position in the scope return null
        if(scope == null) return Collections.emptyList();
        // filtering out moves which correspond to the scope
        return this.moves.stream()
                // linking the scope and moves
                .filter(move -> Objects.equals(move.first(), scope))
                // mapping to -> coordinates
                .map(TriTuple::second)
                .toList(); // collection to list
    }

    /**
     * Method which yields the full attack mask which can be painted on the board.
     * @return the moves in the attack mask which should be painted on the board.
     */
    public List<Tuple<Integer, Integer>> getAttackMask() {
        if(this.moves == null)
            this.updateMoves();
        // filtering out moves which correspond to the scope
        return this.moves.stream()
                // mapping to -> coordinates
                .map(TriTuple::second)
                .toList(); // collection to list
    }

    public void setPaintAttackMask(){
        this.paintAttackMask = !this.paintAttackMask;
    }

    public boolean paintAttackMask(){
        return this.paintAttackMask;
    }

    /**
     * Method which tests if move is part of scope, if so yields the encoded move to be used in the state
     * @return the move(s) if possible move
     */
    public List<Integer> getMove(int promotionPosition) {
        Tuple<Byte, Byte> promotionPiece = promotionToByte(promotionPosition);
        // filtering out moves which correspond to the scope
        return this.moves.stream()
                // linking the scope and moves
                .filter(move ->
                        Objects.equals(move.first(), scope) && // move exists
                        Objects.equals(move.second(), this.promotionPosition) &&
                        (MoveGenerator.kindOfMove(move.third()) == promotionPiece.first() || // simple promotion
                        MoveGenerator.kindOfMove(move.third()) == promotionPiece.second()) // capture promotion
                )
                // mapping to -> coordinates
                .map(TriTuple::third)
                .toList(); // collection to list
    }

    /**
     * Method to extract what piece to promote to in case of a promotion
     * @param promotionPiece 0: king, 1: bishop, 2: knight, 3: rook
     * @return the move corresponding to the promotion
     */
    static Tuple<Byte, Byte> promotionToByte(int promotionPiece){
        byte promo, promoCapture;
        if(promotionPiece == 0) { // king
            promo = MoveGenerator.KING_PROMOTION;
            promoCapture = MoveGenerator.KING_PROMO_CAPTURE;
        }else if(promotionPiece == 1) {
            promo = MoveGenerator.BISHOP_PROMOTION;
            promoCapture = MoveGenerator.BISHOP_PROMO_CAPTURE;
        }else if(promotionPiece == 2) {
            promo = MoveGenerator.KNIGHT_PROMOTION;
            promoCapture = MoveGenerator.KNIGHT_PROMO_CAPTURE;
        }else if(promotionPiece == 3) {
            promo = MoveGenerator.ROOK_PROMOTION;
            promoCapture = MoveGenerator.ROOK_PROMO_CAPTURE;
        }else{
            promo = MoveGenerator.EMPTY;
            promoCapture = MoveGenerator.EMPTY;
        }
        return new Tuple<>(promo, promoCapture);
    }

    /**
     * Method which tests if move is part of scope, if so yields the encoded move to be used in the state
     * @return the move(s) if possible move
     */
    private List<Integer> getMove(Tuple<Integer, Integer> to){
        return this.moves.stream()
                // linking the scope and moves
                .filter(move -> Objects.equals(move.second(), to) && Objects.equals(move.first(), scope))
                .map(TriTuple::third)
                .toList();
    }

    // Get method for all the pieces
    List<Tuple<Integer, Integer>> getBlackPawns() {
        return getCoordinates(state.blackPawns);
    }

    List<Tuple<Integer, Integer>> getWhitePawns() {
        return getCoordinates(state.whitePawns);
    }

    List<Tuple<Integer, Integer>> getWhiteKing() {
        return getCoordinates(state.whiteKing);
    }

    List<Tuple<Integer, Integer>> getWhiteKnight() {
        return getCoordinates(state.whiteKnight);
    }

    List<Tuple<Integer, Integer>> getWhiteRook() {
        return getCoordinates(state.whiteRook);
    }

    List<Tuple<Integer, Integer>> getWhiteBishop() {
        return getCoordinates(state.whiteBishop);
    }

    /**
     * Uses state to compute all the possible moves, in the form of:
     * <ol>
     *   <li>from: (x, y)</li>
     *   <li>to: (x, y)</li>
     * </ol>
     *  where x, y are the square coordinates
     */
    void updateMoves(){
        this.state.generateMoves();
        // Generating all moves
        this.moves = Arrays.stream(this.state.moves)
                .filter(i -> i != 0)
                .boxed()
                .map(move -> new TriTuple<>(
                        indexToCoordinate(MoveGenerator.from(move)),
                        indexToCoordinate(MoveGenerator.to(move)),
                        move
                    )
                ) // move -> to position
                .toList(); // collect as list
    }

    /**
     * Given bitboards are used we need to map these to the x, y coordinates on the board.
     * This method computes given a bitboard the list of occupied pieces in the form of (x, y) coordinates.
     * @param board occupancy bitboard
     * @return list of coordinates with occupied pieces.
     */
    private static List<Tuple<Integer, Integer>> getCoordinates(long board){
        List<Tuple<Integer, Integer>> coordinates = new ArrayList<>();
        while(board != 0){
            // adding LSB position to the coordinates
            coordinates.add(indexToCoordinate(Long.numberOfTrailingZeros(board)));
            board &= board - 1;
        }
        return coordinates;
    }

    /**
     * Method to compute the (x,y) position given the index of the 1 bit in a 64 bit long.
     * @param position in terms of the board index of the 40 array
     * @return the coordinates in the form of (x, y)
     */
    private static Tuple<Integer, Integer> indexToCoordinate(int position){
        return new Tuple<>(Table.INDEX_COLUMN_MAP[position], Table.INDEX_ROW_MAP[position]);
    }

    /**
     * Method to compute the index given the (x, y) position.
     * @param coordinate in terms of the board (0 <= x < 5, 0 <= y < 8)
     * @return the index of the coordinate
     */
    private static int coordinateToIndex(Tuple<Integer, Integer> coordinate){
        return coordinate.first() + coordinate.second()*Table.COLS;
    }
}
