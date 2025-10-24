package com.safewalk.backend.controller;

import com.safewalk.backend.dto.UserResponse;
import com.safewalk.backend.security.UserPrincipal;
import com.safewalk.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Get current user profile",
            description = "Returns the profile information of the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.debug("Fetching current user profile");
        UserResponse user = userService.getUserById(userPrincipal.getUserId());
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Update user profile",
            description = "Updates the authenticated user's profile information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "New name") @RequestParam(required = false) String name,
            @Parameter(description = "New phone number") @RequestParam(required = false) String phoneNumber) {

        log.info("Updating user profile for user ID: {}", userPrincipal.getUserId());
        UserResponse updatedUser = userService.updateUser(userPrincipal.getUserId(), name, phoneNumber);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(
            summary = "Delete user account",
            description = "Permanently deletes the authenticated user's account and all associated data"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Account deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("Deleting user account for user ID: {}", userPrincipal.getUserId());
        userService.deleteUser(userPrincipal.getUserId());
        return ResponseEntity.noContent().build();
    }
}
