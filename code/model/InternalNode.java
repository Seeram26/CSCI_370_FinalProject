package model;

// checks a feature and follows the matching branch
public class InternalNode extends Node {
    private static final long serialVersionUID = 1L;

    private final int featureIndex;
    private final Node[] children;
    private final Outcome fallbackLabel;

    // makes an internal node with its feature, branches and fallback label
    public InternalNode(int featureIndex, Node[] children,
                        Outcome fallbackLabel) {
        this.featureIndex = featureIndex;
        this.children = children.clone();
        this.fallbackLabel = fallbackLabel;
    }

    // follows the branch that matches the feature value
    @Override
    public Outcome classify(int[] features) {
        int value = features[featureIndex];

        // uses the fallback label if the branch doesn't exist
        if (value < 0 || value >= children.length ||
            children[value] == null) {
            return fallbackLabel;
        }

        return children[value].classify(features);
    }

    // gets the feature this node splits on
    public int getFeatureIndex() {
        return featureIndex;
    }

    // gets the branches of this node
    public Node[] getChildren() {
        return children.clone();
    }

    // gets the most common label at this node
    public Outcome getFallbackLabel() {
        return fallbackLabel;
    }

    @Override
    public boolean isLeaf() {
        return false;
    }
}