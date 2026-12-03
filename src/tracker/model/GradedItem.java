package tracker.model;

public abstract class GradedItem {
    public static final double MIN_SCORE = 0;
    public static final double MAX_SCORE = 100;

    private String name;
    private double score;
    private String category;
    private double weight;

    // each child class passes in its own category and weight
    public GradedItem(String name, double score, String category, double weight) {
        this.name = name;
        this.score = score;
        this.category = category;
        this.weight = weight;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getScore() {
        return score;
    }

    // only accepts scores from 0 to 100
    public void setScore(double score) {
        if (isValidScore(score)) {
            this.score = score;
        }
    }

    public String getCategory() {
        return category;
    }

    // how much this category counts toward the final grade (0.20 = 20%)
    public double getWeight() {
        return weight;
    }

    // the score that counts toward the average; child classes can change this
    public double getEffectiveScore() {
        return score;
    }

    // extra info shown next to the score in the grade table
    public String getNote() {
        return "";
    }

    public int compareTo(GradedItem other) {
        if (getEffectiveScore() < other.getEffectiveScore()) {
            return -1;
        } else if (getEffectiveScore() > other.getEffectiveScore()) {
            return 1;
        } else {
            return 0;
        }
    }

    // one line of the save file, for example: Exam,Midterm,88.0
    public String toFileLine() {
        return category + "," + name + "," + score;
    }

    @Override
    public String toString() {
        return category + " \"" + name + "\" with a score of " + score;
    }

    public static boolean isValidScore(double score) {
        return score >= MIN_SCORE && score <= MAX_SCORE;
    }

    // makes the right child class from a category name (used when adding a grade and loading a file)
    public static GradedItem create(String category, String name, double score) throws InvalidGradeException {
        if (!isValidScore(score)) {
            throw new InvalidGradeException("Score of " + score + " is not between 0 and 100.");
        }

        if (category.equals("Homework")) {
            return new Homework(name, score, false);
        } else if (category.equals("Quiz")) {
            return new Quiz(name, score);
        } else if (category.equals("Exam")) {
            return new Exam(name, score);
        } else if (category.equals("Project")) {
            return new Project(name, score);
        } else {
            throw new InvalidGradeException("\"" + category + "\" is not a known category.");
        }
    }
}
