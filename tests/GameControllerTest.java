import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import controller.GameController;
import model.Board;
import model.Outcome;
import model.Prediction;
import model.RandomForest;

// unit tests for GameController.java
public class GameControllerTest {

    // makes a forest that predicts a draw for every board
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

    // human goes first when playing as x
    @Test
    public void humanStarts() {
        GameController controller = new GameController(testForest());

        controller.startGame('x');

        assertEquals(9, controller.getBoard().emptySquares().size());
        assertEquals('x', controller.getHumanMark());
    }

    // computer goes first when the human plays as o
    @Test
    public void computerStarts() {
        GameController controller = new GameController(testForest());

        controller.startGame('o');

        assertEquals(1, controller.getBoard().count(Board.X));
        assertEquals('o', controller.getHumanMark());
    }

    // computer responds after the human makes a move
    @Test
    public void computerResponds() {
        GameController controller = new GameController(testForest());

        controller.playHumanMove(4);

        assertEquals(Board.X, controller.getBoard().get(4));
        assertEquals(1, controller.getBoard().count(Board.O));
        assertEquals(2, controller.getGameRecord().size());
    }

    // saves the completed game when the human wins
    @Test
    public void savesCompletedGame() {
        GameController controller = new GameController(testForest());

        controller.playHumanMove(4);
        controller.playHumanMove(6);
        controller.playHumanMove(2);

        assertTrue(controller.isGameOver());
        assertEquals(Outcome.XWIN, controller.getOutcome());
        assertNotNull(controller.getLastGame());

        assertEquals(5, controller.getLastGame().size());

        // starting another game keeps the last completed game
        controller.startGame('x');

        assertEquals(5, controller.getLastGame().size());
        assertFalse(controller.isGameOver());
    }

    // human cannot place a mark on an occupied square
    @Test(expected = IllegalStateException.class)
    public void occupiedSquare() {
        GameController controller = new GameController(testForest());

        controller.startGame('o');
        controller.playHumanMove(0);
    }
}