
import static org.junit.Assert.*;

import org.junit.Test;

import java.util.List;
import java.util.Arrays;
import java.nio.file.Files;
import java.nio.file.Path;

import model.Board;
import model.BoardRecord;
import model.Features;
import model.Outcome;
import model.Prediction;
import model.RandomForest;

// unit tests for RandomForest.java
public class RandomForestTest {

    // toy set A from assignment 3
    private List<BoardRecord> toyA() {
        return List.of(
            BoardRecord.of("x,o,b,b,x,b,b,b,b", Outcome.XWIN),
            BoardRecord.of("b,b,o,b,x,b,x,b,b", Outcome.XWIN),
            BoardRecord.of("x,b,b,b,o,b,b,b,b", Outcome.OWIN),
            BoardRecord.of("b,x,b,b,o,b,b,b,x", Outcome.OWIN),
            BoardRecord.of("o,b,x,b,b,b,b,b,b", Outcome.DRAW),
            BoardRecord.of("b,b,b,x,b,o,b,b,b", Outcome.DRAW)
        );
    }

    // UT-09 (EP): trains 5 trees and checks the votes
    @Test
    public void ut09_normalTraining() {
        RandomForest forest = new RandomForest(
            5, 3, Features.squaresOnly(), 42
        );

        forest.train(toyA());

        Board b = Board.of("_ _ _ / _ X _ / _ _ _");

        Prediction p = forest.predict(b);

        assertEquals(5, forest.getTreeCount());
        assertEquals(5, Arrays.stream(p.getVotes()).sum());

        int max = Arrays.stream(p.getVotes()).max().getAsInt();

        assertEquals(max, p.getVotes(p.getOutcome()));
        assertEquals(max / 5.0, p.getConfidence(), 0.0001);
    }

    // UT-10 (BVA): trains on only one record
    @Test
    public void ut10_singleRecord() {
        BoardRecord record = BoardRecord.of(
            "x,x,x,o,o,b,b,b,b", Outcome.XWIN
        );

        RandomForest forest = new RandomForest(
            5, 3, Features.squaresOnly(), 42
        );

        forest.train(List.of(record));

        Prediction p = forest.predict(record.getBoard());

        assertEquals(Outcome.XWIN, p.getOutcome());
        assertEquals(5, p.getVotes(Outcome.XWIN));
        assertEquals(1.0, p.getConfidence(), 0.0001);
    }

    // checks that the default forest builds 101 trees
    @Test
    public void defaultForest() {
        RandomForest forest = new RandomForest();

        forest.train(toyA());

        assertEquals(101, forest.getTreeCount());

        Prediction p = forest.predict(new Board());

        assertEquals(101, Arrays.stream(p.getVotes()).sum());
    }

    // checks that using the same seed gives the same predictions
    @Test
    public void reproducibleTraining() {
        RandomForest f1 = new RandomForest();
        RandomForest f2 = new RandomForest();

        f1.train(toyA());
        f2.train(toyA());

        Board b = new Board();

        assertArrayEquals(
            f1.predict(b).getVotes(),
            f2.predict(b).getVotes()
        );
    }

    // checks that a saved model gives the same result when loaded
    @Test
    public void saveAndLoad() throws Exception {
        RandomForest forest = new RandomForest();

        forest.train(toyA());

        Path path = Files.createTempFile("forest-test", ".ser");

        try {
            forest.save(path);

            RandomForest loaded = RandomForest.load(path);

            assertEquals(101, loaded.getTreeCount());

            assertArrayEquals(
                forest.predict(new Board()).getVotes(),
                loaded.predict(new Board()).getVotes()
            );

        } finally {
            Files.deleteIfExists(path);
        }
    }

    // checks that prediction before training is rejected
    @Test(expected = IllegalStateException.class)
    public void untrainedForest() {
        RandomForest forest = new RandomForest();

        forest.predict(new Board());
    }

    // checks that training on an empty dataset is rejected
    @Test(expected = IllegalArgumentException.class)
    public void emptyDataset() {
        RandomForest forest = new RandomForest();

        forest.train(List.of());
    }
}

