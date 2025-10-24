package com.safewalk.backend.controller;

import com.safewalk.backend.dto.LocationUpdateRequest;
import com.safewalk.backend.dto.LocationUpdateResponse;
import com.safewalk.backend.dto.StartTripRequest;
import com.safewalk.backend.dto.TripResponse;
import com.safewalk.backend.security.UserPrincipal;
import com.safewalk.backend.service.LocationUpdateService;
import com.safewalk.backend.service.TripService;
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
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Trips", description = "Safety trip management endpoints")
public class TripController {

    private final TripService tripService;
    private final LocationUpdateService locationUpdateService;

    @Operation(
            summary = "Start a new trip",
            description = "Initiates monitoring for a trip to a saved destination"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Trip started successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or active trip already exists"),
            @ApiResponse(responseCode = "404", description = "Destination not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/start")
    public ResponseEntity<TripResponse> startTrip(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody StartTripRequest request) {

        log.info("Starting trip for user ID: {}", userPrincipal.getUserId());
        TripResponse trip = tripService.startTrip(userPrincipal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(trip);
    }

    @Operation(
            summary = "Get active trip",
            description = "Returns the current active trip for the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active trip retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No active trip found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/active")
    public ResponseEntity<TripResponse> getActiveTrip(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.debug("Fetching active trip for user ID: {}", userPrincipal.getUserId());
        TripResponse trip = tripService.getActiveTrip(userPrincipal.getUserId());
        return ResponseEntity.ok(trip);
    }

    @Operation(
            summary = "Get trip by ID",
            description = "Returns details of a specific trip"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trip retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTripById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Trip ID") @PathVariable Long tripId) {

        log.debug("Fetching trip ID: {} for user ID: {}", tripId, userPrincipal.getUserId());
        TripResponse trip = tripService.getTripById(userPrincipal.getUserId(), tripId);
        return ResponseEntity.ok(trip);
    }

    @Operation(
            summary = "Get trip history",
            description = "Returns all past and current trips for the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trip history retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/history")
    public ResponseEntity<List<TripResponse>> getTripHistory(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.debug("Fetching trip history for user ID: {}", userPrincipal.getUserId());
        List<TripResponse> trips = tripService.getTripHistory(userPrincipal.getUserId());
        return ResponseEntity.ok(trips);
    }

    @Operation(
            summary = "Update trip location",
            description = "Sends a GPS location update for an active trip"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or trip not active"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/{tripId}/location")
    public ResponseEntity<LocationUpdateResponse> updateLocation(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long tripId,
            @Valid @RequestBody LocationUpdateRequest request) {

        log.debug("Updating location for trip ID: {}", tripId);
        LocationUpdateResponse response = locationUpdateService.addLocationUpdate(
                userPrincipal.getUserId(), tripId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Complete trip",
            description = "Manually marks a trip as completed"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Trip completed successfully"),
            @ApiResponse(responseCode = "400", description = "Trip cannot be completed"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PutMapping("/{tripId}/complete")
    public ResponseEntity<Void> completeTrip(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long tripId) {

        log.info("Completing trip ID: {} for user ID: {}", tripId, userPrincipal.getUserId());
        tripService.completeTrip(userPrincipal.getUserId(), tripId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Cancel trip",
            description = "Cancels an active trip"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Trip cancelled successfully"),
            @ApiResponse(responseCode = "400", description = "Trip cannot be cancelled"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PutMapping("/{tripId}/cancel")
    public ResponseEntity<Void> cancelTrip(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long tripId) {

        log.info("Cancelling trip ID: {} for user ID: {}", tripId, userPrincipal.getUserId());
        tripService.cancelTrip(userPrincipal.getUserId(), tripId);
        return ResponseEntity.noContent().build();
    }
}
