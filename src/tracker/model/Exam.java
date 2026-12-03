package tracker.model;

public class Exam extends GradedItem {
    public Exam(String name, double score) {
        super(name, score, "Exam", 0.40);
    }
}
