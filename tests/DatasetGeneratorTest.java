import static org.junit.Assert.*;

import org.junit.Test;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

import model.BoardRecord;
import model.DatasetGenerator;
import model.Minimax;

// unit tests for the dataset generator
public class DatasetGeneratorTest {

    // checks that all 5478 legal boards are generated
    @Test
    public void totalBoards() {
        assertEquals(5478, DatasetGenerator.generate().size());
    }

    // checks that there are no duplicate boards
    @Test
    public void noDuplicates() {
        List<BoardRecord> records = DatasetGenerator.generate();

        Set<String> keys = new HashSet<>();

        for (BoardRecord r : records) {
            assertTrue(keys.add(r.getBoard().key()));
        }

        assertEquals(5478, keys.size());
    }

    // checks that every generated board is legal
    @Test
    public void legalBoards() {
        for (BoardRecord r : DatasetGenerator.generate()) {
            assertTrue(r.getBoard().isLegal());
        }
    }

    // checks that each board has its minimax label
    @Test
    public void correctLabels() {
        for (BoardRecord r : DatasetGenerator.generate()) {
            assertEquals(
                Minimax.score(r.getBoard()),
                r.getLabel()
            );
        }
    }
}