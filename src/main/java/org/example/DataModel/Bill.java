package org.example.DataModel;

/**
 * Represents a bill generated for an order.
 * This is an immutable record containing summary details for billing purposes.
 *
 * @param orderId     The ID of the order.
 * @param clientId    The ID of the client who placed the order.
 * @param productId   The ID of the product ordered.
 * @param quantity    The quantity of the product ordered.
 * @param totalPrice  The total price for the order.
 */
public record Bill(int orderId, int clientId, int productId, int quantity,
                   double totalPrice) {

    /**
     * Returns a formatted string representation of the bill.
     *
     * @return String containing bill details.
     */
    @Override
    public String toString() {
        return String.format("BILL: order #%d\n client id: %d\n product id: %d\n" +
                        "quantity: %d\n total Price: %.2f",
                orderId, clientId, productId, quantity, totalPrice);
    }
}
