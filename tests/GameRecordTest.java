import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import model.GameRecord;
import model.Move;
import model.Outcome;

// unit tests for GameRecord.java
public class GameRecordTest {

    // new game has no moves
    @Test
    public void emptyGame() {
        GameRecord game = new GameRecord();

        assertEquals(0, game.size());
        assertFalse(game.isGameOver());
        assertNull(game.getOutcome());
    }

    // moves are saved in the correct order
    @Test
    public void recordMoves() {
        GameRecord game = new GameRecord();

        game.addMove(new Move(4, 'x'));
        game.addMove(new Move(0, 'o'));

        assertEquals(2, game.size());
        assertEquals(4, game.getMoves().get(0).getSquare());
        assertEquals('o', game.getBoard().get(0));
    }

    // x wins after five moves
    @Test
    public void winningGame() {
        GameRecord game = new GameRecord();

        game.addMove(new Move(0, 'x'));
        game.addMove(new Move(3, 'o'));
        game.addMove(new Move(1, 'x'));
        game.addMove(new Move(4, 'o'));
        game.addMove(new Move(2, 'x'));

        assertTrue(game.isGameOver());
        assertEquals(Outcome.XWIN, game.getOutcome());
    }

    // player cannot move twice in a row
    @Test(expected = IllegalStateException.class)
    public void wrongTurn() {
        GameRecord game = new GameRecord();

        game.addMove(new Move(0, 'x'));
        game.addMove(new Move(1, 'x'));
    }
}