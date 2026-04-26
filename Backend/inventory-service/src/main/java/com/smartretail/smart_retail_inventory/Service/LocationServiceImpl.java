package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Location;
import com.smartretail.smart_retail_inventory.ExceptionHandling.DuplicateResourceException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.Repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Location operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    @Override
    public Location createLocation(Location location) {
        log.info("Creating location with code: {}", location.getLocationCode());
        if (locationRepository.existsByLocationCode(location.getLocationCode())) {
            throw new DuplicateResourceException("Location with code " + location.getLocationCode() + " already exists");
        }
        return locationRepository.save(location);
    }

    @Override
    public Location updateLocation(Long id, Location location) {
        log.info("Updating location with ID: {}", id);
        Location existing = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with ID: " + id));
        if (!existing.getLocationCode().equals(location.getLocationCode())
                && locationRepository.existsByLocationCode(location.getLocationCode())) {
            throw new DuplicateResourceException("Location with code " + location.getLocationCode() + " already exists");
        }
        existing.setLocationCode(location.getLocationCode());
        existing.setName(location.getName());
        existing.setLocationType(location.getLocationType());
        existing.setAddress(location.getAddress());
        existing.setCity(location.getCity());
        existing.setState(location.getState());
        existing.setPinCode(location.getPinCode());
        existing.setCountry(location.getCountry());
        existing.setManagerName(location.getManagerName());
        existing.setManagerEmail(location.getManagerEmail());
        existing.setManagerPhone(location.getManagerPhone());
        existing.setActive(location.getActive());
        existing.setCapacity(location.getCapacity());
        existing.setNotes(location.getNotes());
        return locationRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Location> getLocationById(Long id) {
        return locationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Location> getLocationByCode(String locationCode) {
        return locationRepository.findByLocationCode(locationCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getActiveLocations() {
        return locationRepository.findByActive(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getLocationsByType(Location.LocationType locationType) {
        return locationRepository.findByLocationType(locationType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getActiveStores() {
        return locationRepository.findAllActiveStores();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Location> getActiveWarehouses() {
        return locationRepository.findAllActiveWarehouses();
    }

    @Override
    public void deleteLocation(Long id) {
        log.info("Deleting location with ID: {}", id);
        if (!locationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Location not found with ID: " + id);
        }
        locationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByLocationCode(String locationCode) {
        return locationRepository.existsByLocationCode(locationCode);
    }
}
