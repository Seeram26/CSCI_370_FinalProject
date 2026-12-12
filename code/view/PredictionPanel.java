package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import controller.PredictionController;
import model.Board;
import model.Move;
import model.Outcome;
import model.Prediction;

// the screen used to predict and explore board positions
public class PredictionPanel extends JPanel {

    private final PredictionController controller;

    private Board board = new Board();

    private final JButton[] squares = new JButton[9];

    private final JComboBox<String> side =
        new JComboBox<>(new String[]{"X", "O"});

    private final JComboBox<Integer> moveSquare =
        new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9});

    private final JTextArea result = new JTextArea();

    private int highlightedSquare = -1;

    // builds the board prediction screen
    public PredictionPanel(PredictionController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(24, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = Theme.label(
            "Board Prediction", 28, Theme.TEXT
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        add(title, BorderLayout.NORTH);
        add(buildBoard(), BorderLayout.WEST);
        add(buildControls(), BorderLayout.CENTER);

        renderBoard();

        result.setText("Set up a board and select Predict Outcome.");
    }

    // builds the editable tic tac toe board
    private JPanel buildBoard() {

        JPanel left = Theme.panel(new BorderLayout(0, 12));

        JLabel instructions = Theme.label(
            "Click a square to cycle through X, O and blank.",
            14, Theme.MUTED
        );

        left.add(instructions, BorderLayout.NORTH);

        JPanel grid = Theme.panel(new GridLayout(3, 3, 8, 8));

        for (int i = 0; i < 9; i++) {
            final int square = i;

            squares[i] = Theme.squareButton();

            squares[i].addActionListener(e -> cycleSquare(square));

            grid.add(squares[i]);
        }

        JPanel boardHolder = Theme.panel(new GridBagLayout());

        boardHolder.add(grid);

        left.add(boardHolder, BorderLayout.CENTER);

        JPanel buttons = Theme.panel(new GridLayout(1, 2, 8, 0));

        JButton reset = Theme.secondaryButton("Clear Board");
        JButton example = Theme.secondaryButton("Example Board");

        reset.addActionListener(e -> {
            board = new Board();
            highlightedSquare = -1;
            renderBoard();
            result.setText("Board cleared.");
        });

        // loads a legal example with an immediate winning move
        example.addActionListener(e -> {
            board = Board.of("X X _ / O O _ / _ _ _");

            side.setSelectedItem("X");

            highlightedSquare = -1;

            renderBoard();

            result.setText("Example board loaded. X moves next.");
        });

        buttons.add(reset);
        buttons.add(example);

        left.add(buttons, BorderLayout.SOUTH);

        return left;
    }

    // builds the prediction buttons and results panel
    private JPanel buildControls() {

        JPanel right = Theme.panel(new BorderLayout(0, 16));

        JPanel controls = Theme.panel(new GridLayout(5, 1, 8, 8));

        JPanel sideRow = Theme.panel(new GridLayout(1, 2, 8, 0));

        sideRow.add(Theme.label("Your side", 16, Theme.TEXT));
        sideRow.add(side);

        controls.add(sideRow);

        JButton predict = Theme.button("Predict Outcome");
        JButton recommend = Theme.secondaryButton("Recommend Move");
        JButton tryMove = Theme.secondaryButton("Try Selected Move");

        predict.addActionListener(e -> runSafely(this::predictBoard));
        recommend.addActionListener(e -> runSafely(this::recommendMove));
        tryMove.addActionListener(e -> runSafely(this::tryMove));

        controls.add(predict);
        controls.add(recommend);

        JPanel moveRow = Theme.panel(new GridLayout(1, 2, 8, 0));

        moveRow.add(Theme.label("Square to try (1-9)", 16, Theme.TEXT));
        moveRow.add(moveSquare);

        controls.add(moveRow);
        controls.add(tryMove);

        right.add(controls, BorderLayout.NORTH);

        result.setEditable(false);
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setBackground(Theme.SURFACE);
        result.setForeground(Theme.TEXT);
        result.setFont(new Font("SansSerif", Font.PLAIN, 16));

        result.setBorder(
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );

        JScrollPane scroll = new JScrollPane(result);

        scroll.setBorder(
            BorderFactory.createLineBorder(Theme.BORDER)
        );

        right.add(scroll, BorderLayout.CENTER);

        side.addActionListener(e -> {
            highlightedSquare = -1;
            renderBoard();
            result.setText("Select an action to evaluate the board.");
        });

        return right;
    }

    // changes a square between blank, x and o
    private void cycleSquare(int square) {

        char current = board.get(square);

        if (current == Board.BLANK) {
            board.set(square, Board.X);
        } else if (current == Board.X) {
            board.set(square, Board.O);
        } else {
            board.set(square, Board.BLANK);
        }

        highlightedSquare = -1;

        renderBoard();

        result.setText("Board updated. Select Predict Outcome.");
    }

    // updates the squares shown on the screen
    private void renderBoard() {

        for (int i = 0; i < 9; i++) {

            char mark = board.get(i);

            JButton button = squares[i];

            if (mark == Board.BLANK) {
                button.setText(String.valueOf(i + 1));
                button.setForeground(Theme.MUTED);
            } else {
                button.setText(
                    String.valueOf(Character.toUpperCase(mark))
                );

                button.setForeground(
                    mark == Board.X ? Theme.ACCENT : Theme.O_COLOR
                );
            }

            button.setBackground(Theme.SURFACE);

            // highlights the recommended or selected square
            if (i == highlightedSquare) {
                button.setBackground(Theme.ACCENT);
                button.setForeground(Color.WHITE);
            }
        }
    }

    // gets the side selected by the user
    private char selectedSide() {
        return Character.toLowerCase(
            ((String) side.getSelectedItem()).charAt(0)
        );
    }

    // predicts the current board
    private void predictBoard() {

        Prediction prediction = controller.predict(board);

        highlightedSquare = -1;

        renderBoard();

        String text = describePrediction(prediction);

        if (board.isGameOver()) {
            text += "\nActual result: "
                + board.checkWinner().display();
        } else {
            text += "\nNext turn: "
                + Character.toUpperCase(board.sideToMove());
        }

        result.setText(text);
    }

    // finds and highlights the recommended move
    private void recommendMove() {

        Move move = controller.recommendMove(
            board, selectedSide()
        );

        Prediction prediction = controller.tryMove(
            board, move.getSquare(), selectedSide()
        );

        highlightedSquare = move.getSquare();

        moveSquare.setSelectedItem(move.getSquare() + 1);

        renderBoard();

        result.setText(
            "RECOMMENDED MOVE\n\n"
            + "Square: " + (move.getSquare() + 1)
            + "\n\n"
            + describePrediction(prediction)
            + "\nThe original board has not changed."
        );
    }

    // tries a move without changing the original board
    private void tryMove() {

        int square = ((Integer) moveSquare.getSelectedItem()) - 1;

        Prediction before = controller.predict(board);

        Prediction after = controller.tryMove(
            board, square, selectedSide()
        );

        highlightedSquare = square;

        renderBoard();

        result.setText(
            "MOVE EXPLORATION\n\n"
            + "Trying square: " + (square + 1)
            + "\n\n"
            + describePrediction(after)
            + "\nChange: "
            + after.compareTo(before, selectedSide())
            + "\nThe original board has not changed."
        );
    }

    // describes the prediction from the user's side
    private String describePrediction(Prediction prediction) {

        Outcome outcome = prediction.getOutcome();

        int value = outcome.valueFor(selectedSide());

        String predictionText;

        if (value > 0) {
            predictionText = "Win";
        } else if (value < 0) {
            predictionText = "Loss";
        } else {
            predictionText = "Draw";
        }

        return "Selected side: "
            + Character.toUpperCase(selectedSide())
            + "\nPredicted result: " + predictionText
            + "\nModel outcome: " + outcome.display()
            + "\nTree-vote confidence: "
            + String.format(
                Locale.US,
                "%.1f%%",
                prediction.getConfidence() * 100
            )
            + "\n";
    }

    // shows errors inside the gui instead of crashing
    private void runSafely(Runnable action) {

        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {

            highlightedSquare = -1;

            renderBoard();

            result.setText("Unable to complete action.\n\n"
                + e.getMessage());
        }
    }
}