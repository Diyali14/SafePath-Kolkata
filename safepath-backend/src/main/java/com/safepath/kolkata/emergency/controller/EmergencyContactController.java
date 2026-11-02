package com.safepath.kolkata.emergency.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.emergency.dto.EmergencyContactRequest;
import com.safepath.kolkata.emergency.dto.EmergencyContactResponse;
import com.safepath.kolkata.emergency.service.EmergencyContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/emergency/contacts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Emergency Contacts", description = "Management of trusted emergency contacts for SOS dispatch")
public class EmergencyContactController {

    private final EmergencyContactService contactService;

    @GetMapping
    @Operation(summary = "List all emergency contacts for current user")
    public ResponseEntity<ApiResponse<List<EmergencyContactResponse>>> getContacts() {
        UUID userId = SecurityUtils.getCurrentUserId();
        List<EmergencyContactResponse> contacts = contactService.getUserContacts(userId);
        return ResponseEntity.ok(ApiResponse.ok(contacts));
    }

    @PostMapping
    @Operation(summary = "Add a new trusted emergency contact")
    public ResponseEntity<ApiResponse<EmergencyContactResponse>> addContact(
            @Valid @RequestBody EmergencyContactRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EmergencyContactResponse response = contactService.addContact(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, "Emergency contact added successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing emergency contact")
    public ResponseEntity<ApiResponse<EmergencyContactResponse>> updateContact(
            @PathVariable("id") UUID contactId,
            @Valid @RequestBody EmergencyContactRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EmergencyContactResponse response = contactService.updateContact(userId, contactId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Emergency contact updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove an emergency contact")
    public ResponseEntity<ApiResponse<Void>> deleteContact(
            @PathVariable("id") UUID contactId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        contactService.deleteContact(userId, contactId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Emergency contact removed successfully"));
    }
}
