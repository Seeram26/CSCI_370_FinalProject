
package model;

import java.util.Locale;

// the 3 possible results of a board with best play: x wins, o wins, or draw
public enum Outcome {
    XWIN("xwin", "X wins"),
    OWIN("owin", "O wins"),
    DRAW("draw", "Draw");

    private final String label;
    private final String display;

    Outcome(String label, String display) {
        this.label = label;
        this.display = display;
    }
    // the label used in the csv (xwin, owin, draw)
    public String label() {
        return label;
    }
    // the nicer name shown in the gui
    public String display() {
        return display;
    }

    // turns a csv label into an outcome, returns null if it's not a real label
    public static Outcome fromLabel(String text) {
        if (text == null) return null;

        String t = text.trim().toLowerCase(Locale.ROOT);

        for (Outcome o : values()) {
            if (o.label.equals(t)) return o;
        }

        return null;
    }
    // the outcome where this mark wins
    public static Outcome winFor(char mark) {
        char c = Character.toLowerCase(mark);

        if (c == 'x') return XWIN;
        if (c == 'o') return OWIN;

        throw new IllegalArgumentException("Mark must be X or O");
    }
    // how good this outcome is for a side: 1 = win, 0 = draw, -1 = loss
    // used to compare predictions from the user's side
    public int valueFor(char side) {
        Outcome win = winFor(side);

        if (this == DRAW) return 0;

        return this == win ? 1 : -1;
    }
    @Override
    public String toString() {
        return label;
    }
}
