package com.safewalk.backend.controller;

import com.safewalk.backend.dto.SavedLocationRequest;
import com.safewalk.backend.dto.SavedLocationResponse;
import com.safewalk.backend.security.UserPrincipal;
import com.safewalk.backend.service.SavedLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/saved-locations")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Saved Locations", description = "Manage saved destinations")
public class SavedLocationController {

    private final SavedLocationService savedLocationService;

    @Operation(
            summary = "Get all saved locations",
            description = "Returns all saved locations for the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Locations retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping
    public ResponseEntity<List<SavedLocationResponse>> getAllSavedLocations(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.debug("Fetching saved locations for user ID: {}", userPrincipal.getUserId());
        List<SavedLocationResponse> locations = savedLocationService.getAllSavedLocations(userPrincipal.getUserId());
        return ResponseEntity.ok(locations);
    }

    @Operation(
            summary = "Get saved location by ID",
            description = "Returns details of a specific saved location"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Location not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/{locationId}")
    public ResponseEntity<SavedLocationResponse> getSavedLocationById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Location ID") @PathVariable Long locationId) {

        log.debug("Fetching saved location ID: {} for user ID: {}", locationId, userPrincipal.getUserId());
        SavedLocationResponse location = savedLocationService.getSavedLocationById(
                userPrincipal.getUserId(), locationId);
        return ResponseEntity.ok(location);
    }

    @Operation(
            summary = "Save a new location",
            description = "Adds a new destination to the user's saved locations"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Location saved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Location name already exists"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping
    public ResponseEntity<SavedLocationResponse> saveLocation(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody SavedLocationRequest request) {

        log.info("Saving location for user ID: {}", userPrincipal.getUserId());
        SavedLocationResponse location = savedLocationService.saveLocation(
                userPrincipal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(location);
    }

    @Operation(
            summary = "Update saved location",
            description = "Updates an existing saved location"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Location not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PutMapping("/{locationId}")
    public ResponseEntity<SavedLocationResponse> updateSavedLocation(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long locationId,
            @Valid @RequestBody SavedLocationRequest request) {

        log.info("Updating saved location ID: {} for user ID: {}", locationId, userPrincipal.getUserId());
        SavedLocationResponse location = savedLocationService.updateSavedLocation(
                userPrincipal.getUserId(), locationId, request);
        return ResponseEntity.ok(location);
    }

    @Operation(
            summary = "Delete saved location",
            description = "Removes a saved location from the user's destinations"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Location deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Location not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @DeleteMapping("/{locationId}")
    public ResponseEntity<Void> deleteSavedLocation(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long locationId) {

        log.info("Deleting saved location ID: {} for user ID: {}", locationId, userPrincipal.getUserId());
        savedLocationService.deleteSavedLocation(userPrincipal.getUserId(), locationId);
        return ResponseEntity.noContent().build();
    }
}
