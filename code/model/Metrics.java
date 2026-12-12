
package model;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

// measures how well the random forest predicts the outcomes
public class Metrics {

    private final int[][] matrix;
    private final int total;

    // makes the metrics from the actual and predicted labels
    public Metrics(List<Outcome> actual, List<Outcome> predicted) {

        if (actual.size() != predicted.size() || actual.isEmpty()) {
            throw new IllegalArgumentException("Invalid results");
        }

        matrix = confusionMatrix(actual, predicted);
        total = actual.size();
    }

    // builds the confusion matrix
    // rows are actual outcomes and columns are predicted outcomes
    public static int[][] confusionMatrix(
            List<Outcome> actual, List<Outcome> predicted) {

        if (actual.size() != predicted.size()) {
            throw new IllegalArgumentException("Results must match");
        }

        int[][] m = new int[3][3];

        for (int i = 0; i < actual.size(); i++) {
            int row = actual.get(i).ordinal();
            int col = predicted.get(i).ordinal();

            m[row][col]++;
        }

        return m;
    }

    // calculates the share of predictions that are correct
    public double accuracy() {
        int correct = 0;

        for (int i = 0; i < 3; i++) {
            correct += matrix[i][i];
        }

        return (double) correct / total;
    }

    // calculates precision for one outcome
    public double precision(Outcome label) {
        int index = label.ordinal();

        int tp = matrix[index][index];
        int predictedTotal = 0;

        for (int i = 0; i < 3; i++) {
            predictedTotal += matrix[i][index];
        }

        if (predictedTotal == 0) return 0.0;

        return (double) tp / predictedTotal;
    }

    // calculates recall for one outcome
    public double recall(Outcome label) {
        int index = label.ordinal();

        int tp = matrix[index][index];
        int actualTotal = 0;

        for (int i = 0; i < 3; i++) {
            actualTotal += matrix[index][i];
        }

        if (actualTotal == 0) return 0.0;

        return (double) tp / actualTotal;
    }

    // calculates the f1 score for one outcome
    public double f1(Outcome label) {
        double p = precision(label);
        double r = recall(label);

        if (p + r == 0) return 0.0;

        return 2 * p * r / (p + r);
    }

    // calculates the average precision across the 3 outcomes
    public double macroPrecision() {
        double sum = 0;

        for (Outcome label : Outcome.values()) {
            sum += precision(label);
        }

        return sum / 3.0;
    }

    // calculates the average recall across the 3 outcomes
    public double macroRecall() {
        double sum = 0;

        for (Outcome label : Outcome.values()) {
            sum += recall(label);
        }

        return sum / 3.0;
    }

    // calculates the average f1 score across the 3 outcomes
    public double macroF1() {
        double sum = 0;

        for (Outcome label : Outcome.values()) {
            sum += f1(label);
        }

        return sum / 3.0;
    }

    // tests the forest using the records it did not train on
    public static Metrics evaluate(
            RandomForest forest, List<BoardRecord> records) {

        List<Outcome> actual = new ArrayList<>();
        List<Outcome> predicted = new ArrayList<>();

        for (BoardRecord r : records) {
            actual.add(r.getLabel());

            predicted.add(
                forest.predict(r.getBoard()).getOutcome()
            );
        }

        return new Metrics(actual, predicted);
    }

    // gets a copy of the confusion matrix
    public int[][] getConfusionMatrix() {
        int[][] copy = new int[3][3];

        for (int i = 0; i < 3; i++) {
            copy[i] = matrix[i].clone();
        }

        return copy;
    }

    // gets the number of records tested
    public int getTotal() {
        return total;
    }

    // displays the results
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format(
            "Accuracy: %.2f%%%n", accuracy() * 100));

        sb.append(String.format(
            "Macro Precision: %.4f%n", macroPrecision()));

        sb.append(String.format(
            "Macro Recall: %.4f%n", macroRecall()));

        sb.append(String.format(
            "Macro F1: %.4f%n", macroF1()));

        sb.append("Confusion Matrix (XWIN, OWIN, DRAW):\n");

        for (int[] row : matrix) {
            sb.append(Arrays.toString(row)).append("\n");
        }

        return sb.toString();
    }
}
