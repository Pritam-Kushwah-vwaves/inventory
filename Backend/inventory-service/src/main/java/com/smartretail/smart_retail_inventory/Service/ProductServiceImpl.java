package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Product;
import com.smartretail.smart_retail_inventory.ExceptionHandling.DuplicateResourceException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Product operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public Product createProduct(Product product) {
        log.info("Creating new product with SKU: {}", product.getSku());

        if (productRepository.existsBySku(product.getSku())) {
            throw new DuplicateResourceException("Product with SKU " + product.getSku() + " already exists");
        }

        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long id, Product product) {
        log.info("Updating product with ID: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        // Check SKU uniqueness if it's being changed
        if (!existingProduct.getSku().equals(product.getSku()) &&
                productRepository.existsBySku(product.getSku())) {
            throw new DuplicateResourceException("Product with SKU " + product.getSku() + " already exists");
        }

        // Update fields
        existingProduct.setSku(product.getSku());
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setCostPrice(product.getCostPrice());
        existingProduct.setUnit(product.getUnit());
        existingProduct.setReorderLevel(product.getReorderLevel());
        existingProduct.setReorderQuantity(product.getReorderQuantity());
        existingProduct.setImageUrl(product.getImageUrl());
        existingProduct.setBarcode(product.getBarcode());
        existingProduct.setWeight(product.getWeight());
        existingProduct.setDimensions(product.getDimensions());

        return productRepository.save(existingProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        log.debug("Fetching product with ID: {}", id);
        return productRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> getProductBySku(String sku) {
        log.debug("Fetching product with SKU: {}", sku);
        return productRepository.findBySku(sku);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        log.debug("Fetching all products");
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        log.debug("Fetching products by category: {}", category);
        return productRepository.findByCategory(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getActiveProducts() {
        log.debug("Fetching active products");
        return productRepository.findByActive(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String keyword) {
        log.debug("Searching products with keyword: {}", keyword);
        return productRepository.searchProducts(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getLowStockProductsByLocation(Long locationId) {
        log.debug("Fetching low stock products for location: {}", locationId);
        return productRepository.findLowStockProductsByLocation(locationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        log.debug("Fetching all product categories");
        return productRepository.findAllCategories();
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with ID: " + id);
        }

        productRepository.deleteById(id);
    }

    @Override
    public void activateProduct(Long id) {
        log.info("Activating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setActive(true);
        productRepository.save(product);
    }

    @Override
    public void deactivateProduct(Long id) {
        log.info("Deactivating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setActive(false);
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }
}
