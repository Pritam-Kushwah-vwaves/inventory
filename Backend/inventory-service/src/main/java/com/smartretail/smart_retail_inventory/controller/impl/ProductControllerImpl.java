package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Product;
import com.smartretail.smart_retail_inventory.Service.ProductService;
import com.smartretail.smart_retail_inventory.controller.ProductController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Product management.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing products")
@CrossOrigin(origins = "*")
public class ProductControllerImpl implements ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product")
    @Override
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        log.info("REST request to create product: {}", product != null ? product.getName() : "null");
        Product createdProduct = productService.createProduct(product);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    @Override
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {
        log.info("REST request to update product with ID: {}", id);
        Product updatedProduct = productService.updateProduct(id, product);
        return ResponseEntity.ok(updatedProduct);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @Override
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        log.info("REST request to get product by ID: {}", id);
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU")
    @Override
    public ResponseEntity<Product> getProductBySku(@PathVariable String sku) {
        log.info("REST request to get product by SKU: {}", sku);
        return productService.getProductBySku(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Get all products")
    @Override
    public ResponseEntity<List<Product>> getAllProducts() {
        log.info("REST request to get all products");
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active products")
    @Override
    public ResponseEntity<List<Product>> getActiveProducts() {
        log.info("REST request to get active products");
        List<Product> products = productService.getActiveProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category")
    @Override
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        log.info("REST request to get products by category: {}", category);
        List<Product> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by keyword")
    @Override
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword) {
        log.info("REST request to search products with keyword: {}", keyword);
        List<Product> products = productService.searchProducts(keyword);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/low-stock/{locationId}")
    @Operation(summary = "Get low stock products by location")
    @Override
    public ResponseEntity<List<Product>> getLowStockProductsByLocation(@PathVariable Long locationId) {
        log.info("REST request to get low stock products for location: {}", locationId);
        List<Product> products = productService.getLowStockProductsByLocation(locationId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all product categories")
    @Override
    public ResponseEntity<List<String>> getAllCategories() {
        log.info("REST request to get all categories");
        List<String> categories = productService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate a product")
    @Override
    public ResponseEntity<Void> activateProduct(@PathVariable Long id) {
        log.info("REST request to activate product with ID: {}", id);
        productService.activateProduct(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a product")
    @Override
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id) {
        log.info("REST request to deactivate product with ID: {}", id);
        productService.deactivateProduct(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")    
    @Override
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("REST request to delete product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
