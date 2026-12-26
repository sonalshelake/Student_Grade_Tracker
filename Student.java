package com.tracker;

/** One student record. Fields are private (encapsulation) and read through getters. */
public class Student {
    private final int id;
    private final String name, rollNo, subject;
    private final double marks;

    public Student(int id, String name, String rollNo, String subject, double marks) {
        this.id = id;
        this.name = name;
        this.rollNo = rollNo;
        this.subject = subject;
        this.marks = marks;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getRollNo() { return rollNo; }
    public String getSubject() { return subject; }
    public double getMarks() { return marks; }

    /** Marks are out of 100, so marks equal the percentage. */
    public String getGrade() {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    /** Converts this object to JSON text for the browser. */
    public String toJson() {
        return "{\"id\":" + id + ",\"name\":" + quote(name) + ",\"rollNo\":" + quote(rollNo)
                + ",\"subject\":" + quote(subject) + ",\"marks\":" + marks
                + ",\"grade\":\"" + getGrade() + "\"}";
    }

    /** Puts quotes around text and escapes special characters. */
    public static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 32) out.append(' ');
            else out.append(c);
        }
        return out.append('"').toString();
    }
}
