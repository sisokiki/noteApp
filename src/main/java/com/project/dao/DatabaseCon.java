package com.project.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseCon {
    private static final String URL = "jdbc:mysql://localhost:3306/note_app_db";
    private static final String USER = "root";
    private static final String PASSWORD = "sisokiki";
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL,USER,PASSWORD);
    }
}
