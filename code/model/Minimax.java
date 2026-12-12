package model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// figures out the result of a board if both players play perfectly
// only used to make the labels for the dataset, the app's predictions come from the random forest
public final class Minimax {
    // remembers boards we already solved so we don't redo them
    private static final Map<String, Outcome> MEMO = new ConcurrentHashMap<>();

    private Minimax() {}

    // returns the best play result of the board (x wins, o wins or draw)
    public static Outcome score(Board board) {

        // makes sure the board is legal before solving it
        if (board == null || !board.isLegal()) {
            throw new IllegalArgumentException("Invalid board");
        }

        // game already over, just return the result
        Outcome done = board.checkWinner();
        if (done != null) return done;

        // already solved this board before
        String key = board.key();
        Outcome cached = MEMO.get(key);
        if (cached != null) return cached;

        // try every empty square and keep the best result for whoever's turn it is
        char me = board.sideToMove();
        Outcome best = null;

        for (int sq : board.emptySquares()) {
            Outcome r = score(board.withMove(sq, me));

            if (best == null || r.valueFor(me) > best.valueFor(me))
                best = r;

            if (best.valueFor(me) == 1) break;   // found a win, no need to keep looking
        }

        MEMO.put(key, best);
        return best;
    }
}