import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import model.Outcome;

// unit tests for Outcome.java (not in assignment 3, just 2 small checks)
public class OutcomeTest {

    // csv labels turn into the right outcome, a bad label gives null
    @Test
    public void fromLabel() {
        assertEquals(Outcome.XWIN, Outcome.fromLabel("xwin"));
        assertEquals(Outcome.OWIN, Outcome.fromLabel("owin"));
        assertEquals(Outcome.DRAW, Outcome.fromLabel("draw"));
        assertEquals(Outcome.XWIN, Outcome.fromLabel("XWIN"));
        assertNull(Outcome.fromLabel("win"));
        assertNull(Outcome.fromLabel(null));
    }

    // win = 1, draw = 0, loss = -1 for the side asking
    @Test
    public void valueFor() {
        assertEquals(1, Outcome.XWIN.valueFor('x'));
        assertEquals(-1, Outcome.XWIN.valueFor('o'));
        assertEquals(1, Outcome.OWIN.valueFor('o'));
        assertEquals(-1, Outcome.OWIN.valueFor('x'));
        assertEquals(0, Outcome.DRAW.valueFor('o'));
        assertEquals(0, Outcome.DRAW.valueFor('x'));
    }
}