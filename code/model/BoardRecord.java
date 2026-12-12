package model;

import java.io.Serializable;

// one row of the dataset: the 9 squares and the outcome label
public class BoardRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Board board;
    private final Outcome label;
    private final int[] features;   // the numbers the trees split on, worked out once here

    // makes a record from a board and its label
    public BoardRecord(Board board, Outcome label) {

        // makes sure the board and label are valid
        if (board == null || !board.isLegal() || label == null) {
            throw new IllegalArgumentException("Invalid board or label");
        }

        this.board = board.copy();
        this.label = label;
        this.features = Features.extract(this.board);
    }

    // shortcut to make a record from a string like "x,o,b,..."
    public static BoardRecord of(String squares, Outcome label) {
        return new BoardRecord(Board.of(squares), label);
    }

    // gives back a copy so the record can't be changed from outside
    public Board getBoard() {
        return board.copy();
    }

    // the outcome label (xwin, owin or draw)
    public Outcome getLabel() {
        return label;
    }

    // the feature numbers for this board
    public int[] getFeatures() {
        return features.clone();
    }

    // two records are equal if the board and the label match
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BoardRecord)) return false;
        BoardRecord r = (BoardRecord) o;
        return board.equals(r.board) && label == r.label;
    }

    @Override
    public int hashCode() {
        return board.hashCode() * 31 + label.hashCode();
    }

    // "x,o,b,...,xwin" format, same as one line of the csv
    @Override
    public String toString() {
        return board.toCsv() + "," + label.label();
    }
}