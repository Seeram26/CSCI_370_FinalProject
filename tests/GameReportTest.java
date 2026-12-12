import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import model.Board;
import model.GameRecord;
import model.GameReport;
import model.Move;
import model.MoveReview;
import model.Outcome;
import model.Prediction;
import model.RandomForest;

// unit tests for GameReport.java
public class GameReportTest {

    // makes a test forest with controlled predictions
    private RandomForest testForest() {
        return new RandomForest() {

            @Override
            public boolean isTrained() {
                return true;
            }

            @Override
            public Prediction predict(Board board) {

                if (board.get(4) == Board.X) {
                    return new Prediction(new int[]{9, 0, 1});
                }

                if (board.get(0) == Board.X) {
                    return new Prediction(new int[]{0, 9, 1});
                }

                return new Prediction(new int[]{0, 0, 10});
            }
        };
    }

    // an empty game has no moves to review
    @Test
    public void emptyGame() {
        GameReport report = GameReport.review(
            new GameRecord(), testForest()
        );

        assertEquals(0, report.size());
        assertTrue(report.getTurningPoints().isEmpty());
    }

    // checks that the report reviews every move in order
    @Test
    public void reviewsAllMoves() {
        GameRecord game = new GameRecord();

        game.addMove(new Move(0, 'x'));
        game.addMove(new Move(4, 'o'));
        game.addMove(new Move(1, 'x'));

        GameReport report = GameReport.review(game, testForest());

        assertEquals(3, report.size());
        assertEquals(1, report.getReviews().get(0).getMoveNumber());
        assertEquals(3, report.getReviews().get(2).getMoveNumber());
    }

    // finds a move that made the predicted outcome worse
    @Test
    public void missedOpportunity() {
        GameRecord game = new GameRecord();
        game.addMove(new Move(0, 'x'));

        GameReport report = GameReport.review(game, testForest());
        MoveReview review = report.getReviews().get(0);

        assertEquals("worse", review.getChange());
        assertEquals(0, review.getMove().getSquare());
        assertEquals(4, review.getRecommendedMove().getSquare());

        assertEquals(1, report.getMissedOpportunities().size());
        assertEquals(1, report.getTurningPoints().size());
    }

    // the report contains the actual result of a finished game
    @Test
    public void finishedGame() {
        GameRecord game = new GameRecord();

        game.addMove(new Move(0, 'x'));
        game.addMove(new Move(3, 'o'));
        game.addMove(new Move(1, 'x'));
        game.addMove(new Move(4, 'o'));
        game.addMove(new Move(2, 'x'));

        GameReport report = GameReport.review(game, testForest());

        assertEquals(5, report.size());
        assertEquals(Outcome.XWIN, report.getOutcome());
    }

    // the report cannot use an untrained forest
    @Test(expected = IllegalStateException.class)
    public void untrainedForest() {
        GameReport.review(new GameRecord(), new RandomForest());
    }
}