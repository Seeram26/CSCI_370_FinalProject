package model;

// parent class for the human and computer players
public abstract class Player {

    private final String name;
    private final char mark;

    // makes a player with a name and either x or o
    protected Player(String name, char mark) {
        char c = Board.normalize(mark);

        if (c != Board.X && c != Board.O) {
            throw new IllegalArgumentException("Player must be X or O.");
        }

        this.name = name;
        this.mark = c;
    }

    // gets the player's name
    public String getName() {
        return name;
    }

    // gets the player's mark
    public char getMark() {
        return mark;
    }

    // checks if the player can make a move
    protected void checkTurn(Board board) {
        if (!board.isLegal()) {
            throw new IllegalArgumentException("Board is illegal.");
        }

        if (board.isGameOver()) {
            throw new IllegalStateException("The game is already over.");
        }

        if (board.sideToMove() != mark) {
            throw new IllegalStateException("It is not this player's turn.");
        }
    }
}