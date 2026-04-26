package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Supplier;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Supplier operations.
 */
public interface SupplierService {

    Supplier createSupplier(Supplier supplier);

    Supplier updateSupplier(Long id, Supplier supplier);

    Optional<Supplier> getSupplierById(Long id);

    Optional<Supplier> getSupplierByCode(String supplierCode);

    List<Supplier> getAllSuppliers();

    List<Supplier> getActiveSuppliers();

    List<Supplier> searchSuppliers(String keyword);

    List<Supplier> getSuppliersByProduct(Long productId);

    void deleteSupplier(Long id);

    boolean existsBySupplierCode(String supplierCode);
}
