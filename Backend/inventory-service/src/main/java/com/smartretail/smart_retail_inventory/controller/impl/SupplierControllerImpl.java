package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Supplier;
import com.smartretail.smart_retail_inventory.controller.SupplierController;
import com.smartretail.smart_retail_inventory.Service.SupplierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Supplier management.
 */
@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Supplier Management", description = "APIs for managing suppliers and procurement")
@CrossOrigin(origins = "*")
public class SupplierControllerImpl implements SupplierController {

    private final SupplierService supplierService;

    @Override
    public ResponseEntity<Supplier> createSupplier(Supplier supplier) {
        log.info("REST request to create supplier: {}", supplier.getSupplierCode());
        Supplier created = supplierService.createSupplier(supplier);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Supplier> updateSupplier(Long id, Supplier supplier) {
        log.info("REST request to update supplier with ID: {}", id);
        Supplier updated = supplierService.updateSupplier(id, supplier);
        return ResponseEntity.ok(updated);
    }

    @Override
    public ResponseEntity<Supplier> getSupplierById(Long id) {
        return supplierService.getSupplierById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Supplier> getSupplierByCode(String supplierCode) {
        return supplierService.getSupplierByCode(supplierCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Supplier>> getAllSuppliers() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        return ResponseEntity.ok(suppliers);
    }

    @Override
    public ResponseEntity<List<Supplier>> getActiveSuppliers() {
        List<Supplier> suppliers = supplierService.getActiveSuppliers();
        return ResponseEntity.ok(suppliers);
    }

    @Override
    public ResponseEntity<List<Supplier>> searchSuppliers(String keyword) {
        List<Supplier> suppliers = supplierService.searchSuppliers(keyword);
        return ResponseEntity.ok(suppliers);
    }

    @Override
    public ResponseEntity<List<Supplier>> getSuppliersByProduct(Long productId) {
        List<Supplier> suppliers = supplierService.getSuppliersByProduct(productId);
        return ResponseEntity.ok(suppliers);
    }

    @Override
    public ResponseEntity<Void> deleteSupplier(Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.noContent().build();
    }
}
