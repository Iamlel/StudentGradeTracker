package tracker.model;

public class Homework extends GradedItem {
    public static final double LATE_PENALTY = 10;

    private boolean late;

    public Homework(String name, double score, boolean late) {
        super(name, score, "Homework", 0.20);
        this.late = late;
    }

    public boolean isLate() {
        return late;
    }

    public void setLate(boolean late) {
        this.late = late;
    }

    // late homework loses 10 points, but never goes below 0
    @Override
    public double getEffectiveScore() {
        if (late) {
            return Math.max(0, getScore() - LATE_PENALTY);
        }

        return getScore();
    }

    @Override
    public String getNote() {
        if (late) {
            return "late: -" + (int) LATE_PENALTY + ", counts as " + getEffectiveScore();
        }

        return "";
    }

    // adds the late flag to the end, for example: Homework,HW 1,95.0,false
    @Override
    public String toFileLine() {
        return super.toFileLine() + "," + late;
    }

    @Override
    public String toString() {
        String result = super.toString();

        if (late) {
            result += " (" + getNote() + ")";
        }

        return result;
    }
}
