package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controller.GameController;
import model.Board;
import model.Outcome;

// the screen used to play against the computer
public class GamePanel extends JPanel {

    private final GameController controller;

    private final JButton[] squares = new JButton[9];

    private final JComboBox<String> side =
        new JComboBox<>(new String[]{"X", "O"});

    private final JLabel status = Theme.label("", 18, Theme.TEXT);
    private final JLabel moveCount = Theme.label("", 14, Theme.MUTED);

    private final JButton reviewButton =
        Theme.secondaryButton("Review This Game");

    // builds the gameplay screen
    public GamePanel(GameController controller, Runnable openReview) {

        this.controller = controller;

        setLayout(new BorderLayout(24, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = Theme.label("Play Against AI", 28, Theme.TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        add(title, BorderLayout.NORTH);
        add(buildBoard(), BorderLayout.WEST);
        add(buildControls(), BorderLayout.CENTER);

        reviewButton.addActionListener(e -> openReview.run());

        renderBoard();
    }

    // builds the game board
    private JPanel buildBoard() {

        JPanel grid = Theme.panel(new GridLayout(3, 3, 8, 8));

        for (int i = 0; i < 9; i++) {
            final int square = i;

            squares[i] = Theme.squareButton();

            squares[i].addActionListener(e -> playMove(square));

            grid.add(squares[i]);
        }

        JPanel holder = Theme.panel(new GridBagLayout());

        holder.add(grid);

        return holder;
    }

    // builds the controls next to the board
    private JPanel buildControls() {

        JPanel controls = Theme.panel(new BorderLayout(0, 20));

        JPanel options = Theme.panel(new GridLayout(3, 1, 8, 8));

        JPanel sideRow = Theme.panel(new GridLayout(1, 2, 8, 0));

        sideRow.add(Theme.label("Play as", 16, Theme.TEXT));
        sideRow.add(side);

        JButton newGame = Theme.button("New Game");

        newGame.addActionListener(e -> startGame());

        options.add(sideRow);
        options.add(newGame);
        options.add(reviewButton);

        controls.add(options, BorderLayout.NORTH);

        JPanel information = Theme.card(new GridLayout(2, 1, 0, 12));

        information.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        information.add(status);
        information.add(moveCount);

        controls.add(information, BorderLayout.CENTER);

        return controls;
    }

    // starts a new game using the selected side
    private void startGame() {

        char mark = Character.toLowerCase(
            ((String) side.getSelectedItem()).charAt(0)
        );

        controller.startGame(mark);

        renderBoard();
    }

    // places the human move and lets the computer respond
    private void playMove(int square) {

        try {
            controller.playHumanMove(square);

            renderBoard();

        } catch (IllegalArgumentException | IllegalStateException e) {

            status.setText(e.getMessage());
        }
    }

    // updates the game board and displays the current result
    private void renderBoard() {

        Board board = controller.getBoard();

        for (int i = 0; i < 9; i++) {

            char mark = board.get(i);

            JButton button = squares[i];

            if (mark == Board.BLANK) {
                button.setText("");
            } else {
                button.setText(
                    String.valueOf(Character.toUpperCase(mark))
                );
            }

            button.setForeground(
                mark == Board.X ? Theme.ACCENT : Theme.O_COLOR
            );

            button.setEnabled(
                !controller.isGameOver() && board.isEmpty(i)
            );
        }

        moveCount.setText(
            "Moves played: " + controller.getGameRecord().size()
        );

        reviewButton.setEnabled(controller.isGameOver());

        if (controller.isGameOver()) {

            Outcome outcome = controller.getOutcome();

            if (outcome == Outcome.DRAW) {
                status.setText("Game over — Draw!");
            } else if (outcome.valueFor(controller.getHumanMark()) == 1) {
                status.setText("You won!");
            } else {
                status.setText("The computer won.");
            }

        } else {

            status.setText(
                "Your turn — "
                + Character.toUpperCase(controller.getHumanMark())
            );
        }
    }
}