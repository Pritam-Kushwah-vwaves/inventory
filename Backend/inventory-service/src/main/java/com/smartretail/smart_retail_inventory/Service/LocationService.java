package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Location;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Location operations.
 */
public interface LocationService {

    Location createLocation(Location location);

    Location updateLocation(Long id, Location location);

    Optional<Location> getLocationById(Long id);

    Optional<Location> getLocationByCode(String locationCode);

    List<Location> getAllLocations();

    List<Location> getActiveLocations();

    List<Location> getLocationsByType(Location.LocationType locationType);

    List<Location> getActiveStores();

    List<Location> getActiveWarehouses();

    void deleteLocation(Long id);

    boolean existsByLocationCode(String locationCode);
}
