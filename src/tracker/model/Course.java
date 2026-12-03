package tracker.model;

import java.util.ArrayList;

public class Course {
    public static final String[] LETTERS = {"A", "B", "C", "D", "F"};

    // one blank grade of each type, so we can list every category and its weight
    // even when the student has no grades of that type yet
    public static final GradedItem[] TYPES = {
            new Homework("", 0, false),
            new Quiz("", 0),
            new Exam("", 0),
            new Project("", 0)
    };

    private ArrayList<GradedItem> items;

    public Course() {
        items = new ArrayList<GradedItem>();
    }

    public void addItem(GradedItem item) {
        items.add(item);
    }

    public GradedItem removeItem(int index) {
        return items.remove(index);
    }

    public GradedItem getItem(int index) {
        return items.get(index);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    // capital letters don't matter, so "quiz 1" matches "Quiz 1"
    public boolean hasItem(String category, String name) {
        for (int i = 0; i < items.size(); i++) {
            GradedItem item = items.get(i);
            if (item.getCategory().equals(category) && item.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }

        return false;
    }

    // suggests an unused name like "Quiz 3"
    public String suggestName(String category) {
        int number = countInCategory(category) + 1;

        while (hasItem(category, category + " " + number)) {
            number++;
        }

        return category + " " + number;
    }

    public int countInCategory(String category) {
        int count = 0;

        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getCategory().equals(category)) {
                count++;
            }
        }

        return count;
    }

    // only call this when the category has at least one grade
    public double getCategoryAverage(String category) {
        double total = 0;
        int count = 0;

        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getCategory().equals(category)) {
                total += items.get(i).getEffectiveScore();
                count++;
            }
        }

        return total / count;
    }

    // every grade counts the same (what the starter program did)
    public double getSimpleAverage() {
        if (items.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (int i = 0; i < items.size(); i++) {
            total += items.get(i).getEffectiveScore();
        }

        return total / items.size();
    }

    // each category's average times its weight. categories with no grades yet
    // are left out and the other weights are scaled up so it's still out of 100%
    public double getWeightedAverage() {
        double weightedSum = 0;
        double weightUsed = 0;

        for (int i = 0; i < TYPES.length; i++) {
            String category = TYPES[i].getCategory();
            if (countInCategory(category) > 0) {
                weightedSum += TYPES[i].getWeight() * getCategoryAverage(category);
                weightUsed += TYPES[i].getWeight();
            }
        }

        if (weightUsed == 0) {
            return 0;
        }

        return weightedSum / weightUsed;
    }

    public boolean hasEmptyCategory() {
        for (int i = 0; i < TYPES.length; i++) {
            if (countInCategory(TYPES[i].getCategory()) == 0) {
                return true;
            }
        }

        return false;
    }

    public GradedItem getHighest() {
        GradedItem highest = items.get(0);

        for (int i = 1; i < items.size(); i++) {
            if (items.get(i).compareTo(highest) == 1) {
                highest = items.get(i);
            }
        }

        return highest;
    }

    public GradedItem getLowest() {
        GradedItem lowest = items.get(0);

        for (int i = 1; i < items.size(); i++) {
            if (items.get(i).compareTo(lowest) == -1) {
                lowest = items.get(i);
            }
        }

        return lowest;
    }

    // the category with the lowest average, or null if there are no grades
    public String getWeakestCategory() {
        String weakest = null;

        for (int i = 0; i < TYPES.length; i++) {
            String category = TYPES[i].getCategory();
            if (countInCategory(category) > 0) {
                if (weakest == null || getCategoryAverage(category) < getCategoryAverage(weakest)) {
                    weakest = category;
                }
            }
        }

        return weakest;
    }

    // freq[0] is how many A's, freq[1] is B's, ... freq[4] is F's
    public int[] getLetterFrequency() {
        int[] freq = new int[LETTERS.length];

        for (int i = 0; i < items.size(); i++) {
            String letter = getLetterGrade(items.get(i).getEffectiveScore());
            for (int j = 0; j < LETTERS.length; j++) {
                if (LETTERS[j].equals(letter)) {
                    freq[j]++;
                }
            }
        }

        return freq;
    }

    // the score needed on one more grade of this type to reach the target average.
    // over 100 means it can't be reached, 0 or less means it's already safe
    public double scoreNeeded(GradedItem type, double target) {
        double otherSum = 0;     // weighted points from the other categories
        double otherWeight = 0;  // total weight of the other categories with grades

        for (int i = 0; i < TYPES.length; i++) {
            String other = TYPES[i].getCategory();
            if (!other.equals(type.getCategory()) && countInCategory(other) > 0) {
                otherSum += TYPES[i].getWeight() * getCategoryAverage(other);
                otherWeight += TYPES[i].getWeight();
            }
        }

        int count = countInCategory(type.getCategory());
        double categoryTotal = 0;
        if (count > 0) {
            categoryTotal = getCategoryAverage(type.getCategory()) * count;
        }

        // solve (otherSum + weight * newAverage) / (otherWeight + weight) = target
        double newAverage = (target * (otherWeight + type.getWeight()) - otherSum) / type.getWeight();

        // then solve newAverage = (categoryTotal + needed) / (count + 1)
        return newAverage * (count + 1) - categoryTotal;
    }

    public static String getLetterGrade(double average) {
        if (average >= 90) {
            return "A";
        } else if (average >= 80) {
            return "B";
        } else if (average >= 70) {
            return "C";
        } else if (average >= 60) {
            return "D";
        } else {
            return "F";
        }
    }
}
