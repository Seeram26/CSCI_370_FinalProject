import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import controller.PredictionController;
import model.Board;
import model.Move;
import model.Outcome;
import model.Prediction;
import model.RandomForest;

// unit tests for PredictionController.java
public class PredictionControllerTest {

    // makes a forest with controlled predictions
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

                return new Prediction(new int[]{0, 0, 10});
            }
        };
    }

    // predicts the outcome of a legal board
    @Test
    public void predictBoard() {
        PredictionController controller =
            new PredictionController(testForest());

        Prediction prediction = controller.predict(new Board());

        assertEquals(Outcome.DRAW, prediction.getOutcome());
    }

    // recommends the move with the better predicted outcome
    @Test
    public void recommendMove() {
        PredictionController controller =
            new PredictionController(testForest());

        Move move = controller.recommendMove(new Board(), 'x');

        assertEquals(4, move.getSquare());
    }

    // trying a move does not change the original board
    @Test
    public void tryMove() {
        PredictionController controller =
            new PredictionController(testForest());

        Board board = new Board();

        Prediction result = controller.tryMove(board, 4, 'x');

        assertEquals(Outcome.XWIN, result.getOutcome());
        assertTrue(board.isEmpty(4));
    }

    // illegal boards cannot be predicted
    @Test(expected = IllegalArgumentException.class)
    public void illegalBoard() {
        PredictionController controller =
            new PredictionController(testForest());

        controller.predict(Board.of("O _ _ / _ _ _ / _ _ _"));
    }

    // user cannot try a move for the wrong side
    @Test(expected = IllegalStateException.class)
    public void wrongTurn() {
        PredictionController controller =
            new PredictionController(testForest());

        controller.tryMove(new Board(), 4, 'o');
    }
}