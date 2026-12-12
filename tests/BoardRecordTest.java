import static org.junit.Assert.*;
import org.junit.Test;

import model.Board;
import model.BoardRecord;
import model.Outcome;

// unit tests for BoardRecord.java
public class BoardRecordTest {

    // checks that the board and label are stored correctly
    @Test
    public void createRecord() {
        Board b = Board.of("X X _ / O O _ / _ _ _");
        BoardRecord r = new BoardRecord(b, Outcome.XWIN);

        assertEquals(b, r.getBoard());
        assertEquals(Outcome.XWIN, r.getLabel());
    }

    // checks that changing the original board does not change the record
    @Test
    public void boardCopy() {
        Board b = new Board();
        BoardRecord r = new BoardRecord(b, Outcome.DRAW);

        b.set(0, Board.X);

        assertEquals(Board.BLANK, r.getBoard().get(0));
    }

    // checks that the returned board cannot change the record
    @Test
    public void returnedBoardCopy() {
        BoardRecord r = new BoardRecord(new Board(), Outcome.DRAW);

        r.getBoard().set(0, Board.X);

        assertEquals(Board.BLANK, r.getBoard().get(0));
    }

    // checks that the features cannot be changed from outside
    @Test
    public void featureCopy() {
        BoardRecord r = new BoardRecord(new Board(), Outcome.DRAW);

        int[] f = r.getFeatures();
        f[0] = 2;

        assertEquals(0, r.getFeatures()[0]);
    }

    // checks the csv representation
    @Test
    public void csvFormat() {
        BoardRecord r = BoardRecord.of(
            "X X _ / O O _ / _ _ _", Outcome.XWIN
        );

        assertEquals("x,x,b,o,o,b,b,b,b,xwin", r.toString());
    }

    // checks that a missing label is rejected
    @Test(expected = IllegalArgumentException.class)
    public void invalidLabel() {
        new BoardRecord(new Board(), null);
    }
}