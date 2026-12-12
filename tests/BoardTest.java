import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import model.Board;
import model.Outcome;

// unit tests for Board.java (UT-11 and UT-12 from assignment 3, plus 3 more)
public class BoardTest {

    // UT-11 (EP): x has the top row so x wins
    @Test
    public void ut11_checkWinnerNormalWin() {
        Board b = Board.of("X X X / O O _ / _ _ _");
        assertEquals(Outcome.XWIN, b.checkWinner());
    }

    // UT-12 (BVA): full board with no three in a row is a draw
    @Test
    public void ut12_checkWinnerFullBoardDraw() {
        Board b = Board.of("X O X / X O O / O X X");
        assertEquals(Outcome.DRAW, b.checkWinner());
    }

    // o has the middle row so o wins
    @Test
    public void checkWinnerOWin() {
        Board b = Board.of("X X _ / O O O / X _ _");
        assertEquals(Outcome.OWIN, b.checkWinner());
    }

    // game still going, so there's no winner yet
    @Test
    public void checkWinnerGameNotOver() {
        Board b = Board.of("X _ _ / _ O _ / _ _ _");
        assertNull(b.checkWinner());
    }

    // both players can't have three in a row, but a normal board is fine
    @Test
    public void illegalBoard() {
        assertNotNull(Board.of("X X X / O O O / _ _ _").illegalReason());
        assertNull(Board.of("X X X / O O _ / _ _ _").illegalReason());
    }
}