import java.util.function.Function;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import model.Board;
import model.ComputerPlayer;
import model.Move;
import model.Outcome;
import model.Prediction;
import model.RandomForest;

// unit tests for ComputerPlayer.java
public class ComputerPlayerTest {

    // makes a prediction using a set of votes
    private Prediction votes(int x, int o, int draw) {
        int[] v = new int[Outcome.values().length];

        v[Outcome.XWIN.ordinal()] = x;
        v[Outcome.OWIN.ordinal()] = o;
        v[Outcome.DRAW.ordinal()] = draw;

        return new Prediction(v);
    }

    // makes a test forest with controlled predictions
    private RandomForest testForest(Function<Board, Prediction> predictor) {
        return new RandomForest() {

            @Override
            public boolean isTrained() {
                return true;
            }

            @Override
            public Prediction predict(Board board) {
                return predictor.apply(board);
            }
        };
    }

    // computer prefers a win over a draw or loss
    @Test
    public void choosesWinningMove() {
        RandomForest forest = testForest(b -> {
            if (b.get(4) == Board.X) return votes(9, 1, 0);
            if (b.get(0) == Board.X) return votes(0, 1, 9);

            return votes(0, 9, 1);
        });

        ComputerPlayer p = new ComputerPlayer("Computer", 'x', forest);
        Board b = new Board();

        Move move = p.chooseMove(b);

        assertEquals(4, move.getSquare());
        assertEquals('x', move.getMark());

        // choosing a move should not change the original board
        assertEquals(new Board(), b);
    }

    // computer playing as o prefers an o win
    @Test
    public void choosesWinningMoveAsO() {
        RandomForest forest = testForest(b -> {
            if (b.get(4) == Board.O) return votes(0, 9, 1);

            return votes(9, 0, 1);
        });

        ComputerPlayer p = new ComputerPlayer("Computer", 'o', forest);
        Board b = Board.of("X _ _ / _ _ _ / _ _ _");

        assertEquals(4, p.chooseMove(b).getSquare());
    }

    // picks the higher confidence when the outcomes match
    @Test
    public void higherConfidence() {
        RandomForest forest = testForest(b -> {
            if (b.get(4) == Board.X) return votes(9, 1, 0);

            return votes(6, 2, 2);
        });

        ComputerPlayer p = new ComputerPlayer("Computer", 'x', forest);

        assertEquals(4, p.chooseMove(new Board()).getSquare());
    }

    // computer does not pick an occupied square
    @Test
    public void avoidsOccupiedSquares() {
        RandomForest forest = testForest(b -> votes(0, 0, 10));

        ComputerPlayer p = new ComputerPlayer("Computer", 'x', forest);
        Board b = Board.of("X _ _ / _ O _ / _ _ _");

        Move move = p.chooseMove(b);

        assertTrue(b.isEmpty(move.getSquare()));
        assertEquals(1, move.getSquare());
    }

    // computer cannot play when it is the other player's turn
    @Test(expected = IllegalStateException.class)
    public void wrongTurn() {
        RandomForest forest = testForest(b -> votes(0, 0, 10));

        ComputerPlayer p = new ComputerPlayer("Computer", 'o', forest);

        p.chooseMove(new Board());
    }

    // computer cannot move after the game is over
    @Test(expected = IllegalStateException.class)
    public void finishedGame() {
        RandomForest forest = testForest(b -> votes(10, 0, 0));

        ComputerPlayer p = new ComputerPlayer("Computer", 'o', forest);
        Board b = Board.of("X X X / O O _ / _ _ _");

        p.chooseMove(b);
    }

    // computer cannot use an untrained forest
    @Test(expected = IllegalStateException.class)
    public void untrainedForest() {
        RandomForest forest = new RandomForest();

        ComputerPlayer p = new ComputerPlayer("Computer", 'x', forest);

        p.chooseMove(new Board());
    }
}