import java.util.List;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

import controller.GameController;
import controller.ReviewController;
import model.Board;
import model.GameReport;
import model.Move;
import model.Outcome;
import model.Prediction;
import model.RandomForest;

// unit tests for ReviewController.java
public class ReviewControllerTest {

    // makes a forest with controlled predictions
    private RandomForest testForest() {
        return new RandomForest() {

            @Override
            public boolean isTrained() {
                return true;
            }

            @Override
            public Prediction predict(Board board) {
                return new Prediction(new int[]{0, 0, 10});
            }
        };
    }

    // reviews moves entered by the user
    @Test
    public void manualReview() {
        ReviewController controller =
            new ReviewController(testForest());

        GameReport report = controller.reviewMoves(List.of(
            new Move(0, 'x'),
            new Move(3, 'o'),
            new Move(1, 'x'),
            new Move(4, 'o'),
            new Move(2, 'x')
        ));

        assertEquals(5, report.size());
        assertEquals(Outcome.XWIN, report.getOutcome());
    }

    // manually entered moves must follow the rules
    @Test(expected = IllegalStateException.class)
    public void illegalMoves() {
        ReviewController controller =
            new ReviewController(testForest());

        controller.reviewMoves(List.of(
            new Move(0, 'x'),
            new Move(1, 'x')
        ));
    }

    // reviews the last completed game
    @Test
    public void reviewsLastGame() {
        RandomForest forest = testForest();

        GameController game = new GameController(forest);
        ReviewController review = new ReviewController(forest);

        game.playHumanMove(4);
        game.playHumanMove(6);
        game.playHumanMove(2);

        GameReport report = review.reviewLastGame(game);

        assertEquals(5, report.size());
        assertEquals(Outcome.XWIN, report.getOutcome());
    }

    // there must be a completed game before reviewing it
    @Test(expected = IllegalStateException.class)
    public void noPreviousGame() {
        RandomForest forest = testForest();

        GameController game = new GameController(forest);
        ReviewController review = new ReviewController(forest);

        review.reviewLastGame(game);
    }
}