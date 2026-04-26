package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Supplier entity operations.
 */
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findBySupplierCode(String supplierCode);

    List<Supplier> findByActive(Boolean active);

    @Query("SELECT s FROM Supplier s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(s.supplierCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(s.contactPerson) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Supplier> searchSuppliers(@Param("keyword") String keyword);

    @Query("SELECT s FROM Supplier s WHERE s.rating >= :minRating AND s.active = true " +
            "ORDER BY s.rating DESC")
    List<Supplier> findTopRatedSuppliers(@Param("minRating") Double minRating);

    @Query("SELECT s FROM Supplier s JOIN s.productSuppliers ps " +
            "WHERE ps.product.id = :productId AND ps.active = true")
    List<Supplier> findSuppliersByProduct(@Param("productId") Long productId);

    List<Supplier> findByCity(String city);

    List<Supplier> findByCountry(String country);

    boolean existsBySupplierCode(String supplierCode);
}