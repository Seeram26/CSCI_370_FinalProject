import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import model.Board;
import model.Move;
import model.MoveReview;
import model.Prediction;

// unit tests for MoveReview.java
public class MoveReviewTest {

    // makes a review of a move played by x
    private MoveReview makeReview(Prediction before, Prediction after,
                                  Prediction recommended) {

        Board board = new Board();
        Move move = new Move(0, 'x');

        return new MoveReview(
            1,
            move,
            board,
            board.withMove(0, 'x'),
            before,
            after,
            new Move(4, 'x'),
            recommended
        );
    }

    // predicted outcome changes from draw to win
    @Test
    public void betterMove() {
        MoveReview review = makeReview(
            new Prediction(new int[]{1, 1, 8}),
            new Prediction(new int[]{8, 1, 1}),
            new Prediction(new int[]{9, 0, 1})
        );

        assertEquals("better", review.getChange());
        assertTrue(review.isTurningPoint());
        assertFalse(review.hasMissedOpportunity());
    }

    // predicted outcome changes from draw to loss
    @Test
    public void worseMove() {
        MoveReview review = makeReview(
            new Prediction(new int[]{1, 1, 8}),
            new Prediction(new int[]{1, 8, 1}),
            new Prediction(new int[]{8, 1, 1})
        );

        assertEquals("worse", review.getChange());
        assertTrue(review.isTurningPoint());
        assertTrue(review.hasMissedOpportunity());
    }

    // outcome stays the same even if confidence changes
    @Test
    public void sameOutcome() {
        MoveReview review = makeReview(
            new Prediction(new int[]{1, 1, 8}),
            new Prediction(new int[]{2, 2, 6}),
            new Prediction(new int[]{1, 1, 8})
        );

        assertEquals("same", review.getChange());
        assertFalse(review.isTurningPoint());
        assertFalse(review.hasMissedOpportunity());
    }

    // checks that the board stored in the review cannot be changed from outside
    @Test
    public void boardCopy() {
        MoveReview review = makeReview(
            new Prediction(new int[]{1, 1, 8}),
            new Prediction(new int[]{8, 1, 1}),
            new Prediction(new int[]{8, 1, 1})
        );

        Board board = review.getBefore();
        board.place(4, 'x');

        assertTrue(review.getBefore().isEmpty(4));
    }
}