package model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Loads the board CSV, checks every row, splits it into training and test sets,
// and draws a bootstrap sample for each tree
public class Dataset {
    private final List<BoardRecord> records;
    private List<BoardRecord> training = new ArrayList<>();
    private List<BoardRecord> testing = new ArrayList<>();

    // Makes a dataset from a list of records
    public Dataset(List<BoardRecord> records) {
        this.records = new ArrayList<>(records);
    }

    // Reads the CSV: one board per row, 9 squares (x, o, b) and a label (xwin, owin, draw)
    // A header row is fine. If any row is bad, nothing loads and the error lists every bad row,
    // so a broken file can never train a model
    public static Dataset load(Path file) throws IOException, DatasetException {
        if (file == null || !Files.isReadable(file)) {
            throw new DatasetException("The training data is unavailable: " + file
                    + " could not be found or read.", List.of());
        }
        List<BoardRecord> list = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            int dataRow = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                if (lineNo == 1 && looksLikeHeader(parts)) continue;
                dataRow++;
                String problem = checkRow(parts);
                if (problem != null) {
                    errors.add("Row " + dataRow + ": " + problem);
                    continue;
                }
                StringBuilder sq = new StringBuilder();
                for (int i = 0; i < 9; i++) sq.append(Board.normalize(parts[i].trim().charAt(0)));
                list.add(new BoardRecord(Board.of(sq.toString()), Outcome.fromLabel(parts[9])));
            }
        }
        if (!errors.isEmpty()) {
            throw new DatasetException("The dataset has " + errors.size() + " invalid row(s). "
                    + "Training stopped before building any tree.", errors);
        }
        if (list.isEmpty()) {
            throw new DatasetException("The dataset has no boards.", List.of());
        }
        return new Dataset(list);
    }

    // True if the first line is a header and not a board
    private static boolean looksLikeHeader(String[] parts) {
        if (parts.length != 10) return parts.length > 0 && !parts[0].trim().matches("(?i)[xob]");
        return Outcome.fromLabel(parts[9]) == null && !parts[0].trim().matches("(?i)[xob]");
    }

    // Says what's wrong with a row, or null if it's fine
    static String checkRow(String[] parts) {
        if (parts.length != 10) {
            int squares = Math.max(0, parts.length - 1);
            return "expected 9 squares and a label, found " + squares + " square(s)";
        }
        for (int i = 0; i < 9; i++) {
            String v = parts[i].trim();
            if (v.length() != 1 || Board.normalize(v.charAt(0)) == 0) {
                return "square " + i + " has the value \"" + v + "\" (must be x, o or b)";
            }
        }
        if (Outcome.fromLabel(parts[9]) == null) {
            return "label \"" + parts[9].trim() + "\" is not xwin, owin or draw";
        }
        return null;
    }

    // All the boards
    public List<BoardRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    // How many boards there are
    public int size() {
        return records.size();
    }

    // The 80% used to train (filled in by split)
    public List<BoardRecord> getTraining() {
        return training;
    }

    // The 20% held back for testing (filled in by split)
    public List<BoardRecord> getTesting() {
        return testing;
    }

    // How many boards have each label
    public static Map<Outcome, Integer> labelCounts(List<BoardRecord> list) {
        Map<Outcome, Integer> m = new EnumMap<>(Outcome.class);
        for (Outcome o : Outcome.values()) m.put(o, 0);
        for (BoardRecord r : list) m.merge(r.getLabel(), 1, Integer::sum);
        return m;
    }

    // Stratified split: each label keeps the same share in both sets (80/20 in the app)
    // The fixed seed means the split comes out the same every time
    public void split(double testFraction, long seed) {
        Random rnd = new Random(seed);
        Map<Outcome, List<BoardRecord>> byLabel = new EnumMap<>(Outcome.class);
        for (Outcome o : Outcome.values()) byLabel.put(o, new ArrayList<>());
        for (BoardRecord r : records) byLabel.get(r.getLabel()).add(r);

        int totalTest = (int) Math.round(records.size() * testFraction);
        // Shares out the test count per label so the totals add up exactly
        Map<Outcome, Integer> testCount = new EnumMap<>(Outcome.class);
        Map<Outcome, Double> remainder = new EnumMap<>(Outcome.class);
        int assigned = 0;
        for (Outcome o : Outcome.values()) {
            double exact = byLabel.get(o).size() * (double) totalTest / Math.max(1, records.size());
            int floor = (int) Math.floor(exact);
            testCount.put(o, floor);
            remainder.put(o, exact - floor);
            assigned += floor;
        }
        List<Outcome> order = new ArrayList<>(List.of(Outcome.values()));
        order.sort((a, b) -> Double.compare(remainder.get(b), remainder.get(a)));
        for (int i = 0; assigned < totalTest; i++, assigned++) {
            Outcome o = order.get(i % order.size());
            testCount.put(o, testCount.get(o) + 1);
        }

        training = new ArrayList<>();
        testing = new ArrayList<>();
        for (Outcome o : Outcome.values()) {
            List<BoardRecord> group = new ArrayList<>(byLabel.get(o));
            Collections.shuffle(group, rnd);
            int t = Math.min(testCount.get(o), group.size());
            testing.addAll(group.subList(0, t));
            training.addAll(group.subList(t, group.size()));
        }
    }

    // Picks n random boards with replacement (n = size of the list), so some repeat and some get left out
    public static List<BoardRecord> bootstrapSample(List<BoardRecord> from, Random rnd) {
        List<BoardRecord> sample = new ArrayList<>(from.size());
        for (int i = 0; i < from.size(); i++) {
            sample.add(from.get(rnd.nextInt(from.size())));
        }
        return sample;
    }
}