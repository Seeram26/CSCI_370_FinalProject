package model;

import java.util.ArrayList;
import java.util.List;

// holds the review of all the moves made during a game
public class GameReport {

    private final List<MoveReview> reviews;
    private final Outcome outcome;

    // makes a report with the move reviews and the final result
    private GameReport(List<MoveReview> reviews, Outcome outcome) {
        this.reviews = new ArrayList<>(reviews);
        this.outcome = outcome;
    }

    // goes through the game and reviews every move
    public static GameReport review(GameRecord game, RandomForest forest) {

        if (game == null || forest == null) {
            throw new IllegalArgumentException("Game and random forest are required.");
        }

        if (!forest.isTrained()) {
            throw new IllegalStateException("Random forest is not trained.");
        }

        List<MoveReview> reviews = new ArrayList<>();
        Board board = new Board();
        int moveNumber = 1;

        // replays the game one move at a time
        for (Move move : game.getMoves()) {

            // saves the board and prediction before the move
            Board before = board.copy();
            Prediction beforePrediction = forest.predict(before);

            // finds the best predicted move for this player
            ComputerPlayer advisor = new ComputerPlayer(
                "Advisor", move.getMark(), forest
            );

            Move recommendedMove = advisor.chooseMove(before);

            Board recommendedBoard = before.withMove(
                recommendedMove.getSquare(),
                recommendedMove.getMark()
            );

            Prediction recommendedPrediction = forest.predict(recommendedBoard);

            // places the move the player actually made
            board.place(move.getSquare(), move.getMark());

            Board after = board.copy();
            Prediction afterPrediction = forest.predict(after);

            // saves the feedback for this move
            reviews.add(new MoveReview(
                moveNumber,
                move,
                before,
                after,
                beforePrediction,
                afterPrediction,
                recommendedMove,
                recommendedPrediction
            ));

            moveNumber++;
        }

        return new GameReport(reviews, game.getOutcome());
    }

    // gets all the move reviews
    public List<MoveReview> getReviews() {
        return new ArrayList<>(reviews);
    }

    // gets the number of moves reviewed
    public int size() {
        return reviews.size();
    }

    // gets the actual outcome of the game
    public Outcome getOutcome() {
        return outcome;
    }

    // gets all the moves where the predicted outcome changed
    public List<MoveReview> getTurningPoints() {
        List<MoveReview> result = new ArrayList<>();

        for (MoveReview review : reviews) {
            if (review.isTurningPoint()) {
                result.add(review);
            }
        }

        return result;
    }

    // gets all the moves where a better move was available
    public List<MoveReview> getMissedOpportunities() {
        List<MoveReview> result = new ArrayList<>();

        for (MoveReview review : reviews) {
            if (review.hasMissedOpportunity()) {
                result.add(review);
            }
        }

        return result;
    }
}