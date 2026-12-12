package controller;

import java.util.List;

import model.GameRecord;
import model.GameReport;
import model.Move;
import model.RandomForest;

// handles the review of saved and manually entered games
public class ReviewController {

    private final RandomForest forest;

    // connects the review controller to the trained forest
    public ReviewController(RandomForest forest) {
        if (forest == null || !forest.isTrained()) {
            throw new IllegalArgumentException("A trained forest is required.");
        }

        this.forest = forest;
    }

    // reviews a game using the random forest
    public GameReport review(GameRecord game) {
        return GameReport.review(game, forest);
    }

    // reviews the last completed game against the computer
    public GameReport reviewLastGame(GameController controller) {
        GameRecord game = controller.getLastGame();

        if (game == null) {
            throw new IllegalStateException("No completed game to review.");
        }

        return review(game);
    }

    // builds and reviews a game from moves entered by the user
    public GameReport reviewMoves(List<Move> moves) {
        GameRecord game = new GameRecord();

        // adds each move and checks if it is legal
        for (Move move : moves) {
            game.addMove(move);
        }

        return review(game);
    }
}