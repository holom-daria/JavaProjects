package org.example.DataAccess;

import org.example.DataModel.Bill;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
/**
 * Data Access Object for managing {@link Bill} records in the database.
 * Handles insertion and retrieval of bill records from the 'log' table.
 */
public class BillDAO {
    private static final Logger LOGGER = Logger.getLogger(BillDAO.class.getName());
    private static final String INSERT_BILL = "INSERT INTO log (order_id, client_id, product_id, quantity, total_price) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_ALL_BILLS = "SELECT * FROM log";
    /**
     * Inserts a new {@link Bill} record into the 'log' table.
     *
     * @param bill the bill to insert
     * @return true if insertion was successful, false otherwise
     */
    public boolean insertBill(Bill bill) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(INSERT_BILL);

            statement.setInt(1, bill.orderId());
            statement.setInt(2, bill.clientId());
            statement.setInt(3, bill.productId());
            statement.setInt(4, bill.quantity());
            statement.setDouble(5, bill.totalPrice());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "BillDAO:insertBill " + e.getMessage());
        } finally {
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return false;
    }
    /**
     * Retrieves all bill records from the 'log' table.
     *
     * @return a list of all {@link Bill} records
     */
    public List<Bill> allbills() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Bill> bills = new ArrayList<>();

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_BILLS);
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Bill bill = new Bill(
                        resultSet.getInt("order_id"),
                        resultSet.getInt("client_id"),
                        resultSet.getInt("product_id"),
                        resultSet.getInt("quantity"),
                        resultSet.getDouble("total_price")
                );
                bills.add(bill);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "BillDAO:findAllBills " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return bills;
    }
}