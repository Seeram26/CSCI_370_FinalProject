package model;

// the player controlled by the random forest
public class ComputerPlayer extends Player {

    private final RandomForest forest;

    // makes a computer player using the trained forest
    public ComputerPlayer(String name, char mark, RandomForest forest) {
        super(name, mark);

        if (forest == null) {
            throw new IllegalArgumentException("Random forest is required.");
        }

        this.forest = forest;
    }

    // looks through the empty squares and picks the best move
    public Move chooseMove(Board board) {
        checkTurn(board);

        if (!forest.isTrained()) {
            throw new IllegalStateException("Random forest is not trained.");
        }

        int bestSquare = -1;
        int bestValue = -2;
        double bestConfidence = -1;

        // tries every empty square
        for (int square : board.emptySquares()) {

            // makes a copy with the computer's move placed
            Board next = board.withMove(square, getMark());

            // predicts the outcome of the new board
            Prediction prediction = forest.predict(next);

            // win = 1, draw = 0, loss = -1
            int value = prediction.getOutcome().valueFor(getMark());

            double confidence = prediction.getConfidence();

            // keeps the better outcome or higher confidence if they match
            if (value > bestValue ||
                (value == bestValue && confidence > bestConfidence)) {

                bestSquare = square;
                bestValue = value;
                bestConfidence = confidence;
            }
        }

        return new Move(bestSquare, getMark());
    }
}