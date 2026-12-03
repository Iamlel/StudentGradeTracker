package tracker.model;

public class Quiz extends GradedItem {
    public Quiz(String name, double score) {
        super(name, score, "Quiz", 0.20);
    }
}
