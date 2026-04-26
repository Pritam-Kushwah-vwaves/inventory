package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Location;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface LocationController {

    @PostMapping
    @Operation(summary = "Create a new location")
    ResponseEntity<Location> createLocation(@Valid @RequestBody Location location);

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing location")
    ResponseEntity<Location> updateLocation(@PathVariable Long id,
                                            @Valid @RequestBody Location location);

    @GetMapping("/{id}")
    @Operation(summary = "Get location by ID")
    ResponseEntity<Location> getLocationById(@PathVariable Long id);

    @GetMapping("/code/{locationCode}")
    @Operation(summary = "Get location by code")
    ResponseEntity<Location> getLocationByCode(@PathVariable String locationCode);

    @GetMapping
    @Operation(summary = "Get all locations")
    ResponseEntity<List<Location>> getAllLocations();

    @GetMapping("/active")
    @Operation(summary = "Get all active locations")
    ResponseEntity<List<Location>> getActiveLocations();

    @GetMapping("/type/{type}")
    @Operation(summary = "Get locations by type (STORE, WAREHOUSE, DISTRIBUTION_CENTER)")
    ResponseEntity<List<Location>> getLocationsByType(@PathVariable Location.LocationType type);

    @GetMapping("/stores")
    @Operation(summary = "Get all active stores")
    ResponseEntity<List<Location>> getActiveStores();

    @GetMapping("/warehouses")
    @Operation(summary = "Get all active warehouses")
    ResponseEntity<List<Location>> getActiveWarehouses();

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a location")
    ResponseEntity<Void> deleteLocation(@PathVariable Long id);
}