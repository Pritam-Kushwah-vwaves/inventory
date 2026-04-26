package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Product Management", description = "APIs for managing products")
@CrossOrigin(origins = "*")
public interface ProductController {

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product);

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id,
                                          @Valid @RequestBody Product product);

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Product> getProductById(@PathVariable Long id);

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU")
    public ResponseEntity<Product> getProductBySku(@PathVariable String sku);

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<List<Product>> getAllProducts();

    @GetMapping("/active")
    @Operation(summary = "Get all active products")
    public ResponseEntity<List<Product>> getActiveProducts();

    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category);

    @GetMapping("/search")
    @Operation(summary = "Search products by keyword")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword);

    @GetMapping("/low-stock/{locationId}")
    @Operation(summary = "Get low stock products by location")
    public ResponseEntity<List<Product>> getLowStockProductsByLocation(@PathVariable Long locationId);

    @GetMapping("/categories")
    @Operation(summary = "Get all product categories")
    public ResponseEntity<List<String>> getAllCategories();

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate a product")
    public ResponseEntity<Void> activateProduct(@PathVariable Long id);

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a product")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id);

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id);
}