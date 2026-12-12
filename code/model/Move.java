package model;

import java.io.Serializable;

// one move made during the game
public class Move implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int square;
    private final char mark;

    // makes a move using the square and the player's mark
    public Move(int square, char mark) {
        if (square < 0 || square > 8) {
            throw new IllegalArgumentException("Square must be 0-8.");
        }

        char c = Board.normalize(mark);

        if (c != Board.X && c != Board.O) {
            throw new IllegalArgumentException("Move must be X or O.");
        }

        this.square = square;
        this.mark = c;
    }

    // gets the square the player picked
    public int getSquare() {
        return square;
    }

    // gets the mark that was placed
    public char getMark() {
        return mark;
    }

    // shows the move as text
    @Override
    public String toString() {
        return Character.toUpperCase(mark) + " at square " + square;
    }
}