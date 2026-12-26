package com.tracker;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens the JDBC connection. CHANGE the password to your MySQL password. */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/grade_tracker";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
