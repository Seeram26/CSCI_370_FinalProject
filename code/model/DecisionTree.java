
package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// builds one decision tree using entropy and information gain
public class DecisionTree implements Serializable {
    private static final long serialVersionUID = 1L;

    private Node root;

    // calculates the entropy of the records
    public static double entropy(List<BoardRecord> records) {
        if (records.isEmpty()) return 0.0;

        int[] counts = new int[Outcome.values().length];

        for (BoardRecord r : records) {
            counts[r.getLabel().ordinal()]++;
        }

        double h = 0.0;

        for (int count : counts) {
            if (count == 0) continue;

            double p = (double) count / records.size();
            h -= p * (Math.log(p) / Math.log(2));
        }

        return h;
    }

    // splits the records into groups based on a feature
    public static List<List<BoardRecord>> partition(
            List<BoardRecord> records, int featureIndex) {

        List<List<BoardRecord>> groups = new ArrayList<>();

        for (int i = 0; i < Features.CARDINALITY[featureIndex]; i++) {
            groups.add(new ArrayList<>());
        }

        for (BoardRecord r : records) {
            int value = r.getFeatures()[featureIndex];
            groups.get(value).add(r);
        }

        return groups;
    }

    // calculates how much entropy is reduced by splitting on a feature
    public static double informationGain(
            List<BoardRecord> records, int featureIndex) {

        if (records.isEmpty()) return 0.0;

        double weightedEntropy = 0.0;

        for (List<BoardRecord> group : partition(records, featureIndex)) {
            double weight = (double) group.size() / records.size();

            weightedEntropy += weight * entropy(group);
        }

        return entropy(records) - weightedEntropy;
    }

    // finds the most common outcome in the records
    public static Outcome majorityLabel(List<BoardRecord> records) {
        if (records.isEmpty()) {
            throw new IllegalArgumentException("No records");
        }

        int[] counts = new int[Outcome.values().length];

        for (BoardRecord r : records) {
            counts[r.getLabel().ordinal()]++;
        }

        int best = 0;

        for (int i = 1; i < counts.length; i++) {
            if (counts[i] > counts[best]) {
                best = i;
            }
        }

        return Outcome.values()[best];
    }

    // calculates the confidence of the most common label
    private double confidence(List<BoardRecord> records, Outcome label) {
        int count = 0;

        for (BoardRecord r : records) {
            if (r.getLabel() == label) count++;
        }

        return (double) count / records.size();
    }

    // starts building the tree using the available features
    public void train(List<BoardRecord> records, int[] features,
                      int mtry, Random random) {

        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("Training data is empty");
        }

        if (mtry < 1) {
            throw new IllegalArgumentException("mtry must be positive");
        }

        List<Integer> available = new ArrayList<>();

        for (int f : features) {
            available.add(f);
        }

        root = build(records, available, mtry, random);
    }

    // recursively builds each node of the decision tree
    private Node build(List<BoardRecord> records,
                       List<Integer> available,
                       int mtry, Random random) {

        Outcome majority = majorityLabel(records);
        double conf = confidence(records, majority);

        // stops if all records have the same label or no features remain
        if (conf == 1.0 || available.isEmpty()) {
            return new LeafNode(majority, conf);
        }

        // keeps features that can actually separate the records
        List<Integer> candidates = new ArrayList<>();

        for (int f : available) {
            int nonEmpty = 0;

            for (List<BoardRecord> group : partition(records, f)) {
                if (!group.isEmpty()) nonEmpty++;
            }

            if (nonEmpty > 1) {
                candidates.add(f);
            }
        }

        // stops if none of the remaining features can split
        if (candidates.isEmpty()) {
            return new LeafNode(majority, conf);
        }

        // randomly selects features to consider at this node
        Collections.shuffle(candidates, random);

        int limit = Math.min(mtry, candidates.size());

        int bestFeature = -1;
        double bestGain = Double.NEGATIVE_INFINITY;

        // finds the feature with the highest information gain
        for (int i = 0; i < limit; i++) {
            int feature = candidates.get(i);
            double gain = informationGain(records, feature);

            if (gain > bestGain) {
                bestGain = gain;
                bestFeature = feature;
            }
        }

        // splits the records using the best feature
        List<List<BoardRecord>> groups =
            partition(records, bestFeature);

        Node[] children = new Node[groups.size()];

        // removes the selected feature from future splits on this path
        List<Integer> remaining = new ArrayList<>(available);
        remaining.remove(Integer.valueOf(bestFeature));

        // builds a child node for each nonempty group
        for (int i = 0; i < groups.size(); i++) {

            if (!groups.get(i).isEmpty()) {
                children[i] = build(
                    groups.get(i),
                    remaining,
                    mtry,
                    random
                );
            }
        }

        return new InternalNode(bestFeature, children, majority);
    }

    // classifies a board using the trained tree
    public Outcome classify(Board board) {
        if (root == null) {
            throw new IllegalStateException("Tree has not been trained");
        }

        return root.classify(Features.extract(board));
    }

    // gets the root of the tree
    public Node getRoot() {
        return root;
    }
}
