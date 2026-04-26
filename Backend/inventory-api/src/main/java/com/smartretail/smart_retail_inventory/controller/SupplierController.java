package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Supplier;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface SupplierController {

    @PostMapping
    @Operation(summary = "Create a new supplier")
    ResponseEntity<Supplier> createSupplier(@Valid @RequestBody Supplier supplier);

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing supplier")
    ResponseEntity<Supplier> updateSupplier(@PathVariable Long id,
                                            @Valid @RequestBody Supplier supplier);

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID")
    ResponseEntity<Supplier> getSupplierById(@PathVariable Long id);

    @GetMapping("/code/{supplierCode}")
    @Operation(summary = "Get supplier by code")
    ResponseEntity<Supplier> getSupplierByCode(@PathVariable String supplierCode);

    @GetMapping
    @Operation(summary = "Get all suppliers")
    ResponseEntity<List<Supplier>> getAllSuppliers();

    @GetMapping("/active")
    @Operation(summary = "Get all active suppliers")
    ResponseEntity<List<Supplier>> getActiveSuppliers();

    @GetMapping("/search")
    @Operation(summary = "Search suppliers by keyword")
    ResponseEntity<List<Supplier>> searchSuppliers(@RequestParam String keyword);

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get suppliers that supply a product")
    ResponseEntity<List<Supplier>> getSuppliersByProduct(@PathVariable Long productId);

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a supplier")
    ResponseEntity<Void> deleteSupplier(@PathVariable Long id);
}