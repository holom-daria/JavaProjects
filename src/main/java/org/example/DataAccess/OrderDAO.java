package org.example.DataAccess;

import org.example.DataModel.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for the Order entity.
 * Handles CRUD operations and custom queries for orders.
 */
public class OrderDAO extends AbstractDAO<Order> {
    private static final Logger LOGGER = Logger.getLogger(OrderDAO.class.getName());

    /**
     * @return SQL query for inserting a new order.
     */
    @Override
    public String INSERTq() {
        return "INSERT INTO orders (client_id, product_id, quantity) VALUES (?, ?, ?)";
    }

    /**
     * @return SQL query for updating an existing order.
     */
    @Override
    public String UPDATEq() {
        return "UPDATE orders SET client_id=?, product_id=?, quantity=? WHERE id=?";
    }

    /**
     * Finds all orders associated with a specific product ID.
     *
     * @param productId ID of the product.
     * @return List of matching orders.
     */
    public List<Order> ordersbyid(int productId) {
        List<Order> orders = new ArrayList<>();
        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT * FROM orders WHERE product_id = ?")
        ) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(new Order(
                            resultSet.getInt("id"),
                            resultSet.getInt("client_id"),
                            resultSet.getInt("product_id"),
                            resultSet.getInt("quantity")
                    ));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error finding orders by product", e);
        }
        return orders;
    }

    /**
     * Deletes all orders associated with a specific product.
     *
     * @param productId ID of the product.
     * @return true if any orders were deleted; false otherwise.
     */
    public boolean deleteORDERforprod(int productId) {
        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM orders WHERE product_id = ?")
        ) {
            statement.setInt(1, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error deleting product orders", e);
            return false;
        }
    }

    /**
     * Finds all orders associated with a specific client ID.
     *
     * @param clientId ID of the client.
     * @return List of matching orders.
     */
    public List<Order> orderByclientid(int clientId) {
        List<Order> orders = new ArrayList<>();
        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT * FROM orders WHERE client_id = ?")
        ) {
            statement.setInt(1, clientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(new Order(
                            resultSet.getInt("id"),
                            resultSet.getInt("client_id"),
                            resultSet.getInt("product_id"),
                            resultSet.getInt("quantity")
                    ));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error finding orders by client", e);
        }
        return orders;
    }

    /**
     * Deletes all orders associated with a specific client.
     *
     * @param clientId ID of the client.
     * @return true if any orders were deleted; false otherwise.
     */
    public boolean deleteorderforClient(int clientId) {
        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM orders WHERE client_id = ?")
        ) {
            statement.setInt(1, clientId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error deleting client orders", e);
            return false;
        }
    }

    /**
     * Inserts a new order into the database and sets its generated ID.
     *
     * @param order The Order object to insert.
     * @return true if the order was successfully inserted; false otherwise.
     */
    public boolean insertOrder(Order order) {
        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(INSERTq(), Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setInt(1, order.getClient_id());
            statement.setInt(2, order.getProduct_id());
            statement.setInt(3, order.getQuantity());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating order failed, no rows affected.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    order.setId(generatedKeys.getInt(1));
                    return true;
                } else {
                    throw new SQLException("Creating order failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting order", e);
            return false;
        }
    }

    /**
     * Retrieves all orders from the database.
     *
     * @return List of all orders.
     */
    public List<Order> allorders() {
        List<Order> orders = new ArrayList<>();
        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT * FROM orders");
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                orders.add(new Order(
                        resultSet.getInt("id"),
                        resultSet.getInt("client_id"),
                        resultSet.getInt("product_id"),
                        resultSet.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "OrderDAO:findAllOrders " + e.getMessage());
        }
        return orders;
    }
}
