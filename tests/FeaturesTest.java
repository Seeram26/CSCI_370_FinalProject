import static org.junit.Assert.*;
import org.junit.Test;

import model.Board;
import model.Features;

// unit tests for Features.java
public class FeaturesTest {

    // checks the numerical representation of the squares
    @Test
    public void squareEncoding() {
        Board b = Board.of("X X _ / O O _ / _ _ _");
        int[] f = Features.extract(b);

        int[] expected = {1, 1, 0, 2, 2, 0, 0, 0, 0};

        for (int i = 0; i < 9; i++) {
            assertEquals(expected[i], f[i]);
        }
    }

    // checks the number of features
    @Test
    public void featureCount() {
        assertEquals(18, Features.extract(new Board()).length);
        assertEquals(9, Features.squaresOnly().length);
        assertEquals(18, Features.all().length);
    }

    // checks the board attributes
    @Test
    public void boardAttributes() {
        Board b = Board.of("X X _ / O O _ / _ _ _");
        int[] f = Features.extract(b);

        assertEquals(2, f[Features.X_COUNT]);
        assertEquals(2, f[Features.O_COUNT]);
        assertEquals(5, f[Features.EMPTY_COUNT]);
        assertEquals(1, f[Features.X_OPPORTUNITIES]);
        assertEquals(1, f[Features.O_OPPORTUNITIES]);
        assertEquals(0, f[Features.SIDE_TO_MOVE]);
    }

    // checks the game state when x wins
    @Test
    public void finishedBoard() {
        Board b = Board.of("X X X / O O _ / _ _ _");

        assertEquals(1, Features.extract(b)[Features.GAME_STATE]);
    }

    // checks the attributes of an empty board
    @Test
    public void emptyBoard() {
        int[] f = Features.extract(new Board());

        assertEquals(0, f[Features.X_COUNT]);
        assertEquals(0, f[Features.O_COUNT]);
        assertEquals(9, f[Features.EMPTY_COUNT]);
        assertEquals(0, f[Features.GAME_STATE]);
    }

    // checks that illegal boards are rejected
    @Test(expected = IllegalArgumentException.class)
    public void illegalBoard() {
        Features.extract(Board.of("X X X / O O O / _ _ _"));
    }
}