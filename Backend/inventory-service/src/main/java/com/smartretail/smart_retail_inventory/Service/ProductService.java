package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Product operations.
 */
public interface ProductService {

    Product createProduct(Product product);

    Product updateProduct(Long id, Product product);

    Optional<Product> getProductById(Long id);

    Optional<Product> getProductBySku(String sku);

    List<Product> getAllProducts();

    List<Product> getProductsByCategory(String category);

    List<Product> getActiveProducts();

    List<Product> searchProducts(String keyword);

    List<Product> getLowStockProductsByLocation(Long locationId);

    List<String> getAllCategories();

    void deleteProduct(Long id);

    void activateProduct(Long id);

    void deactivateProduct(Long id);

    boolean existsBySku(String sku);
}
