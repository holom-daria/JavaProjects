package org.example.DataAccess;


import java.sql.*;
import java.util.logging.Logger;
/**
 * Factory class for managing database connections.
 * Handles creation and safe closure of JDBC resources.
 */
public class ConnectionFactory {
    private static final Logger LOGGER = Logger.getLogger(ConnectionFactory.class.getName());
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DBURL = "jdbc:mysql://localhost:3306/warehousedb";
    private static final String USER = "root";
    private static final String PASS = "Scarpi12!Scarpi";

    private static ConnectionFactory singleInstance = new ConnectionFactory();

    /**
     * Gets a new {@link Connection} to the database.
     *
     * @return the database connection
     */
    private ConnectionFactory() {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private Connection createConnection() {
        Connection connection = null;
        try {
            connection = DriverManager.getConnection(DBURL, USER, PASS);
        } catch (SQLException e) {
            LOGGER.severe("Error creating database connection: " + e.getMessage());
        }
        return connection;
    }

    public static Connection getConnection() {
        return singleInstance.createConnection();
    }

    /**
     * Closes a {@link Connection} safely.
     *
     * @param connection the connection to close
     */
    public static void close(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                LOGGER.severe("Error closing connection: " + e.getMessage());
            }
        }
    }

    /**
     * Closes a {@link Statement} safely.
     *
     * @param statement the statement to close
     */
    public static void close(Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                LOGGER.severe("Error closing statement: " + e.getMessage());
            }
        }
    }

    /**
     * Closes a {@link ResultSet} safely.
     *
     * @param resultSet the result set to close
     */

    public static void close(ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                LOGGER.severe("Error closing result set: " + e.getMessage());
            }
        }
    }
}