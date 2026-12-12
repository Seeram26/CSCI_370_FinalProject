package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import controller.GameController;
import controller.ReviewController;
import model.GameReport;
import model.Move;
import model.MoveReview;
import model.Prediction;

// the screen used to review moves and find missed opportunities
public class ReviewPanel extends JPanel {

    private final ReviewController controller;
    private final GameController gameController;

    private final JTextField manualMoves = new JTextField();

    private final JLabel summary =
        Theme.label("No game selected.", 15, Theme.TEXT);

    private final JTextArea details = new JTextArea();

    private GameReport report;

    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new String[]{
                "Move", "Side", "Square", "Before",
                "After", "Change", "Better square"
            }, 0
        ) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    private final JTable table = new JTable(tableModel);

    // builds the game review screen
    public ReviewPanel(ReviewController controller,
                       GameController gameController) {

        this.controller = controller;
        this.gameController = gameController;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(buildControls(), BorderLayout.NORTH);
        add(buildResults(), BorderLayout.CENTER);
    }

    // builds the options for loading and entering a game
    private JPanel buildControls() {

        JPanel controls = Theme.panel(new BorderLayout(0, 12));

        JLabel title = Theme.label("Game Review", 28, Theme.TEXT);

        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        controls.add(title, BorderLayout.NORTH);

        JPanel input = Theme.panel(new GridLayout(3, 1, 8, 8));

        JButton lastGame = Theme.button("Review Last Game");

        lastGame.addActionListener(e -> loadLastGame());

        input.add(lastGame);

        input.add(Theme.label(
            "Or enter moves using square numbers 1-9, starting with X.",
            14, Theme.MUTED
        ));

        JPanel manualRow = Theme.panel(new BorderLayout(8, 0));

        manualMoves.setToolTipText("Example: 1, 4, 2, 5, 3");

        JButton manualReview = Theme.secondaryButton("Review Moves");

        manualReview.addActionListener(e -> reviewManualGame());

        manualRow.add(manualMoves, BorderLayout.CENTER);
        manualRow.add(manualReview, BorderLayout.EAST);

        input.add(manualRow);

        controls.add(input, BorderLayout.CENTER);
        controls.add(summary, BorderLayout.SOUTH);

        return controls;
    }

    // builds the table and detailed move feedback
    private JPanel buildResults() {

        JPanel results = Theme.panel(new BorderLayout());

        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(28);

        table.getTableHeader().setReorderingAllowed(false);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showMoveDetails();
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setBackground(Theme.SURFACE);
        details.setForeground(Theme.TEXT);
        details.setFont(new Font("SansSerif", Font.PLAIN, 15));

        details.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        details.setText("Select a move to see its feedback.");

        JScrollPane detailsScroll = new JScrollPane(details);

        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            tableScroll,
            detailsScroll
        );

        split.setResizeWeight(0.55);

        results.add(split, BorderLayout.CENTER);

        return results;
    }

    // loads the last completed game against the computer
    public void loadLastGame() {

        try {
            showReport(
                controller.reviewLastGame(gameController)
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            summary.setText(e.getMessage());
        }
    }

    // turns the manually entered square numbers into moves
    private void reviewManualGame() {

        try {

            String input = manualMoves.getText().trim();

            if (input.isEmpty()) {
                throw new IllegalArgumentException(
                    "Enter at least one move."
                );
            }

            String[] parts = input.split("[,\\s]+");

            List<Move> moves = new ArrayList<>();

            char mark = 'x';

            for (String part : parts) {

                int square = Integer.parseInt(part) - 1;

                moves.add(new Move(square, mark));

                mark = mark == 'x' ? 'o' : 'x';
            }

            showReport(controller.reviewMoves(moves));

        } catch (NumberFormatException e) {

            summary.setText("Enter valid square numbers from 1 to 9.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            summary.setText(e.getMessage());
        }
    }

    // displays all the moves and their predicted outcomes
    private void showReport(GameReport newReport) {

        report = newReport;

        tableModel.setRowCount(0);

        for (MoveReview review : report.getReviews()) {

            char mark = review.getMove().getMark();

            String alternative = "-";

            if (review.hasMissedOpportunity()) {
                alternative = String.valueOf(
                    review.getRecommendedMove().getSquare() + 1
                );
            }

            tableModel.addRow(new Object[]{
                review.getMoveNumber(),
                Character.toUpperCase(mark),
                review.getMove().getSquare() + 1,
                outcomeFor(review.getBeforePrediction(), mark),
                outcomeFor(review.getAfterPrediction(), mark),
                review.getChange(),
                alternative
            });
        }

        String outcome = report.getOutcome() == null
            ? "Unfinished" : report.getOutcome().display();

        summary.setText(
            "Result: " + outcome
            + " | Turning points: " + report.getTurningPoints().size()
            + " | Missed opportunities: "
            + report.getMissedOpportunities().size()
        );

        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        } else {
            details.setText("No moves to review.");
        }
    }

    // displays more information about the selected move
    private void showMoveDetails() {

        int row = table.getSelectedRow();

        if (report == null || row < 0 || row >= report.size()) {
            return;
        }

        MoveReview review = report.getReviews().get(row);

        char mark = review.getMove().getMark();

        String text =
            "Move " + review.getMoveNumber()
            + " — " + Character.toUpperCase(mark)
            + " placed in square "
            + (review.getMove().getSquare() + 1)
            + "\n\nBefore: " + review.getBefore().pretty()
            + "\nAfter: " + review.getAfter().pretty()
            + "\n\nPredicted outcome before: "
            + outcomeFor(review.getBeforePrediction(), mark)
            + "\nPredicted outcome after: "
            + outcomeFor(review.getAfterPrediction(), mark)
            + "\nTree-vote confidence: "
            + String.format(
                Locale.US,
                "%.1f%%",
                review.getAfterPrediction().getConfidence() * 100
            )
            + "\nChange: " + review.getChange();

        if (review.hasMissedOpportunity()) {

            text += "\n\nMissed opportunity: Try square "
                + (review.getRecommendedMove().getSquare() + 1)
                + " instead. Predicted outcome: "
                + outcomeFor(review.getRecommendedPrediction(), mark);

        } else {

            text += "\n\nNo better predicted outcome was found.";
        }

        details.setText(text);
        details.setCaretPosition(0);
    }

    // describes the prediction from the side that made the move
    private String outcomeFor(Prediction prediction, char mark) {

        int value = prediction.getOutcome().valueFor(mark);

        if (value > 0) return "Win";
        if (value < 0) return "Loss";

        return "Draw";
    }
}