package com.safewalk.backend.controller;

import com.safewalk.backend.dto.AlertResponse;
import com.safewalk.backend.dto.AlertResponseRequest;
import com.safewalk.backend.security.UserPrincipal;
import com.safewalk.backend.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Alerts", description = "Safety alert management endpoints")
public class AlertController {

    private final AlertService alertService;

    @Operation(
            summary = "Get alerts for a trip",
            description = "Returns all alerts generated during a specific trip"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alerts retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<AlertResponse>> getTripAlerts(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Trip ID") @PathVariable Long tripId) {

        log.debug("Fetching alerts for trip ID: {}", tripId);
        List<AlertResponse> alerts = alertService.getTripAlerts(userPrincipal.getUserId(), tripId);
        return ResponseEntity.ok(alerts);
    }

    @Operation(
            summary = "Respond to an alert",
            description = "User confirms whether they are okay or need assistance"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Response recorded successfully"),
            @ApiResponse(responseCode = "404", description = "Alert not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/{alertId}/respond")
    public ResponseEntity<Void> respondToAlert(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Alert ID") @PathVariable Long alertId,
            @Valid @RequestBody AlertResponseRequest request) {

        log.info("User {} responding to alert ID: {}", userPrincipal.getUserId(), alertId);
        alertService.respondToAlert(userPrincipal.getUserId(), alertId, request);
        return ResponseEntity.noContent().build();
    }
}
