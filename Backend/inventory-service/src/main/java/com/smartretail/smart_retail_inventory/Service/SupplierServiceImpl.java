package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Supplier;
import com.smartretail.smart_retail_inventory.ExceptionHandling.DuplicateResourceException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.Repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Supplier operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    @Override
    public Supplier createSupplier(Supplier supplier) {
        log.info("Creating supplier with code: {}", supplier.getSupplierCode());
        if (supplierRepository.existsBySupplierCode(supplier.getSupplierCode())) {
            throw new DuplicateResourceException("Supplier with code " + supplier.getSupplierCode() + " already exists");
        }
        return supplierRepository.save(supplier);
    }

    @Override
    public Supplier updateSupplier(Long id, Supplier supplier) {
        log.info("Updating supplier with ID: {}", id);
        Supplier existing = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with ID: " + id));
        if (!existing.getSupplierCode().equals(supplier.getSupplierCode())
                && supplierRepository.existsBySupplierCode(supplier.getSupplierCode())) {
            throw new DuplicateResourceException("Supplier with code " + supplier.getSupplierCode() + " already exists");
        }
        existing.setSupplierCode(supplier.getSupplierCode());
        existing.setName(supplier.getName());
        existing.setContactPerson(supplier.getContactPerson());
        existing.setEmail(supplier.getEmail());
        existing.setPhone(supplier.getPhone());
        existing.setAlternatePhone(supplier.getAlternatePhone());
        existing.setAddress(supplier.getAddress());
        existing.setCity(supplier.getCity());
        existing.setState(supplier.getState());
        existing.setPinCode(supplier.getPinCode());
        existing.setCountry(supplier.getCountry());
        existing.setTaxId(supplier.getTaxId());
        existing.setPaymentTerms(supplier.getPaymentTerms());
        existing.setActive(supplier.getActive());
        existing.setRating(supplier.getRating());
        existing.setNotes(supplier.getNotes());
        return supplierRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierById(Long id) {
        return supplierRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierByCode(String supplierCode) {
        return supplierRepository.findBySupplierCode(supplierCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Supplier> getActiveSuppliers() {
        return supplierRepository.findByActive(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Supplier> searchSuppliers(String keyword) {
        return supplierRepository.searchSuppliers(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Supplier> getSuppliersByProduct(Long productId) {
        return supplierRepository.findSuppliersByProduct(productId);
    }

    @Override
    public void deleteSupplier(Long id) {
        log.info("Deleting supplier with ID: {}", id);
        if (!supplierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supplier not found with ID: " + id);
        }
        supplierRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySupplierCode(String supplierCode) {
        return supplierRepository.existsBySupplierCode(supplierCode);
    }
}
