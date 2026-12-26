package com.tracker;

import java.util.ArrayList;

/** Calculations on the ArrayList of students. */
public class GradeService {

    /** Builds the JSON holding the statistics and all students. */
    public static String report(ArrayList<Student> students) {
        double total = 0, highest = 0, lowest = students.isEmpty() ? 0 : 100;
        int passed = 0;
        ArrayList<String> rows = new ArrayList<>();
        ArrayList<String> rolls = new ArrayList<>();

        for (Student s : students) {
            total += s.getMarks();
            highest = Math.max(highest, s.getMarks());
            lowest = Math.min(lowest, s.getMarks());
            if (s.getMarks() >= 40) passed++;
            if (!rolls.contains(s.getRollNo().toLowerCase())) rolls.add(s.getRollNo().toLowerCase());
            rows.add(s.toJson());
        }
        double average = students.isEmpty() ? 0 : total / students.size();

        return "{\"totalStudents\":" + rolls.size() + ",\"average\":" + average
                + ",\"highest\":" + highest + ",\"lowest\":" + lowest + ",\"passed\":" + passed
                + ",\"failed\":" + (students.size() - passed)
                + ",\"students\":[" + String.join(",", rows) + "]}";
    }
}
