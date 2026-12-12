package model;

import java.io.Serializable;

// parent class for all nodes in a decision tree
public abstract class Node implements Serializable {
    private static final long serialVersionUID = 1L;

    // classifies a board using its feature numbers
    public abstract Outcome classify(int[] features);

    // checks if the node is a leaf
    public abstract boolean isLeaf();
}
