package org.example.BusinessLogic;

import org.example.DataAccess.BillDAO;
import org.example.DataAccess.OrderDAO;
import org.example.DataModel.Bill;
import org.example.DataModel.Order;
import org.example.DataModel.Product;
import java.util.List;

/**
 * Business Logic Layer for Order operations.
 * Handles business rules and operations related to orders.
 */
public class OrderBLL {
    private final OrderDAO orderDAO;
    private final ProductBLL productBLL;
    private final BillDAO billDAO;

    /**
     * Constructs a new OrderBLL instance.
     */
    public OrderBLL() {
        this.orderDAO = new OrderDAO();
        this.productBLL = new ProductBLL();
        this.billDAO = new BillDAO();
    }

    /**
     * Places a new order with validation and stock management.
     *
     * @param order The order to place
     * @return true if order was successfully placed, false otherwise
     * @throws IllegalArgumentException if product is not found
     * @throws IllegalStateException if insufficient stock or order creation fails
     */
    public boolean placeOrder(Order order) {
        try {
            // Verify product exists and has sufficient stock
            Product product = productBLL.prodbyid(order.getProduct_id());
            if (product == null) {
                throw new IllegalArgumentException("Product not found");
            }

            if (product.getStock() < order.getQuantity()) {
                throw new IllegalStateException(
                        String.format("Not enough stock. Available: %d", product.getStock())
                );
            }

            // Update product stock
            product.setStock(product.getStock() - order.getQuantity());
            productBLL.updateprod(product);

            // Create the order first
            boolean orderCreated = orderDAO.insertOrder(order);
            if (!orderCreated) {
                throw new IllegalStateException("Failed to create order");
            }

            // Generate and save bill
            double totalPrice = product.getPrice() * order.getQuantity();
            Bill bill = new Bill(
                    order.getId(),
                    order.getClient_id(),
                    order.getProduct_id(),
                    order.getQuantity(),
                    totalPrice
            );

            return billDAO.insertBill(bill);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all orders.
     *
     * @return List of all orders
     */
    public List<Order> findAllOrders() {
        return orderDAO.allorders();
    }

    /**
     * Finds orders by client ID.
     *
     * @param clientId The client ID to search for
     * @return List of orders for the specified client
     */
    public List<Order> findOrdersByClientId(int clientId) {
        return orderDAO.orderByclientid(clientId);
    }

    /**
     * Finds orders by product ID.
     *
     * @param productId The product ID to search for
     * @return List of orders for the specified product
     */
    public List<Order> findOrdersByProductId(int productId) {
        return orderDAO.ordersbyid(productId);
    }
}