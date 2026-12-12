
package model;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;

// trains and evaluates the random forest using the full dataset
public class TrainAndEvaluate {

    public static void main(String[] args) throws Exception {

        // loads the dataset
        Dataset dataset = Dataset.load(
            Path.of("data", "tictactoe.csv")
        );

        System.out.println("Total records: " + dataset.size());

        // splits the dataset using an 80/20 split and seed 42
        dataset.split(0.20, 42);

        List<BoardRecord> training = dataset.getTraining();
        List<BoardRecord> testing = dataset.getTesting();

        System.out.println("Training records: " + training.size());
        System.out.println("Testing records: " + testing.size());

        // makes sure the split has the expected size
        if (training.size() != 4382 || testing.size() != 1096) {
            throw new IllegalStateException("Incorrect dataset split");
        }

        // checks that the training and testing boards do not overlap
        Set<String> trainingBoards = new HashSet<>();

        for (BoardRecord r : training) {
            trainingBoards.add(r.getBoard().key());
        }

        for (BoardRecord r : testing) {
            if (trainingBoards.contains(r.getBoard().key())) {
                throw new IllegalStateException(
                    "Training and testing datasets overlap"
                );
            }
        }

        System.out.println("Dataset overlap: none");

        System.out.println("Training labels: " +
            Dataset.labelCounts(training));

        System.out.println("Testing labels: " +
            Dataset.labelCounts(testing));

        // creates the random forest with 101 trees
        RandomForest forest = new RandomForest(
            101, 3, Features.all(), 42
        );

        System.out.println("\nTraining random forest...");

        long start = System.nanoTime();

        forest.train(training);

        double trainingTime = (System.nanoTime() - start) / 1e9;

        System.out.println("Trees trained: " + forest.getTreeCount());

        System.out.printf(
            "Training time: %.4f seconds%n", trainingTime
        );

        // evaluates the model on the testing dataset
        Metrics metrics = Metrics.evaluate(forest, testing);

        System.out.println("\n--- testing results ---");
        System.out.println(metrics);

        // calculates the majority class baseline
        int majorityCount = Collections.max(
            Dataset.labelCounts(testing).values()
        );

        double baseline = (double) majorityCount / testing.size();

        System.out.printf(
            "Majority class baseline: %.2f%%%n", baseline * 100
        );

        // evaluates only the unfinished boards
        List<BoardRecord> unfinished = testing.stream()
            .filter(r -> !r.getBoard().isGameOver())
            .toList();

        Metrics unfinishedMetrics =
            Metrics.evaluate(forest, unfinished);

        System.out.println("\n--- unfinished board results ---");
        System.out.println("Boards tested: " + unfinished.size());
        System.out.println(unfinishedMetrics);

        // saves the trained random forest
        Path modelPath = Path.of("models", "forest.ser");

        forest.save(modelPath);

        double modelSize = Files.size(modelPath) / 1_000_000.0;

        System.out.println("Model saved to: " + modelPath);

        System.out.printf(
            "Model size: %.4f MB%n", modelSize
        );

        // checks the accuracy requirements from assignment 3
        System.out.println("\n--- acceptance results ---");

        System.out.println("AT-04 Overall accuracy: " +
            (metrics.accuracy() >= 0.90 ? "PASS" : "FAIL"));

        System.out.println("AT-05 Better than guessing: " +
            (metrics.accuracy() > baseline ? "PASS" : "FAIL"));

        System.out.println("AT-06 Unfinished board accuracy: " +
            (unfinishedMetrics.accuracy() >= 0.90 ? "PASS" : "FAIL"));
    }
}
