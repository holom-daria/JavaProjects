package org.example.DataModel;

/**
 * Represents a product available for sale, including name, price, and stock quantity.
 */
public class Product {
    private int id;
    private String name;
    private int price;
    private int stock;

    /**
     * Constructs a product with specified attributes.
     *
     * @param id    The product ID.
     * @param name  The product name.
     * @param price The price per unit.
     * @param stock The available stock quantity.
     */
    public Product(int id, String name, int price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /**
     * Default constructor initializing all fields to default values.
     */
    public Product() {
        this.id = 0;
        this.name = "";
        this.price = 0;
        this.stock = 0;
    }

    /**
     * @return The product ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the product ID.
     *
     * @param id The new product ID.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return The product name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the product name.
     *
     * @param name The new product name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return The product price per unit.
     */
    public int getPrice() {
        return price;
    }

    /**
     * Sets the product price.
     *
     * @param price The new price.
     */
    public void setPrice(int price) {
        this.price = price;
    }

    /**
     * @return The available stock quantity.
     */
    public int getStock() {
        return stock;
    }

    /**
     * Sets the available stock quantity.
     *
     * @param stock The new stock value.
     */
    public void setStock(int stock) {
        this.stock = stock;
    }

    /**
     * Returns a string representation of the product including name, price, and stock.
     *
     * @return Formatted product details.
     */
    @Override
    public String toString() {
        return String.format("%s-%d lei (%d in stock)", name, price, stock);
    }
}
