package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Location;
import com.smartretail.smart_retail_inventory.controller.LocationController;
import com.smartretail.smart_retail_inventory.Service.LocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Location (stores and warehouses) management.
 */
@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Location Management", description = "APIs for managing stores and warehouses")
@CrossOrigin(origins = "*")
public class LocationControllerImpl implements LocationController {

    private final LocationService locationService;

    @Override
    public ResponseEntity<Location> createLocation(Location location) {
        log.info("REST request to create location: {}", location.getLocationCode());
        Location created = locationService.createLocation(location);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Location> updateLocation(Long id, Location location) {
        log.info("REST request to update location with ID: {}", id);
        Location updated = locationService.updateLocation(id, location);
        return ResponseEntity.ok(updated);
    }

    @Override
    public ResponseEntity<Location> getLocationById(Long id) {
        return locationService.getLocationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Location> getLocationByCode(String locationCode) {
        return locationService.getLocationByCode(locationCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Location>> getAllLocations() {
        List<Location> locations = locationService.getAllLocations();
        return ResponseEntity.ok(locations);
    }

    @Override
    public ResponseEntity<List<Location>> getActiveLocations() {
        List<Location> locations = locationService.getActiveLocations();
        return ResponseEntity.ok(locations);
    }

    @Override
    public ResponseEntity<List<Location>> getLocationsByType(Location.LocationType type) {
        List<Location> locations = locationService.getLocationsByType(type);
        return ResponseEntity.ok(locations);
    }

    @Override
    public ResponseEntity<List<Location>> getActiveStores() {
        List<Location> locations = locationService.getActiveStores();
        return ResponseEntity.ok(locations);
    }

    @Override
    public ResponseEntity<List<Location>> getActiveWarehouses() {
        List<Location> locations = locationService.getActiveWarehouses();
        return ResponseEntity.ok(locations);
    }

    @Override
    public ResponseEntity<Void> deleteLocation(Long id) {
        locationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }
}
