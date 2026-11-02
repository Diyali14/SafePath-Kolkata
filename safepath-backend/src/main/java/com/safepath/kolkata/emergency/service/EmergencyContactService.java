package com.safepath.kolkata.emergency.service;

import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.common.exception.ValidationException;
import com.safepath.kolkata.emergency.dto.EmergencyContactRequest;
import com.safepath.kolkata.emergency.dto.EmergencyContactResponse;
import com.safepath.kolkata.emergency.entity.EmergencyContact;
import com.safepath.kolkata.emergency.repository.EmergencyContactRepository;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmergencyContactService {

    private static final int MAX_EMERGENCY_CONTACTS = 5;

    private final EmergencyContactRepository contactRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<EmergencyContactResponse> getUserContacts(UUID userId) {
        return contactRepository.findByUserIdOrderByIsPrimaryDescCreatedAtAsc(userId).stream()
                .map(EmergencyContactResponse::from)
                .toList();
    }

    @Transactional
    public EmergencyContactResponse addContact(UUID userId, EmergencyContactRequest request) {
        if (contactRepository.countByUserId(userId) >= MAX_EMERGENCY_CONTACTS) {
            throw new ValidationException("Maximum limit of " + MAX_EMERGENCY_CONTACTS + " emergency contacts reached");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (request.isPrimary()) {
            demoteExistingPrimary(userId);
        }

        EmergencyContact contact = EmergencyContact.builder()
                .user(user)
                .contactName(request.getContactName().trim())
                .phoneNumber(request.getPhoneNumber().trim())
                .relationship(request.getRelationship() != null ? request.getRelationship().trim() : null)
                .isPrimary(request.isPrimary())
                .build();

        EmergencyContact saved = contactRepository.save(contact);
        return EmergencyContactResponse.from(saved);
    }

    @Transactional
    public EmergencyContactResponse updateContact(UUID userId, UUID contactId, EmergencyContactRequest request) {
        EmergencyContact contact = contactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("EmergencyContact", "id", contactId));

        if (request.isPrimary() && !contact.isPrimary()) {
            demoteExistingPrimary(userId);
        }

        contact.setContactName(request.getContactName().trim());
        contact.setPhoneNumber(request.getPhoneNumber().trim());
        contact.setRelationship(request.getRelationship() != null ? request.getRelationship().trim() : null);
        contact.setPrimary(request.isPrimary());

        EmergencyContact updated = contactRepository.save(contact);
        return EmergencyContactResponse.from(updated);
    }

    @Transactional
    public void deleteContact(UUID userId, UUID contactId) {
        EmergencyContact contact = contactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("EmergencyContact", "id", contactId));
        contactRepository.delete(contact);
    }

    private void demoteExistingPrimary(UUID userId) {
        contactRepository.findByUserIdAndIsPrimaryTrue(userId).ifPresent(existingPrimary -> {
            existingPrimary.setPrimary(false);
            contactRepository.save(existingPrimary);
        });
    }
}
