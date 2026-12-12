package model;

// holds the final answer of a decision tree
public class LeafNode extends Node {
    private static final long serialVersionUID = 1L;

    private final Outcome label;
    private final double confidence;

    // makes a leaf with its label and confidence
    public LeafNode(Outcome label, double confidence) {
        this.label = label;
        this.confidence = confidence;
    }

    // returns the label when the tree reaches this leaf
    @Override
    public Outcome classify(int[] features) {
        return label;
    }

    // gets the outcome stored in the leaf
    public Outcome getLabel() {
        return label;
    }

    // gets the share of records that belong to this label
    public double getConfidence() {
        return confidence;
    }

    @Override
    public boolean isLeaf() {
        return true;
    }
}