import static org.junit.Assert.*;

import org.junit.Test;

import model.Board;
import model.Features;
import model.Node;
import model.InternalNode;
import model.LeafNode;
import model.Outcome;

// unit tests for the nodes in the decision tree
public class NodeTest {

    // checks that a leaf returns its stored label
    @Test
    public void leafClassification() {
        LeafNode leaf = new LeafNode(Outcome.XWIN, 1.0);

        assertTrue(leaf.isLeaf());
        assertEquals(Outcome.XWIN, leaf.classify(new int[18]));
        assertEquals(1.0, leaf.getConfidence(), 0.0001);
    }

    // checks that an internal node follows the correct branch
    @Test
    public void internalClassification() {
        Node[] children = {
            new LeafNode(Outcome.DRAW, 1.0),
            new LeafNode(Outcome.XWIN, 1.0),
            new LeafNode(Outcome.OWIN, 1.0)
        };

        InternalNode node =
            new InternalNode(4, children, Outcome.DRAW);

        Board b = Board.of("X _ _ / _ O _ / _ _ X");

        assertFalse(node.isLeaf());
        assertEquals(4, node.getFeatureIndex());
        assertEquals(Outcome.OWIN, node.classify(Features.extract(b)));
    }

    // checks that a missing branch uses the fallback label
    @Test
    public void missingBranch() {
        Node[] children = {
            null,
            new LeafNode(Outcome.XWIN, 1.0),
            new LeafNode(Outcome.OWIN, 1.0)
        };

        InternalNode node =
            new InternalNode(4, children, Outcome.XWIN);

        Board b = new Board();

        assertEquals(Outcome.XWIN, node.classify(Features.extract(b)));
    }
}
