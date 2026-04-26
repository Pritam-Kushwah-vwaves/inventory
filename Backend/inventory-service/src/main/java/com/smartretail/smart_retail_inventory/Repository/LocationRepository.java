package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Location entity operations.
 */
@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByLocationCode(String locationCode);

    List<Location> findByLocationType(Location.LocationType locationType);

    List<Location> findByActive(Boolean active);

    List<Location> findByLocationTypeAndActive(Location.LocationType locationType, Boolean active);

    List<Location> findByCity(String city);

    List<Location> findByState(String state);

    List<Location> findByCountry(String country);

    @Query("SELECT l FROM Location l WHERE l.locationType = 'STORE' AND l.active = true")
    List<Location> findAllActiveStores();

    @Query("SELECT l FROM Location l WHERE l.locationType = 'WAREHOUSE' AND l.active = true")
    List<Location> findAllActiveWarehouses();

    boolean existsByLocationCode(String locationCode);
}
