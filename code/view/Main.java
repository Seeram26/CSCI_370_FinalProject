package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.nio.file.Path;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controller.GameController;
import controller.PredictionController;
import controller.ReviewController;
import model.RandomForest;

// starts the tic tac toe ai prediction system
public class Main {

    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                UIManager.getCrossPlatformLookAndFeelClassName()
            );

            // loads the trained random forest
            RandomForest forest = RandomForest.load(
                Path.of("models", "forest.ser")
            );

            SwingUtilities.invokeLater(() -> createWindow(forest));

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                null,
                "Could not load the system.\n" + e.getMessage(),
                "Startup Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // builds the main application window
    private static void createWindow(RandomForest forest) {

        JFrame frame = new JFrame("Tic-Tac-Toe AI");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setMinimumSize(new Dimension(850, 600));

        CardLayout layout = new CardLayout();

        JPanel screens = Theme.panel(layout);

        // creates the controllers using the same trained forest
        PredictionController predictionController =
            new PredictionController(forest);

        GameController gameController =
            new GameController(forest);

        ReviewController reviewController =
            new ReviewController(forest);

        // builds the three feature screens
        PredictionPanel predictionPanel =
            new PredictionPanel(predictionController);

        ReviewPanel reviewPanel =
            new ReviewPanel(reviewController, gameController);

        GamePanel gamePanel = new GamePanel(
            gameController,
            () -> {
                reviewPanel.loadLastGame();
                layout.show(screens, "review");
            }
        );

        // builds the home screen
        JPanel home = Theme.panel(new GridBagLayout());

        JPanel menu = Theme.panel(new GridLayout(0, 1, 0, 16));

        menu.setPreferredSize(new Dimension(340, 310));

        JLabel title = Theme.label("Tic-Tac-Toe AI", 30, Theme.TEXT);

        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = Theme.label(
            "Select a feature to get started.",
            14, Theme.MUTED
        );

        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JButton prediction = Theme.secondaryButton("Board Prediction");
        JButton play = Theme.secondaryButton("Play Against AI");
        JButton review = Theme.secondaryButton("Game Review");

        prediction.addActionListener(e ->
            layout.show(screens, "prediction")
        );

        play.addActionListener(e ->
            layout.show(screens, "game")
        );

        review.addActionListener(e ->
            layout.show(screens, "review")
        );

        menu.add(title);
        menu.add(subtitle);
        menu.add(prediction);
        menu.add(play);
        menu.add(review);

        home.add(menu);

        // adds all the screens to the application
        screens.add(home, "home");

        screens.add(
            withNavigation(predictionPanel, layout, screens),
            "prediction"
        );

        screens.add(
            withNavigation(gamePanel, layout, screens),
            "game"
        );

        screens.add(
            withNavigation(reviewPanel, layout, screens),
            "review"
        );

        frame.setContentPane(screens);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // adds a back button to each feature screen
    private static JPanel withNavigation(
        JPanel panel, CardLayout layout, JPanel screens
    ) {

        JPanel page = Theme.panel(new BorderLayout());

        JPanel navigation = Theme.panel(
            new FlowLayout(FlowLayout.LEFT)
        );

        JButton back = Theme.secondaryButton("Back to Home");

        back.addActionListener(e ->
            layout.show(screens, "home")
        );

        navigation.add(back);

        page.add(navigation, BorderLayout.NORTH);
        page.add(panel, BorderLayout.CENTER);

        return page;
    }
}