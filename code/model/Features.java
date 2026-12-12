package model;

// Turns a board into the numbers the decision trees split on
// Features 0-8 are the 9 squares (0 = blank, 1 = X, 2 = O)
// Features 9-13 are the board attributes from Assignment 3 (X count, O count, empty count, X and O winning chances)
// Features 14-17 are extra ones we added to get past 90% (game state, whose turn, X and O fork squares)
public final class Features {
    private Features() {}

    // Where each feature sits in the array
    public static final int NUM_SQUARES = 9;
    public static final int X_COUNT = 9;
    public static final int O_COUNT = 10;
    public static final int EMPTY_COUNT = 11;
    public static final int X_OPPORTUNITIES = 12;
    public static final int O_OPPORTUNITIES = 13;
    public static final int GAME_STATE = 14;
    public static final int SIDE_TO_MOVE = 15;
    public static final int X_FORK_SQUARES = 16;
    public static final int O_FORK_SQUARES = 17;
    public static final int NUM_FEATURES = 18;

    // How many different values each feature can have (the tree makes one branch per value)
    public static final int[] CARDINALITY = {
        3, 3, 3, 3, 3, 3, 3, 3, 3,
        6, 5, 10, 9, 9, 4, 2, 5, 5
    };

    // Names of each feature, in the same order
    public static final String[] NAMES = {
        "top-left", "top-middle", "top-right",
        "middle-left", "center", "middle-right",
        "bottom-left", "bottom-middle", "bottom-right",
        "X count", "O count", "empty count",
        "X opportunities", "O opportunities",
        "game state", "side to move",
        "X fork squares", "O fork squares"
    };

    // What the square values 0, 1, 2 stand for
    public static final String[] SQUARE_VALUES = {"b", "x", "o"};

    // Just the 9 squares (used in the unit tests and our first version)
    public static int[] squaresOnly() {
        int[] f = new int[NUM_SQUARES];

        for (int i = 0; i < NUM_SQUARES; i++) {
            f[i] = i;
        }

        return f;
    }

    // All 18 features
    public static int[] all() {
        int[] f = new int[NUM_FEATURES];

        for (int i = 0; i < NUM_FEATURES; i++) {
            f[i] = i;
        }

        return f;
    }

    // Counts empty squares where the mark would get 2 winning chances at once (a fork)
    static int forkSquares(Board b, char mark) {
        if (b.isGameOver()) return 0;

        int n = 0;

        for (int sq : b.emptySquares()) {
            Board c = b.copy();
            c.set(sq, mark);

            // an immediate win is not a fork
            if (!c.hasLine(mark) &&
                c.winningOpportunities(mark) >= 2) {
                n++;
            }
        }

        return n;
    }

    // Turns one board into its 18 feature numbers
    public static int[] extract(Board b) {

        // makes sure the board is valid
        if (b == null || !b.isLegal()) {
            throw new IllegalArgumentException("Invalid board");
        }

        int[] f = new int[NUM_FEATURES];

        // The 9 squares
        for (int i = 0; i < 9; i++) {
            char c = b.get(i);
            f[i] = c == Board.X ? 1 : c == Board.O ? 2 : 0;
        }

        // Counts and winning chances (capped so they fit their branch count)
        f[X_COUNT] = Math.min(b.count(Board.X), 5);
        f[O_COUNT] = Math.min(b.count(Board.O), 4);
        f[EMPTY_COUNT] = b.count(Board.BLANK);
        f[X_OPPORTUNITIES] = b.winningOpportunities(Board.X);
        f[O_OPPORTUNITIES] = b.winningOpportunities(Board.O);

        // 0 = still going, 1 = X won, 2 = O won, 3 = draw
        Outcome done = b.checkWinner();

        f[GAME_STATE] = done == null ? 0 :
                        done == Outcome.XWIN ? 1 :
                        done == Outcome.OWIN ? 2 : 3;

        // 0 = X's turn, 1 = O's turn
        f[SIDE_TO_MOVE] = b.sideToMove() == Board.X ? 0 : 1;

        // Fork squares, capped at 4
        f[X_FORK_SQUARES] = Math.min(4, forkSquares(b, Board.X));
        f[O_FORK_SQUARES] = Math.min(4, forkSquares(b, Board.O));

        return f;
    }
}