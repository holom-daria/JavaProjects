package org.example.BusinessLogic;

import org.example.DataAccess.OrderDAO;
import org.example.DataAccess.ProductDAO;
import org.example.DataModel.Product;
import java.util.List;

/**
 * Business Logic Layer for Product operations.
 * Handles business rules and operations related to products.
 */
public class ProductBLL {
    private final ProductDAO productDAO;

    /**
     * Constructs a new ProductBLL instance.
     */
    public ProductBLL() {
        this.productDAO = new ProductDAO();
    }

    /**
     * Retrieves a product by ID.
     *
     * @param id The ID of the product to find
     * @return The found product, or null if not found
     */
    public Product prodbyid(int id) {
        return productDAO.findbyid(id);
    }

    /**
     * Retrieves all products.
     *
     * @return List of all products
     */
    public List<Product> allprod() {
        return productDAO.findall();
    }

    /**
     * Inserts a new product.
     *
     * @param product The product to insert
     * @return The inserted product with generated ID
     */
    public Product insertprod(Product product) {
        return productDAO.insert(product);
    }

    /**
     * Updates an existing product.
     *
     * @param product The product with updated information
     * @return The updated product
     */
    public Product updateprod(Product product) {
        return productDAO.update(product);
    }

    /**
     * Deletes a product by ID.
     *
     * @param id The ID of the product to delete
     * @param deleteOrders Whether to also delete associated orders
     * @return true if deletion was successful, false otherwise
     * @throws IllegalStateException if product has orders and deleteOrders is false
     */
    public boolean deleteprod(int id, boolean deleteOrders) {
        OrderDAO orderDAO = new OrderDAO();

        if (deleteOrders) {
            orderDAO.deleteORDERforprod(id);
        } else if (!orderDAO.ordersbyid(id).isEmpty()) {
            throw new IllegalStateException("product has orders");
        }

        return productDAO.delete(id);
    }

    /**
     * Finds products with stock below a specified threshold.
     *
     * @param threshold The stock threshold
     * @return List of products with stock below threshold
     */
    public List<Product> findUnderStockProducts(int threshold) {
        return productDAO.prodUnderstock(threshold);
    }
}