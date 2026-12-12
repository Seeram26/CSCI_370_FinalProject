
package model;

import java.io.Serializable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// builds multiple decision trees and combines their predictions
public class RandomForest implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int DEFAULT_TREES = 101;
    public static final int DEFAULT_MTRY = 3;
    public static final long DEFAULT_SEED = 42;

    private final int numTrees;
    private final int mtry;
    private final long seed;
    private final int[] features;

    private List<DecisionTree> trees = new ArrayList<>();

    // makes a forest with the default settings
    public RandomForest() {
        this(DEFAULT_TREES, DEFAULT_MTRY,
             Features.all(), DEFAULT_SEED);
    }

    // makes a forest with custom settings for testing
    public RandomForest(int numTrees, int mtry,
                        int[] features, long seed) {

        if (numTrees < 1 || mtry < 1 ||
            features == null || features.length == 0) {
            throw new IllegalArgumentException("Invalid forest settings");
        }

        this.numTrees = numTrees;
        this.mtry = mtry;
        this.features = features.clone();
        this.seed = seed;
    }

    // trains the forest using bootstrap samples
    public void train(List<BoardRecord> records) {

        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("Training data is empty");
        }

        Random random = new Random(seed);

        List<DecisionTree> trainedTrees = new ArrayList<>();

        // builds each tree from its own bootstrap sample
        for (int i = 0; i < numTrees; i++) {

            List<BoardRecord> sample =
                Dataset.bootstrapSample(records, random);

            DecisionTree tree = new DecisionTree();

            tree.train(sample, features, mtry, random);

            trainedTrees.add(tree);
        }

        // replaces the forest only after all trees have been trained
        trees = trainedTrees;
    }

    // gets one vote from each tree and returns the final prediction
    public Prediction predict(Board board) {

        if (!isTrained()) {
            throw new IllegalStateException("Forest has not been trained");
        }

        int[] votes = new int[Outcome.values().length];

        int[] boardFeatures = Features.extract(board);

        for (DecisionTree tree : trees) {

            Outcome result =
                tree.getRoot().classify(boardFeatures);

            votes[result.ordinal()]++;
        }

        return new Prediction(votes);
    }

    // checks if the forest has been trained
    public boolean isTrained() {
        return !trees.isEmpty();
    }

    // gets the number of trained trees
    public int getTreeCount() {
        return trees.size();
    }

    // gets the configured number of trees
    public int getNumTrees() {
        return numTrees;
    }

    // saves the trained forest to a file
    public void save(Path path) throws IOException {

        if (!isTrained()) {
            throw new IllegalStateException("Forest has not been trained");
        }

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (ObjectOutputStream out =
                 new ObjectOutputStream(Files.newOutputStream(path))) {

            out.writeObject(this);
        }
    }

    // loads a previously saved forest
    public static RandomForest load(Path path)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream in =
                 new ObjectInputStream(Files.newInputStream(path))) {

            Object object = in.readObject();

            if (!(object instanceof RandomForest)) {
                throw new IOException("Invalid model file");
            }

            RandomForest forest = (RandomForest) object;

            if (!forest.isTrained()) {
                throw new IOException("Model has not been trained");
            }

            return forest;
        }
    }
}
