package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// keeps track of the board and all the moves made in a game
public class GameRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Board board;
    private final List<Move> moves;

    // starts a new game with an empty board
    public GameRecord() {
        board = new Board();
        moves = new ArrayList<>();
    }

    // adds a move to the game
    public void addMove(Move move) {
        if (board.isGameOver()) {
            throw new IllegalStateException("The game is already over.");
        }

        if (move.getMark() != board.sideToMove()) {
            throw new IllegalStateException("Wrong player's turn.");
        }

        board.place(move.getSquare(), move.getMark());
        moves.add(move);
    }

    // gives back a copy of the current board
    public Board getBoard() {
        return board.copy();
    }

    // gives back all the moves made so far
    public List<Move> getMoves() {
        return new ArrayList<>(moves);
    }

    // gets the number of moves made
    public int size() {
        return moves.size();
    }

    // checks if the game is finished
    public boolean isGameOver() {
        return board.isGameOver();
    }

    // gets the winner or draw, returns null if the game is still going
    public Outcome getOutcome() {
        return board.checkWinner();
    }
}