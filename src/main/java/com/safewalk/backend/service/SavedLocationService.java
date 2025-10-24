package com.safewalk.backend.service;

import com.safewalk.backend.dto.SavedLocationRequest;
import com.safewalk.backend.dto.SavedLocationResponse;
import com.safewalk.backend.exception.DuplicateResourceException;
import com.safewalk.backend.exception.ResourceNotFoundException;
import com.safewalk.backend.model.SavedLocation;
import com.safewalk.backend.model.User;
import com.safewalk.backend.repository.SavedLocationRepository;
import com.safewalk.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SavedLocationService {

    private final SavedLocationRepository savedLocationRepository;
    private final UserRepository userRepository;

    @Transactional
    public SavedLocationResponse saveLocation(Long userId, SavedLocationRequest request) {
        log.info("Saving location for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Check for duplicate location name
        if (savedLocationRepository.existsByUserIdAndName(userId, request.getName())) {
            throw new DuplicateResourceException("Location with name '" + request.getName() + "' already exists");
        }

        SavedLocation location = SavedLocation.builder()
                .user(user)
                .name(request.getName())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .radiusMeters(request.getRadiusMeters() != null ? request.getRadiusMeters() : 100)
                .address(request.getAddress())
                .build();

        SavedLocation savedLocation = savedLocationRepository.save(location);
        log.info("Location saved successfully with ID: {}", savedLocation.getId());

        return mapToResponse(savedLocation);
    }

    @Transactional(readOnly = true)
    public List<SavedLocationResponse> getAllSavedLocations(Long userId) {
        log.debug("Fetching all saved locations for user ID: {}", userId);

        List<SavedLocation> locations = savedLocationRepository.findByUserIdOrderByNameAsc(userId);
        return locations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SavedLocationResponse getSavedLocationById(Long userId, Long locationId) {
        log.debug("Fetching saved location ID: {} for user ID: {}", locationId, userId);

        SavedLocation location = savedLocationRepository.findByIdAndUserId(locationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved location not found with ID: " + locationId));

        return mapToResponse(location);
    }

    @Transactional
    public SavedLocationResponse updateSavedLocation(Long userId, Long locationId, SavedLocationRequest request) {
        log.info("Updating saved location ID: {} for user ID: {}", locationId, userId);

        SavedLocation location = savedLocationRepository.findByIdAndUserId(locationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved location not found with ID: " + locationId));

        // Check if new name conflicts with existing location
        if (!location.getName().equals(request.getName())) {
            if (savedLocationRepository.existsByUserIdAndName(userId, request.getName())) {
                throw new DuplicateResourceException("Location with name '" + request.getName() + "' already exists");
            }
        }

        location.setName(request.getName());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setRadiusMeters(request.getRadiusMeters() != null ? request.getRadiusMeters() : location.getRadiusMeters());
        location.setAddress(request.getAddress());

        SavedLocation updatedLocation = savedLocationRepository.save(location);
        log.info("Saved location updated successfully: {}", locationId);

        return mapToResponse(updatedLocation);
    }

    @Transactional
    public void deleteSavedLocation(Long userId, Long locationId) {
        log.info("Deleting saved location ID: {} for user ID: {}", locationId, userId);

        SavedLocation location = savedLocationRepository.findByIdAndUserId(locationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved location not found with ID: " + locationId));

        savedLocationRepository.delete(location);
        log.info("Saved location deleted successfully: {}", locationId);
    }

    private SavedLocationResponse mapToResponse(SavedLocation location) {
        return SavedLocationResponse.builder()
                .id(location.getId())
                .name(location.getName())
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .radiusMeters(location.getRadiusMeters())
                .address(location.getAddress())
                .build();
    }
}
