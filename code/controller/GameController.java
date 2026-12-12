package controller;

import model.Board;
import model.ComputerPlayer;
import model.GameRecord;
import model.HumanPlayer;
import model.Move;
import model.Outcome;
import model.RandomForest;

// controls the game between the human and computer
public class GameController {

    private final RandomForest forest;

    private HumanPlayer human;
    private ComputerPlayer computer;
    private GameRecord game;
    private GameRecord lastGame;

    // connects the game controller to the trained forest
    public GameController(RandomForest forest) {
        if (forest == null || !forest.isTrained()) {
            throw new IllegalArgumentException("A trained forest is required.");
        }

        this.forest = forest;
        startGame('x');
    }

    // starts a new game with the human playing as x or o
    public void startGame(char side) {
        human = new HumanPlayer("Human", side);

        char computerMark = human.getMark() == Board.X
            ? Board.O : Board.X;

        computer = new ComputerPlayer(
            "Computer", computerMark, forest
        );

        game = new GameRecord();

        // the computer plays first if the human chose o
        if (computer.getMark() == Board.X) {
            computerMove();
        }
    }

    // handles the move selected by the human
    public void playHumanMove(int square) {
        Move move = human.chooseMove(game.getBoard(), square);

        game.addMove(move);

        // the computer only plays if the game is still going
        if (!game.isGameOver()) {
            computerMove();
        }

        // saves the finished game for game review
        if (game.isGameOver()) {
            lastGame = copyGame(game);
        }
    }

    // makes the computer's move using the random forest
    private void computerMove() {
        Move move = computer.chooseMove(game.getBoard());

        game.addMove(move);
    }

    // gets the current board
    public Board getBoard() {
        return game.getBoard();
    }

    // gets the human player's mark
    public char getHumanMark() {
        return human.getMark();
    }

    // checks if the game is finished
    public boolean isGameOver() {
        return game.isGameOver();
    }

    // gets the result of the current game
    public Outcome getOutcome() {
        return game.getOutcome();
    }

    // gets a copy of the current game
    public GameRecord getGameRecord() {
        return copyGame(game);
    }

    // gets the last completed game
    public GameRecord getLastGame() {
        if (lastGame == null) {
            return null;
        }

        return copyGame(lastGame);
    }

    // makes a copy of a game by replaying its moves
    private GameRecord copyGame(GameRecord original) {
        GameRecord copy = new GameRecord();

        for (Move move : original.getMoves()) {
            copy.addMove(move);
        }

        return copy;
    }
}