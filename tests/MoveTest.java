import static org.junit.Assert.assertEquals;
import org.junit.Test;

import model.Move;

// unit tests for Move.java
public class MoveTest {

    // makes a normal move
    @Test
    public void validMove() {
        Move m = new Move(4, 'x');

        assertEquals(4, m.getSquare());
        assertEquals('x', m.getMark());
    }

    // first square is a valid boundary
    @Test
    public void firstSquare() {
        assertEquals(0, new Move(0, 'x').getSquare());
    }

    // last square is a valid boundary
    @Test
    public void lastSquare() {
        assertEquals(8, new Move(8, 'o').getSquare());
    }

    // square 9 is outside the board
    @Test(expected = IllegalArgumentException.class)
    public void invalidSquare() {
        new Move(9, 'x');
    }
}