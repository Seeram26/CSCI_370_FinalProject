
import static org.junit.Assert.*;

import org.junit.Test;

import java.util.List;
import java.util.Random;

import model.Board;
import model.BoardRecord;
import model.DecisionTree;
import model.Features;
import model.InternalNode;
import model.LeafNode;
import model.Outcome;

// unit tests for DecisionTree.java using the toy datasets from assignment 3
public class DecisionTreeTest {

    // toy set A: 2 xwin, 2 owin, 2 draw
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

    // toy set B: all records have the same label
    private List<BoardRecord> toyB() {
        return List.of(
            BoardRecord.of("x,o,b,b,x,b,b,b,b", Outcome.XWIN),
            BoardRecord.of("b,b,o,b,x,b,x,b,b", Outcome.XWIN),
            BoardRecord.of("x,x,b,b,x,o,o,b,b", Outcome.XWIN),
            BoardRecord.of("b,b,b,b,x,b,b,b,b", Outcome.XWIN)
        );
    }

    // UT-01 (EP): entropy with 3 equally distributed labels
    @Test
    public void ut01_mixedEntropy() {
        assertEquals(1.5850,
            DecisionTree.entropy(toyA()), 0.0001);
    }

    // UT-02 (BVA): entropy when all labels are the same
    @Test
    public void ut02_pureEntropy() {
        assertEquals(0.0,
            DecisionTree.entropy(toyB()), 0.0001);
    }

    // UT-03 (EP): the center square gives the best split
    @Test
    public void ut03_bestSplit() {
        DecisionTree tree = new DecisionTree();

        tree.train(toyA(), Features.squaresOnly(),
                   9, new Random(42));

        assertFalse(tree.getRoot().isLeaf());

        InternalNode root = (InternalNode) tree.getRoot();

        assertEquals(4, root.getFeatureIndex());

        assertEquals(Outcome.DRAW,
            ((LeafNode) root.getChildren()[0]).getLabel());

        assertEquals(Outcome.XWIN,
            ((LeafNode) root.getChildren()[1]).getLabel());

        assertEquals(Outcome.OWIN,
            ((LeafNode) root.getChildren()[2]).getLabel());
    }

    // UT-04 (BVA): a pure dataset makes a single leaf
    @Test
    public void ut04_pureDataset() {
        DecisionTree tree = new DecisionTree();

        tree.train(toyB(), Features.squaresOnly(),
                   9, new Random(42));

        assertTrue(tree.getRoot().isLeaf());

        LeafNode leaf = (LeafNode) tree.getRoot();

        assertEquals(Outcome.XWIN, leaf.getLabel());
        assertEquals(1.0, leaf.getConfidence(), 0.0001);
    }

    // UT-05 (EP): a new board follows the center o branch
    @Test
    public void ut05_classifyNewBoard() {
        DecisionTree tree = new DecisionTree();

        tree.train(toyA(), Features.squaresOnly(),
                   9, new Random(42));

        Board b = Board.of("_ _ _ / _ O _ / _ _ X");

        assertEquals(Outcome.OWIN, tree.classify(b));
    }

    // UT-06 (BVA): a missing branch uses the fallback label
    @Test
    public void ut06_missingBranch() {
        DecisionTree tree = new DecisionTree();

        tree.train(toyA().subList(0, 3),
                   Features.squaresOnly(), 9, new Random(42));

        Board b = new Board();

        assertEquals(Outcome.XWIN, tree.classify(b));
    }

    // checks information gain for a perfect split
    @Test
    public void perfectInformationGain() {
        assertEquals(1.5850,
            DecisionTree.informationGain(toyA(), 4), 0.0001);
    }

    // checks information gain for a feature that separates nothing
    @Test
    public void zeroInformationGain() {
        assertEquals(0.0,
            DecisionTree.informationGain(toyA(), 7), 0.0001);
    }
}
