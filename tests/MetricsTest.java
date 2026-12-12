
import static org.junit.Assert.*;

import org.junit.Test;
import java.util.List;

import model.Metrics;
import model.Outcome;

// unit tests for Metrics.java (UT-15 and UT-16 from assignment 3)
public class MetricsTest {

    // UT-15 (EP): one incorrect prediction out of 5
    @Test
    public void ut15_accuracyAndMatrix() {
        List<Outcome> actual = List.of(
            Outcome.XWIN,
            Outcome.OWIN,
            Outcome.DRAW,
            Outcome.XWIN,
            Outcome.OWIN
        );

        List<Outcome> predicted = List.of(
            Outcome.XWIN,
            Outcome.OWIN,
            Outcome.DRAW,
            Outcome.OWIN,
            Outcome.OWIN
        );

        Metrics m = new Metrics(actual, predicted);

        assertEquals(0.80, m.accuracy(), 0.0001);

        int[][] matrix = m.getConfusionMatrix();

        assertArrayEquals(new int[]{1, 1, 0}, matrix[0]);
        assertArrayEquals(new int[]{0, 2, 0}, matrix[1]);
        assertArrayEquals(new int[]{0, 0, 1}, matrix[2]);
    }

    // UT-16 (BVA): all predictions are correct
    @Test
    public void ut16_perfectAccuracy() {
        List<Outcome> actual = List.of(
            Outcome.XWIN,
            Outcome.OWIN,
            Outcome.DRAW
        );

        Metrics m = new Metrics(actual, actual);

        assertEquals(1.0, m.accuracy(), 0.0001);
        assertEquals(1.0, m.macroPrecision(), 0.0001);
        assertEquals(1.0, m.macroRecall(), 0.0001);
        assertEquals(1.0, m.macroF1(), 0.0001);
    }

    // checks precision, recall and f1 for xwin
    @Test
    public void precisionRecallF1() {
        Metrics m = new Metrics(
            List.of(Outcome.XWIN, Outcome.XWIN, Outcome.OWIN),
            List.of(Outcome.XWIN, Outcome.OWIN, Outcome.OWIN)
        );

        assertEquals(1.0,
            m.precision(Outcome.XWIN), 0.0001);

        assertEquals(0.5,
            m.recall(Outcome.XWIN), 0.0001);

        assertEquals(2.0 / 3.0,
            m.f1(Outcome.XWIN), 0.0001);
    }

    // checks that missing outcomes do not cause division by zero
    @Test
    public void missingOutcome() {
        Metrics m = new Metrics(
            List.of(Outcome.XWIN),
            List.of(Outcome.XWIN)
        );

        assertEquals(0.0,
            m.precision(Outcome.DRAW), 0.0001);

        assertEquals(0.0,
            m.recall(Outcome.DRAW), 0.0001);

        assertEquals(0.0,
            m.f1(Outcome.DRAW), 0.0001);
    }
}
