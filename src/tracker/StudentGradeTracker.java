package tracker;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Scanner;

import tracker.io.GradeFileManager;
import tracker.io.InputHelper;
import tracker.model.Course;
import tracker.model.GradedItem;
import tracker.model.Homework;
import tracker.model.InvalidGradeException;

public class StudentGradeTracker {
    public static final int EXIT_CHOICE = 9;

    private Course course;
    private InputHelper input;
    private boolean unsavedChanges;

    private DecimalFormat oneDecimal;   // 95.0
    private DecimalFormat twoDecimals;  // 82.60
    private NumberFormat percent;       // 0.20 -> 20%

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        StudentGradeTracker tracker = new StudentGradeTracker(new InputHelper(scanner));
        tracker.run();
    }

    public StudentGradeTracker(InputHelper input) {
        this.course = new Course();
        this.input = input;
        this.unsavedChanges = false;

        // DecimalFormat rounds .5 to the nearest even digit by default (81.125 -> 81.12),
        // so switch it to normal rounding (81.125 -> 81.13)
        this.oneDecimal = new DecimalFormat("0.0");
        this.oneDecimal.setRoundingMode(RoundingMode.HALF_UP);
        this.twoDecimals = new DecimalFormat("0.00");
        this.twoDecimals.setRoundingMode(RoundingMode.HALF_UP);
        this.percent = NumberFormat.getPercentInstance();
    }

    public void run() {
        System.out.println("Welcome to the Student Grade Tracker!");
        System.out.println("Track homework, quizzes, exams, and projects, and see your weighted grade.");

        int choice = 0;
        while (choice != EXIT_CHOICE) {
            displayMenu();
            choice = input.readInt("Enter your choice (1-9): ", 1, EXIT_CHOICE);
            System.out.println();

            switch (choice) {
                case 1 -> addGrade();
                case 2 -> viewGrades();
                case 3 -> showAverage();
                case 4 -> showStatistics();
                case 5 -> editOrRemoveGrade();
                case 6 -> whatDoINeed();
                case 7 -> saveGrades();
                case 8 -> loadGrades();
                case EXIT_CHOICE -> exitProgram();
            }
        }
    }

    private void displayMenu() {
        System.out.println();
        System.out.println("===== STUDENT GRADE TRACKER =====");
        System.out.println("1. Add a grade");
        System.out.println("2. View all grades");
        System.out.println("3. Calculate average");
        System.out.println("4. Grade statistics");
        System.out.println("5. Edit or remove a grade");
        System.out.println("6. What do I need? (target grade calculator)");
        System.out.println("7. Save grades to file");
        System.out.println("8. Load grades from file");
        System.out.println("9. Exit");
    }

    private void addGrade() {
        System.out.println("--- Add a Grade ---");
        String category = chooseType("What type of grade is it?").getCategory();

        String defaultName = course.suggestName(category);
        String prompt = "Name (press Enter for \"" + defaultName + "\"): ";
        String name = input.readName(prompt, defaultName);
        while (course.hasItem(category, name)) {
            System.out.println("  Error: you already have a " + category + " named \"" + name + "\".");
            name = input.readName(prompt, defaultName);
        }

        double score = input.readDouble("Score (0-100): ", GradedItem.MIN_SCORE, GradedItem.MAX_SCORE);

        GradedItem item;
        try {
            item = GradedItem.create(category, name, score);
        } catch (InvalidGradeException e) {
            // readDouble already checked the score, so this shouldn't happen
            System.out.println("Error: " + e.getMessage());
            return;
        }

        if (item instanceof Homework) {
            ((Homework) item).setLate(input.readYesNo("Was it turned in late? (y/n): "));
        }

        course.addItem(item);
        unsavedChanges = true;
        System.out.println("Added " + item + ".");
    }

    // lists each type of grade with its weight and returns the one the user picks
    private GradedItem chooseType(String question) {
        System.out.println(question);
        for (int i = 0; i < Course.TYPES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + padRight(Course.TYPES[i].getCategory(), 9)
                    + " (" + percent.format(Course.TYPES[i].getWeight()) + " of final grade)");
        }

        int pick = input.readInt("Choose 1-" + Course.TYPES.length + ": ", 1, Course.TYPES.length);
        return Course.TYPES[pick - 1];
    }

    private void viewGrades() {
        System.out.println("--- All Grades ---");
        if (course.isEmpty()) {
            System.out.println("No grades entered yet. Choose option 1 to add one.");
            return;
        }

        printGradeTable();
        System.out.println("Total grades: " + course.size());
    }

    // used by both View and Edit/Remove
    private void printGradeTable() {
        System.out.println(padRight("#", 4) + " " + padRight("Category", 9) + " "
                + padRight("Name", 20) + " " + padLeft("Score", 6));
        System.out.println("-------------------------------------------");

        for (int i = 0; i < course.size(); i++) {
            GradedItem item = course.getItem(i);
            String row = padRight((i + 1) + ".", 4) + " " + padRight(item.getCategory(), 9) + " "
                    + padRight(item.getName(), 20) + " " + padLeft(oneDecimal.format(item.getScore()), 6);
            if (!item.getNote().isEmpty()) {
                row += "   (" + item.getNote() + ")";
            }
            System.out.println(row);
        }
    }

    // adds spaces after text until it's width characters long, so columns line up
    private String padRight(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result += " ";
        }

        return result;
    }

    // adds spaces before text until it's width characters long (for numbers)
    private String padLeft(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = " " + result;
        }

        return result;
    }

    private void showAverage() {
        System.out.println("--- Your Average ---");
        if (course.isEmpty()) {
            System.out.println("No grades entered yet. Add some grades first.");
            return;
        }

        System.out.println("Category breakdown:");
        printCategoryAverages();
        System.out.println();

        double weighted = course.getWeightedAverage();
        System.out.println("Simple average (every grade counts equally): "
                + twoDecimals.format(course.getSimpleAverage()) + "%");
        System.out.println("Your average is: " + twoDecimals.format(weighted) + "% (weighted by category)");
        System.out.println("Your letter grade is: " + Course.getLetterGrade(weighted));

        if (course.hasEmptyCategory()) {
            System.out.println("Note: categories with no grades are left out, and the other");
            System.out.println("      weights are scaled up so they still add up to 100%.");
        }
    }

    // one line per category with its weight and average (used by Average and Statistics)
    private void printCategoryAverages() {
        for (int i = 0; i < Course.TYPES.length; i++) {
            String category = Course.TYPES[i].getCategory();
            String label = "  " + padRight(category, 9) + " (" + percent.format(Course.TYPES[i].getWeight()) + "): ";
            int count = course.countInCategory(category);

            if (count == 0) {
                System.out.println(label + " no grades yet");
            } else {
                String average = padLeft(twoDecimals.format(course.getCategoryAverage(category)), 6);
                System.out.println(label + average + "%  from " + count + " grade" + (count == 1 ? "" : "s"));
            }
        }
    }

    private void showStatistics() {
        System.out.println("--- Grade Statistics ---");
        if (course.isEmpty()) {
            System.out.println("No grades entered yet. Add some grades first.");
            return;
        }

        GradedItem highest = course.getHighest();
        GradedItem lowest = course.getLowest();
        System.out.println("Highest grade: " + oneDecimal.format(highest.getEffectiveScore())
                + "  (" + highest.getCategory() + " - " + highest.getName() + ")");
        System.out.println("Lowest grade:  " + oneDecimal.format(lowest.getEffectiveScore())
                + "  (" + lowest.getCategory() + " - " + lowest.getName() + ")");
        System.out.println("Range:         "
                + oneDecimal.format(highest.getEffectiveScore() - lowest.getEffectiveScore()) + " points");
        System.out.println();

        System.out.println("Category averages:");
        printCategoryAverages();
        System.out.println();

        System.out.println("Letter grade distribution:");
        int[] freq = course.getLetterFrequency();
        for (int i = 0; i < Course.LETTERS.length; i++) {
            System.out.println("  " + Course.LETTERS[i] + " | " + padRight("*".repeat(freq[i]), 10)
                    + " (" + freq[i] + ")");
        }
        System.out.println();

        String weakest = course.getWeakestCategory();
        System.out.println("Weakest category: " + weakest + " (" + twoDecimals.format(course.getCategoryAverage(weakest))
                + "% average). Focus here to raise your grade.");
    }

    private void editOrRemoveGrade() {
        System.out.println("--- Edit or Remove a Grade ---");
        if (course.isEmpty()) {
            System.out.println("There are no grades to edit yet.");
            return;
        }

        printGradeTable();
        int number = input.readInt("Which grade? (enter its #, or 0 to cancel): ", 0, course.size());
        if (number == 0) {
            System.out.println("Cancelled.");
            return;
        }

        GradedItem item = course.getItem(number - 1);
        System.out.println("Selected: " + item.getCategory() + " \"" + item.getName() + "\"");
        System.out.println("  1. Change the score");
        System.out.println("  2. Rename it");
        System.out.println("  3. Remove it");
        System.out.println("  4. Cancel");
        int action = input.readInt("Choose 1-4: ", 1, 4);

        switch (action) {
            case 1 -> {
                double oldScore = item.getScore();
                item.setScore(input.readDouble("New score (0-100): ", GradedItem.MIN_SCORE, GradedItem.MAX_SCORE));
                unsavedChanges = true;
                System.out.println("Score changed from " + oldScore + " to " + item.getScore() + ".");

                // homework can also have its late status fixed
                if (item instanceof Homework) {
                    Homework homework = (Homework) item;
                    homework.setLate(input.readYesNo("Was it turned in late? (y/n): "));
                    System.out.println("Now counts as " + homework.getEffectiveScore() + ".");
                }
            }
            case 2 -> {
                String newName = input.readName("New name: ", item.getName());
                if (!newName.equalsIgnoreCase(item.getName()) && course.hasItem(item.getCategory(), newName)) {
                    System.out.println("Error: you already have a " + item.getCategory() + " named \""
                            + newName + "\". Nothing was renamed.");
                } else {
                    item.setName(newName);
                    unsavedChanges = true;
                    System.out.println("Renamed to \"" + newName + "\".");
                }
            }
            case 3 -> {
                if (input.readYesNo("Remove \"" + item.getName() + "\"? This can't be undone. (y/n): ")) {
                    course.removeItem(number - 1);
                    unsavedChanges = true;
                    System.out.println("Grade removed.");
                } else {
                    System.out.println("Nothing was removed.");
                }
            }
            default -> System.out.println("Cancelled.");
        }
    }

    private void whatDoINeed() {
        System.out.println("--- What Do I Need? ---");
        System.out.println("Find the score you need on your next assignment to reach a target grade.");
        double target = input.readDouble("Target average (0-100, e.g. 90 for an A): ", 0, 100);
        GradedItem type = chooseType("What type is your next assignment?");
        String category = type.getCategory();

        double needed = course.scoreNeeded(type, target);
        String goal = twoDecimals.format(target) + "% (" + Course.getLetterGrade(target) + ")";

        if (needed > GradedItem.MAX_SCORE) {
            System.out.println("You would need " + twoDecimals.format(needed) + " on your next " + category
                    + " to reach " + goal + ".");
            System.out.println("That's above 100, so this target can't be reached with one more "
                    + category.toLowerCase() + ".");
        } else if (needed <= GradedItem.MIN_SCORE) {
            System.out.println("Good news: you'll stay at or above " + goal
                    + " even with a 0 on your next " + category + ".");
        } else {
            System.out.println("To reach " + goal + ", you need at least " + twoDecimals.format(needed)
                    + " on your next " + category + ".");
        }
    }

    private void saveGrades() {
        System.out.println("--- Save Grades ---");
        if (course.isEmpty()) {
            System.out.println("There are no grades to save yet.");
            return;
        }

        String fileName = askFileName();
        try {
            int saved = GradeFileManager.save(course, fileName);
            unsavedChanges = false;
            System.out.println("Saved " + saved + " grade(s) to " + fileName + ".");
        } catch (IOException e) {
            System.out.println("Error: could not save to \"" + fileName + "\". " + e.getMessage());
        }
    }

    private void loadGrades() {
        System.out.println("--- Load Grades ---");
        if (unsavedChanges && !course.isEmpty()) {
            if (!input.readYesNo("Loading will replace your current unsaved grades. Continue? (y/n): ")) {
                System.out.println("Load cancelled.");
                return;
            }
        }

        String fileName = askFileName();
        ArrayList<String> errors = new ArrayList<String>();
        try {
            int loaded = GradeFileManager.load(course, fileName, errors);
            unsavedChanges = false;
            System.out.println("Loaded " + loaded + " grade(s) from " + fileName + ".");

            if (!errors.isEmpty()) {
                System.out.println("Skipped " + errors.size() + " line(s) that weren't in the right format:");
                for (int i = 0; i < errors.size(); i++) {
                    System.out.println("  Error: " + errors.get(i));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: file \"" + fileName + "\" was not found. Nothing was loaded.");
        } catch (IOException e) {
            System.out.println("Error: could not read \"" + fileName + "\". " + e.getMessage());
        }
    }

    // pressing Enter uses the default file
    private String askFileName() {
        String fileName = input.readLine("File name (press Enter for " + GradeFileManager.DEFAULT_FILE + "): ");
        if (fileName.isEmpty()) {
            return GradeFileManager.DEFAULT_FILE;
        }

        return fileName;
    }

    private void exitProgram() {
        if (unsavedChanges) {
            if (input.readYesNo("You have unsaved changes. Save before exiting? (y/n): ")) {
                saveGrades();
            }
        }

        System.out.println("Goodbye!");
    }
}
