package com.tracker;

import java.sql.*;
import java.util.ArrayList;

/** All SQL lives here. PreparedStatement protects against SQL injection. */
public class StudentDAO {

    /** Returns every student in an ArrayList. */
    public ArrayList<Student> findAll() throws SQLException {
        ArrayList<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM students ORDER BY roll_no");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(rs.getInt("id"), rs.getString("name"), rs.getString("roll_no"),
                        rs.getString("subject"), rs.getDouble("marks")));
            }
        }
        return list;
    }

    /** Adds a new student when id is 0, otherwise updates that student. */
    public void save(Student s) throws SQLException {
        String sql = s.getId() == 0
                ? "INSERT INTO students (name, roll_no, subject, marks) VALUES (?,?,?,?)"
                : "UPDATE students SET name=?, roll_no=?, subject=?, marks=? WHERE id=?";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getRollNo());
            ps.setString(3, s.getSubject());
            ps.setDouble(4, s.getMarks());
            if (s.getId() != 0) ps.setInt(5, s.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
