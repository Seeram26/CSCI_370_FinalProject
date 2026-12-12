
import static org.junit.Assert.*;

import org.junit.Test;

import model.Prediction;
import model.Outcome;

// unit tests for Prediction.java
public class PredictionTest {

    // checks that the outcome with the most votes wins
    @Test
    public void majorityVote() {
        Prediction p = new Prediction(new int[]{80, 9, 12});

        assertEquals(Outcome.XWIN, p.getOutcome());
        assertEquals(80, p.getVotes(Outcome.XWIN));
    }

    // checks the confidence calculation
    @Test
    public void confidence() {
        Prediction p = new Prediction(new int[]{80, 9, 12});

        assertEquals(80.0 / 101.0, p.getConfidence(), 0.0001);
    }

    // checks unanimous voting
    @Test
    public void unanimousVote() {
        Prediction p = new Prediction(new int[]{0, 101, 0});

        assertEquals(Outcome.OWIN, p.getOutcome());
        assertEquals(1.0, p.getConfidence(), 0.0001);
    }

    // checks that the votes cannot be changed from outside
    @Test
    public void voteCopy() {
        Prediction p = new Prediction(new int[]{80, 9, 12});

        int[] votes = p.getVotes();
        votes[0] = 0;

        assertEquals(80, p.getVotes(Outcome.XWIN));
    }

    // checks if a prediction gets better, worse or stays the same
    @Test
    public void comparePredictions() {
        Prediction win = new Prediction(new int[]{101, 0, 0});
        Prediction draw = new Prediction(new int[]{0, 0, 101});

        assertEquals("better", win.compareTo(draw, 'x'));
        assertEquals("worse", win.compareTo(draw, 'o'));
        assertEquals("same", draw.compareTo(draw, 'x'));
    }

    // checks that a prediction without votes is rejected
    @Test(expected = IllegalArgumentException.class)
    public void noVotes() {
        new Prediction(new int[]{0, 0, 0});
    }
}
