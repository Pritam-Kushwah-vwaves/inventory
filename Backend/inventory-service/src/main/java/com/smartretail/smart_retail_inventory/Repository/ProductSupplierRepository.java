package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.ProductSupplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ProductSupplier entity operations.
 */
@Repository
public interface ProductSupplierRepository extends JpaRepository<ProductSupplier, Long> {

    List<ProductSupplier> findByProduct_Id(Long productId);

    List<ProductSupplier> findBySupplier_Id(Long supplierId);

    Optional<ProductSupplier> findByProduct_IdAndSupplier_Id(Long productId, Long supplierId);

    @Query("SELECT ps FROM ProductSupplier ps " +
            "WHERE ps.product.id = :productId AND ps.active = true")
    List<ProductSupplier> findActiveSuppliersByProduct(@Param("productId") Long productId);

    @Query("SELECT ps FROM ProductSupplier ps " +
            "WHERE ps.supplier.id = :supplierId AND ps.active = true")
    List<ProductSupplier> findActiveProductsBySupplier(@Param("supplierId") Long supplierId);

    @Query("SELECT ps FROM ProductSupplier ps " +
            "WHERE ps.product.id = :productId AND ps.preferred = true AND ps.active = true")
    Optional<ProductSupplier> findPreferredSupplierForProduct(@Param("productId") Long productId);

    @Query("SELECT COUNT(ps) FROM ProductSupplier ps " +
            "WHERE ps.supplier.id = :supplierId AND ps.active = true")
    Long countProductsBySupplier(@Param("supplierId") Long supplierId);
}
