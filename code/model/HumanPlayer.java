package model;

// the player controlled by the user
public class HumanPlayer extends Player {

    // makes a human player
    public HumanPlayer(String name, char mark) {
        super(name, mark);
    }

    // checks the square the user picked and returns their move
    public Move chooseMove(Board board, int square) {
        checkTurn(board);

        if (square < 0 || square > 8) {
            throw new IllegalArgumentException("Square must be 0-8.");
        }

        if (!board.isEmpty(square)) {
            throw new IllegalStateException("Square is already taken.");
        }

        return new Move(square, getMark());
    }
}