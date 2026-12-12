import static org.junit.Assert.assertEquals;
import org.junit.Test;

import model.Board;
import model.HumanPlayer;
import model.Move;

// unit tests for HumanPlayer.java
public class HumanPlayerTest {

    // human picks an empty square
    @Test
    public void validMove() {
        HumanPlayer p = new HumanPlayer("Human", 'x');
        Board b = new Board();

        Move m = p.chooseMove(b, 4);

        assertEquals(4, m.getSquare());
        assertEquals('x', m.getMark());
    }

    // human tries to pick an occupied square
    @Test(expected = IllegalStateException.class)
    public void occupiedSquare() {
        HumanPlayer p = new HumanPlayer("Human", 'o');
        Board b = Board.of("_ _ _ / _ X _ / _ _ _");

        p.chooseMove(b, 4);
    }

    // o cannot make the first move
    @Test(expected = IllegalStateException.class)
    public void wrongTurn() {
        HumanPlayer p = new HumanPlayer("Human", 'o');

        p.chooseMove(new Board(), 4);
    }
}