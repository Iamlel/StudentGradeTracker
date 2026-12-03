package tracker.model;

// thrown when a grade has a score outside 0-100 or an unknown category
public class InvalidGradeException extends Exception {
    public InvalidGradeException(String message) {
        super(message);
    }
}
