package model;

import java.util.List;

// handles errors when loading or validating the dataset
public class DatasetException extends Exception {

    private static final long serialVersionUID = 1L;

    private final List<String> errors;

    public DatasetException(String message) {
        super(message);
        this.errors = List.of();
    }

    public DatasetException(String message, Throwable cause) {
        super(message, cause);
        this.errors = List.of();
    }

    // stores the list of errors found in the dataset
    public DatasetException(String message, List<String> errors) {
        super(message);
        this.errors = List.copyOf(errors);
    }

    // gets the errors found in the dataset
    public List<String> getErrors() {
        return errors;
    }
}
