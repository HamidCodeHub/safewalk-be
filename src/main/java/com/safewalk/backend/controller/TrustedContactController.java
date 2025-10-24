package com.safewalk.backend.controller;

import com.safewalk.backend.dto.TrustedContactRequest;
import com.safewalk.backend.dto.TrustedContactResponse;
import com.safewalk.backend.security.UserPrincipal;
import com.safewalk.backend.service.TrustedContactService;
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
@RequestMapping("/api/v1/trusted-contacts")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Trusted Contacts", description = "Manage emergency contacts")
public class TrustedContactController {

    private final TrustedContactService trustedContactService;

    @Operation(
            summary = "Get all trusted contacts",
            description = "Returns all trusted contacts for the authenticated user, ordered by priority"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contacts retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping
    public ResponseEntity<List<TrustedContactResponse>> getAllTrustedContacts(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.debug("Fetching trusted contacts for user ID: {}", userPrincipal.getUserId());
        List<TrustedContactResponse> contacts = trustedContactService.getAllTrustedContacts(userPrincipal.getUserId());
        return ResponseEntity.ok(contacts);
    }

    @Operation(
            summary = "Get trusted contact by ID",
            description = "Returns details of a specific trusted contact"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contact retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Contact not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/{contactId}")
    public ResponseEntity<TrustedContactResponse> getTrustedContactById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Contact ID") @PathVariable Long contactId) {

        log.debug("Fetching trusted contact ID: {} for user ID: {}", contactId, userPrincipal.getUserId());
        TrustedContactResponse contact = trustedContactService.getTrustedContactById(
                userPrincipal.getUserId(), contactId);
        return ResponseEntity.ok(contact);
    }

    @Operation(
            summary = "Add a new trusted contact",
            description = "Adds a new emergency contact for the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Contact added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or maximum contacts reached"),
            @ApiResponse(responseCode = "409", description = "Phone number already exists as trusted contact"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping
    public ResponseEntity<TrustedContactResponse> addTrustedContact(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody TrustedContactRequest request) {

        log.info("Adding trusted contact for user ID: {}", userPrincipal.getUserId());
        TrustedContactResponse contact = trustedContactService.addTrustedContact(
                userPrincipal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(contact);
    }

    @Operation(
            summary = "Update trusted contact",
            description = "Updates an existing trusted contact"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contact updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Contact not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PutMapping("/{contactId}")
    public ResponseEntity<TrustedContactResponse> updateTrustedContact(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long contactId,
            @Valid @RequestBody TrustedContactRequest request) {

        log.info("Updating trusted contact ID: {} for user ID: {}", contactId, userPrincipal.getUserId());
        TrustedContactResponse contact = trustedContactService.updateTrustedContact(
                userPrincipal.getUserId(), contactId, request);
        return ResponseEntity.ok(contact);
    }

    @Operation(
            summary = "Delete trusted contact",
            description = "Removes a trusted contact from the user's emergency contacts"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Contact deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Contact not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> deleteTrustedContact(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long contactId) {

        log.info("Deleting trusted contact ID: {} for user ID: {}", contactId, userPrincipal.getUserId());
        trustedContactService.deleteTrustedContact(userPrincipal.getUserId(), contactId);
        return ResponseEntity.noContent().build();
    }
}
