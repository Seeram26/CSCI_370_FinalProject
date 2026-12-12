import static org.junit.Assert.assertEquals;
import org.junit.Test;

import model.HumanPlayer;
import model.Player;

// unit tests for Player.java
public class PlayerTest {

    // player has the correct name and mark
    @Test
    public void validPlayer() {
        Player p = new HumanPlayer("Human", 'x');

        assertEquals("Human", p.getName());
        assertEquals('x', p.getMark());
    }

    // player cannot use a blank mark
    @Test(expected = IllegalArgumentException.class)
    public void invalidMark() {
        new HumanPlayer("Human", 'b');
    }
}