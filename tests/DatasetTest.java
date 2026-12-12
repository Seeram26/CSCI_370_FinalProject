import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;
import java.util.Random;

import model.BoardRecord;
import model.Dataset;
import model.Outcome;

// unit tests for Dataset.java (UT-07 and UT-08 from assignment 3)
public class DatasetTest {

    // UT-07 (EP): bootstrap sample from 4 different records
    @Test
    public void ut07_bootstrapNormalSample() {
        List<BoardRecord> records = List.of(
            BoardRecord.of("x,o,b,b,x,b,b,b,b", Outcome.XWIN),
            BoardRecord.of("x,b,b,b,o,b,b,b,b", Outcome.OWIN),
            BoardRecord.of("o,b,x,b,b,b,b,b,b", Outcome.DRAW),
            BoardRecord.of("b,b,b,x,b,o,b,b,b", Outcome.DRAW)
        );

        List<BoardRecord> sample =
            Dataset.bootstrapSample(records, new Random(42));

        assertEquals(4, sample.size());

        // checks that each sampled record came from the original dataset
        for (BoardRecord record : sample) {
            assertTrue(records.contains(record));
        }
    }

    // UT-08 (BVA): bootstrap sample from a single record
    @Test
    public void ut08_bootstrapSingleRecord() {
        BoardRecord record = BoardRecord.of(
            "x,x,x,o,o,b,b,b,b", Outcome.XWIN
        );

        List<BoardRecord> records = List.of(record);

        List<BoardRecord> sample =
            Dataset.bootstrapSample(records, new Random(42));

        assertEquals(1, sample.size());
        assertEquals(record, sample.get(0));
    }
}