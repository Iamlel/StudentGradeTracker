package tracker.model;

public class Project extends GradedItem {
    public Project(String name, double score) {
        super(name, score, "Project", 0.20);
    }
}
