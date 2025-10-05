package org.example.DataAccess;

import org.example.DataModel.Product;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Data Access Object for the Product entity.
 * Provides product-specific queries in addition to inherited CRUD operations.
 */
public class ProductDAO extends AbstractDAO<Product> {

    /**
     * Retrieves a list of products with stock below the specified threshold.
     *
     * @param threshold Stock threshold for filtering products.
     * @return List of understocked products.
     */
    public List<Product> prodUnderstock(int threshold) {
        return findall().stream()
                .filter(product -> product.getStock() < threshold)
                .collect(Collectors.toList());
    }
}
