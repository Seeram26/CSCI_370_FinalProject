package model;

// the feedback for one move made during a game
public class MoveReview {

    private final int moveNumber;
    private final Move move;
    private final Board before;
    private final Board after;
    private final Prediction beforePrediction;
    private final Prediction afterPrediction;
    private final Move recommendedMove;
    private final Prediction recommendedPrediction;

    // makes a review with the board before and after the move
    public MoveReview(int moveNumber, Move move, Board before, Board after,
                      Prediction beforePrediction, Prediction afterPrediction,
                      Move recommendedMove, Prediction recommendedPrediction) {

        this.moveNumber = moveNumber;
        this.move = move;
        this.before = before.copy();
        this.after = after.copy();
        this.beforePrediction = beforePrediction;
        this.afterPrediction = afterPrediction;
        this.recommendedMove = recommendedMove;
        this.recommendedPrediction = recommendedPrediction;
    }

    // gets the move number
    public int getMoveNumber() {
        return moveNumber;
    }

    // gets the move that was made
    public Move getMove() {
        return move;
    }

    // gets the board before the move
    public Board getBefore() {
        return before.copy();
    }

    // gets the board after the move
    public Board getAfter() {
        return after.copy();
    }

    // gets the prediction before the move
    public Prediction getBeforePrediction() {
        return beforePrediction;
    }

    // gets the prediction after the move
    public Prediction getAfterPrediction() {
        return afterPrediction;
    }

    // gets the move the random forest would recommend instead
    public Move getRecommendedMove() {
        return recommendedMove;
    }

    // gets the prediction for the recommended move
    public Prediction getRecommendedPrediction() {
        return recommendedPrediction;
    }

    // checks if the move made the predicted outcome better, worse or the same
    public String getChange() {
        return afterPrediction.compareTo(beforePrediction, move.getMark());
    }

    // checks if another move had a better predicted outcome
    public boolean hasMissedOpportunity() {
        int actual = afterPrediction.getOutcome().valueFor(move.getMark());
        int recommended = recommendedPrediction.getOutcome().valueFor(move.getMark());

        return recommended > actual;
    }

    // a turning point is when the predicted outcome changes
    public boolean isTurningPoint() {
        return !getChange().equals("same");
    }
}