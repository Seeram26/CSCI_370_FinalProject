
package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// generates all legal tic-tac-toe boards and their labels
public class DatasetGenerator {

    // generates the dataset starting from an empty board
    public static List<BoardRecord> generate() {
        List<BoardRecord> records = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        generateBoards(new Board(), records, visited);

        return records;
    }

    // goes through every possible legal board
    private static void generateBoards(
            Board board,
            List<BoardRecord> records,
            Set<String> visited) {

        // skips boards that were already generated
        if (!visited.add(board.key())) return;

        // uses minimax to find the correct outcome
        Outcome label = Minimax.score(board);

        records.add(new BoardRecord(board, label));

        // stops generating moves when the game is over
        if (board.isGameOver()) return;

        char side = board.sideToMove();

        // tries every available square
        for (int square : board.emptySquares()) {
            Board next = board.withMove(square, side);

            generateBoards(next, records, visited);
        }
    }

    // saves the records to a csv file
    public static void saveCSV(
            List<BoardRecord> records, Path path)
            throws IOException {

        List<String> rows = new ArrayList<>();

        for (BoardRecord record : records) {
            rows.add(record.toString());
        }

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        Files.write(path, rows);
    }

    // generates and saves the dataset
    public static void main(String[] args) throws IOException {

        long start = System.nanoTime();

        List<BoardRecord> records = generate();

        Path path = Path.of("data", "tictactoe.csv");

        saveCSV(records, path);

        System.out.println("Total boards: " + records.size());

        for (Outcome label : Outcome.values()) {
            long count = records.stream()
                .filter(r -> r.getLabel() == label)
                .count();

            System.out.println(label.label() + ": " + count);
        }

        double time = (System.nanoTime() - start) / 1e9;

        System.out.println("Dataset saved to: " + path);
        System.out.printf("Generation time: %.4f seconds%n", time);
    }
}
