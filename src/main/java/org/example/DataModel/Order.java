package org.example.DataModel;

/**
 * Represents a customer's order, including references to the client and product,
 * along with quantity information.
 */
public class Order {
    private int id;
    private int client_id;
    private int product_id;
    private int quantity;

    /**
     * Default constructor initializing all fields to default values (0).
     */
    public Order() {
        this.id = 0;
        this.client_id = 0;
        this.product_id = 0;
        this.quantity = 0;
    }

    /**
     * Constructs an order with the specified attributes.
     *
     * @param id         The order ID.
     * @param client_id  The ID of the client who placed the order.
     * @param product_id The ID of the product ordered.
     * @param quantity   The quantity of the product.
     */
    public Order(int id, int client_id, int product_id, int quantity) {
        this.id = id;
        this.client_id = client_id;
        this.product_id = product_id;
        this.quantity = quantity;
    }

    /**
     * Constructs an order using a selected client, product, and quantity.
     * The order ID will be set to the client's ID.
     *
     * @param selectedClient  The client placing the order.
     * @param selectedProduct The product being ordered.
     * @param orderQuantity   The quantity of the product.
     */
    public Order(Client selectedClient, Product selectedProduct, int orderQuantity) {
        this.id = selectedClient.getId();
        this.client_id = selectedClient.getId();
        this.product_id = selectedProduct.getId();
        this.quantity = orderQuantity;
    }

    /**
     * @return The order ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the order ID.
     *
     * @param id The new order ID.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return The client ID associated with the order.
     */
    public int getClient_id() {
        return client_id;
    }

    /**
     * Sets the client ID for the order.
     *
     * @param client_id The new client ID.
     */
    public void setClient_id(int client_id) {
        this.client_id = client_id;
    }

    /**
     * @return The product ID associated with the order.
     */
    public int getProduct_id() {
        return product_id;
    }

    /**
     * Sets the product ID for the order.
     *
     * @param product_id The new product ID.
     */
    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    /**
     * @return The quantity of the product ordered.
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity of the product in the order.
     *
     * @param quantity The new quantity.
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
