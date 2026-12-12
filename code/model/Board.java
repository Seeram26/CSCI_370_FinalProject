
package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// 3 x 3 grid and squares are numbered 0-8, square 4 is the center, each square holds x, o, or blank
public class Board implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final char X = 'x';
    public static final char O = 'o';
    public static final char BLANK = 'b';

    // the 8 lines that win the game
    private static final int[][] LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };

    private final char[] cells = new char[9];

    // makes an empty board
    public Board() {
        Arrays.fill(cells, BLANK);
    }

    // builds a board from 9 characters like "xobbxbbbb" or "x,o,b,..."
    public static Board of(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Board cannot be null");
        }

        String clean = text.replace(",", "").replace(" ", "").replace("/", "").replace("|", "");

        if (clean.length() != 9) {
            throw new IllegalArgumentException("A board needs exactly 9 squares: " + text);
        }

        Board b = new Board();

        for (int i = 0; i < 9; i++) {
            b.set(i, clean.charAt(i));
        }

        return b;
    }

    // turns X, O, _, -, . or b into x, o or b, returns 0 if it's anything else
    public static char normalize(char c) {
        switch (Character.toLowerCase(c)) {
            case 'x': return X;
            case 'o': return O;
            case 'b': case '_': case '-': case '.': return BLANK;
            default: return 0;
        }
    }

    // makes a copy of the board
    public Board copy() {
        Board b = new Board();
        System.arraycopy(cells, 0, b.cells, 0, 9);
        return b;
    }

    // gets what's in a square
    public char get(int square) {
        if (square < 0 || square > 8) {
            throw new IllegalArgumentException("Square must be 0-8");
        }

        return cells[square];
    }

    // gets a copy of all 9 squares
    public char[] getCells() {
        return cells.clone();
    }

    // sets a square directly (used when the user sets up a board)
    public void set(int square, char mark) {
        if (square < 0 || square > 8) {
            throw new IllegalArgumentException("Square must be 0-8");
        }

        char normalized = normalize(mark);

        if (normalized == 0) {
            throw new IllegalArgumentException("Invalid mark: " + mark);
        }

        cells[square] = normalized;
    }

    // true if the square is blank
    public boolean isEmpty(int square) {
        return get(square) == BLANK;
    }

    // places a move, throws an error if the square is taken or the game is over
    public void place(int square, char mark) {
        if (square < 0 || square > 8) {
            throw new IllegalArgumentException("Square must be 0-8");
        }

        char normalized = normalize(mark);

        if (normalized != X && normalized != O) {
            throw new IllegalArgumentException("Mark must be X or O");
        }

        if (!isLegal()) {
            throw new IllegalStateException("Illegal board");
        }

        if (isGameOver()) {
            throw new IllegalStateException("The game is already over.");
        }

        if (!isEmpty(square)) {
            throw new IllegalStateException("Square " + square + " is already taken.");
        }

        if (normalized != sideToMove()) {
            throw new IllegalStateException("Incorrect player's turn");
        }

        cells[square] = normalized;
    }

    // makes a new board with the move placed, this board doesn't change
    public Board withMove(int square, char mark) {
        Board b = copy();
        b.place(square, mark);
        return b;
    }

    // counts how many of a mark are on the board
    public int count(char mark) {
        int n = 0;
        for (char c : cells) {
            if (c == mark) n++;
        }
        return n;
    }

    // list of all the blank squares
    public List<Integer> emptySquares() {
        List<Integer> list = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            if (cells[i] == BLANK) list.add(i);
        }

        return list;
    }

    // true if there are no blank squares left
    public boolean isFull() {
        return count(BLANK) == 0;
    }

    // true if there is three in a row
    public boolean hasLine(char mark) {
        if (mark != X && mark != O) {
            return false;
        }

        for (int[] l : LINES) {
            if (cells[l[0]] == mark && cells[l[1]] == mark && cells[l[2]] == mark) {
                return true;
            }
        }

        return false;
    }

    // checks if there is a winner or draw, returns null if the game is still going
    public Outcome checkWinner() {
        if (hasLine(X)) return Outcome.XWIN;
        if (hasLine(O)) return Outcome.OWIN;
        if (isFull()) return Outcome.DRAW;
        return null;
    }

    // true if someone won or it's a draw
    public boolean isGameOver() {
        return checkWinner() != null;
    }

    // whose turn it is, x goes first so it's x's turn when the counts are equal
    public char sideToMove() {
        return count(X) == count(O) ? X : O;
    }

    // counts lines the mark can finish next move (two of its marks and one blank)
    public int winningOpportunities(char mark) {
        if (mark != X && mark != O) {
            throw new IllegalArgumentException("Mark must be X or O");
        }

        int n = 0;

        for (int[] l : LINES) {
            int mine = 0, blank = 0;

            for (int s : l) {
                if (cells[s] == mark) mine++;
                else if (cells[s] == BLANK) blank++;
            }

            if (mine == 2 && blank == 1) n++;
        }

        return n;
    }

    // checks for legal boards, returns why it's illegal or null if it's fine
    public String illegalReason() {
        for (char c : cells) {
            if (c != X && c != O && c != BLANK) {
                return "Board contains an invalid symbol.";
            }
        }

        int x = count(X), o = count(O);
        boolean xLine = hasLine(X), oLine = hasLine(O);

        if (o > x) return "O has more marks than X, but X always moves first.";

        if (x > o + 1) return "X has " + (x - o) + " more marks than O. Players take turns, so X can be at most one ahead.";

        if (xLine && oLine) return "Both X and O have three in a row. The game stops as soon as one player wins.";

        if (xLine && x != o + 1) return "X has three in a row, so X made the last move and must have one more mark than O.";

        if (oLine && x != o) return "O has three in a row, so O made the last move and must have as many marks as X.";

        return null;
    }

    // true if the board could happen in a real game
    public boolean isLegal() {
        return illegalReason() == null;
    }

    // "x,o,b,..." format used in the csv
    public String toCsv() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 9; i++) {
            if (i > 0) sb.append(',');
            sb.append(cells[i]);
        }

        return sb.toString();
    }

    // short 9 character version of the board, used for hashing and minimax memo
    public String key() {
        return new String(cells);
    }

    // "X X _ / O O _ / _ _ _" format used in the test docs
    public String pretty() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 9; i++) {
            char c = cells[i] == BLANK ? '_' : Character.toUpperCase(cells[i]);
            sb.append(c);

            if (i % 3 != 2) sb.append(' ');
            else if (i != 8) sb.append(" / ");
        }

        return sb.toString();
    }

    // two boards are equal if all 9 squares match
    @Override
    public boolean equals(Object other) {
        return other instanceof Board && Arrays.equals(cells, ((Board) other).cells);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(cells);
    }

    @Override
    public String toString() {
        return pretty();
    }
}
