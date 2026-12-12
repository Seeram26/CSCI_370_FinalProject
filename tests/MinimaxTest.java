import static org.junit.Assert.assertEquals;

import org.junit.Test;

import model.Board;
import model.Outcome;
import model.Minimax;

// unit tests for Minimax.java
public class MinimaxTest {

    // UT-13: x can win on the next move
    @Test
    public void ut13_immediateXWin() {
        Board b = Board.of("X X _ / O O _ / _ _ _");
        assertEquals(Outcome.XWIN, Minimax.score(b));
    }

    // o can win on the next move
    @Test
    public void immediateOWin() {
        Board b = Board.of("X X _ / O O _ / X _ _");
        assertEquals(Outcome.OWIN, Minimax.score(b));
    }

    // an empty board ends in a draw with perfect play
    @Test
    public void emptyBoardDraw() {
        Board b = new Board();
        assertEquals(Outcome.DRAW, Minimax.score(b));
    }

    // a finished game returns the existing result
    @Test
    public void finishedBoard() {
        Board b = Board.of("X X X / O O _ / _ _ _");
        assertEquals(Outcome.XWIN, Minimax.score(b));
    }

    // an illegal board should be rejected
    @Test(expected = IllegalArgumentException.class)
    public void illegalBoard() {
        Board b = Board.of("X X X / O O O / _ _ _");
        Minimax.score(b);
    }
}