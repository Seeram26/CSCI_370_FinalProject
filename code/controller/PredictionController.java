package controller;

import model.Board;
import model.ComputerPlayer;
import model.HumanPlayer;
import model.Move;
import model.Prediction;
import model.RandomForest;

// handles board predictions and move recommendations
public class PredictionController {

    private final RandomForest forest;

    // connects the controller to the trained forest
    public PredictionController(RandomForest forest) {
        if (forest == null || !forest.isTrained()) {
            throw new IllegalArgumentException("A trained forest is required.");
        }

        this.forest = forest;
    }

    // checks if the board is legal and predicts its outcome
    public Prediction predict(Board board) {
        if (!board.isLegal()) {
            throw new IllegalArgumentException(board.illegalReason());
        }

        return forest.predict(board);
    }

    // recommends a move for the selected player
    public Move recommendMove(Board board, char side) {
        ComputerPlayer advisor = new ComputerPlayer(
            "Advisor", side, forest
        );

        return advisor.chooseMove(board);
    }

    // predicts what would happen if the user made a move
    public Prediction tryMove(Board board, int square, char side) {
        HumanPlayer player = new HumanPlayer("Human", side);

        Move move = player.chooseMove(board, square);

        Board next = board.withMove(
            move.getSquare(), move.getMark()
        );

        return predict(next);
    }
}