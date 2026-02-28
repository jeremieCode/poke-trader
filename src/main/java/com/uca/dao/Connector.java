package com.uca.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connector {

    private static final String url = "jdbc:h2:~/pokemon_db";
    private static final String user = "sa";
    private static final String passwd = "";

    private static final ThreadLocal<Connection> threadLocal = new ThreadLocal<>();

    private Connector() {
    }

    public static Connection getInstance() {
        Connection conn = threadLocal.get();
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(url, user, passwd);
                threadLocal.set(conn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to establish database connection.", e);
        }
        return conn;
    }
}
