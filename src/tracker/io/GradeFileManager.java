package tracker.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import tracker.model.Course;
import tracker.model.GradedItem;
import tracker.model.Homework;
import tracker.model.InvalidGradeException;

// the save file has one grade per line, like:
//   Homework,HW 1,95.0,false
//   Exam,Midterm,88.0
public class GradeFileManager {
    public static final String DEFAULT_FILE = "data/grades.txt";

    public static int save(Course course, String fileName) throws IOException {
        // make the folder if it doesn't exist yet
        File file = new File(fileName);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        PrintWriter out = new PrintWriter(new FileWriter(file));
        for (int i = 0; i < course.size(); i++) {
            out.println(course.getItem(i).toFileLine());
        }
        out.close();

        return course.size();
    }

    // replaces the grades in course with the ones in the file. bad lines are
    // skipped and explained in errors, so one bad line doesn't stop the whole load
    public static int load(Course course, String fileName, ArrayList<String> errors) throws IOException {
        Course loaded = new Course();
        BufferedReader in = new BufferedReader(new FileReader(fileName));

        String line = in.readLine();
        int lineNumber = 1;
        while (line != null) {
            if (!line.trim().isEmpty()) {
                try {
                    loaded.addItem(parseLine(line));
                } catch (InvalidGradeException e) {
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }

            line = in.readLine();
            lineNumber++;
        }
        in.close();

        // only replace the current grades once the whole file was read
        course.clear();
        for (int i = 0; i < loaded.size(); i++) {
            course.addItem(loaded.getItem(i));
        }

        return loaded.size();
    }

    private static GradedItem parseLine(String line) throws InvalidGradeException {
        String[] parts = line.split(",");
        if (parts.length < 3) {
            throw new InvalidGradeException("\"" + line + "\" doesn't have a category, name, and score.");
        }

        String category = parts[0].trim();
        String name = parts[1].trim();
        double score;
        try {
            score = Double.parseDouble(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new InvalidGradeException("\"" + parts[2].trim() + "\" is not a number.");
        }

        GradedItem item = GradedItem.create(category, name, score);

        // homework lines have a fourth part: whether it was late
        if (item instanceof Homework && parts.length >= 4) {
            ((Homework) item).setLate(Boolean.parseBoolean(parts[3].trim()));
        }

        return item;
    }
}
