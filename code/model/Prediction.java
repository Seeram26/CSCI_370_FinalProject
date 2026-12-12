
package model;

import java.io.Serializable;

// holds the predicted outcome, confidence and votes
public class Prediction implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Outcome outcome;
    private final double confidence;
    private final int[] votes;

    // finds the prediction using the votes from the trees
    public Prediction(int[] votes) {
        if (votes == null || votes.length != Outcome.values().length) {
            throw new IllegalArgumentException("Invalid votes");
        }

        this.votes = votes.clone();

        int total = 0;
        int best = 0;

        for (int i = 0; i < votes.length; i++) {
            if (votes[i] < 0) {
                throw new IllegalArgumentException("Invalid vote count");
            }

            total += votes[i];

            if (votes[i] > votes[best]) {
                best = i;
            }
        }

        if (total == 0) {
            throw new IllegalArgumentException("No votes");
        }

        this.outcome = Outcome.values()[best];
        this.confidence = (double) votes[best] / total;
    }

    // gets the predicted outcome
    public Outcome getOutcome() {
        return outcome;
    }

    // gets the share of trees that voted for the prediction
    public double getConfidence() {
        return confidence;
    }

    // gets the votes for each outcome
    public int[] getVotes() {
        return votes.clone();
    }

    // gets the number of votes for a specific outcome
    public int getVotes(Outcome label) {
        return votes[label.ordinal()];
    }

    // compares this prediction to a previous one from the user's side
    public String compareTo(Prediction previous, char side) {
        int before = previous.outcome.valueFor(side);
        int after = outcome.valueFor(side);

        if (after > before) return "better";
        if (after < before) return "worse";
        return "same";
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f%% confidence)",
            outcome.display(), confidence * 100);
    }
}
