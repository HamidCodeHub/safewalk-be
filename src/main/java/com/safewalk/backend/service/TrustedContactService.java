package com.safewalk.backend.service;

import com.safewalk.backend.dto.TrustedContactRequest;
import com.safewalk.backend.dto.TrustedContactResponse;
import com.safewalk.backend.exception.BusinessException;
import com.safewalk.backend.exception.DuplicateResourceException;
import com.safewalk.backend.exception.ResourceNotFoundException;
import com.safewalk.backend.model.TrustedContact;
import com.safewalk.backend.model.User;
import com.safewalk.backend.repository.TrustedContactRepository;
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
public class TrustedContactService {

    private final TrustedContactRepository trustedContactRepository;
    private final UserRepository userRepository;

    private static final int MAX_CONTACTS = 10;

    @Transactional
    public TrustedContactResponse addTrustedContact(Long userId, TrustedContactRequest request) {
        log.info("Adding trusted contact for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Check max contacts limit
        long contactCount = trustedContactRepository.countByUserId(userId);
        if (contactCount >= MAX_CONTACTS) {
            throw new BusinessException("Maximum number of trusted contacts reached (" + MAX_CONTACTS + ")");
        }

        // Check for duplicate phone number
        if (trustedContactRepository.existsByUserIdAndPhoneNumber(userId, request.getPhoneNumber())) {
            throw new DuplicateResourceException("This phone number is already added as a trusted contact");
        }

        // Check if priority is already taken
        if (trustedContactRepository.existsByUserIdAndPriority(userId, request.getPriority())) {
            throw new BusinessException("Priority " + request.getPriority() + " is already assigned to another contact");
        }

        TrustedContact contact = TrustedContact.builder()
                .user(user)
                .name(request.getName())
                .phoneNumber(request.getPhoneNumber())
                .priority(request.getPriority())
                .email(request.getEmail())
                .relationship(request.getRelationship())
                .build();

        TrustedContact savedContact = trustedContactRepository.save(contact);
        log.info("Trusted contact added successfully with ID: {}", savedContact.getId());

        return mapToResponse(savedContact);
    }

    @Transactional(readOnly = true)
    public List<TrustedContactResponse> getAllTrustedContacts(Long userId) {
        log.debug("Fetching all trusted contacts for user ID: {}", userId);

        List<TrustedContact> contacts = trustedContactRepository.findByUserIdOrderByPriorityAsc(userId);
        return contacts.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TrustedContactResponse getTrustedContactById(Long userId, Long contactId) {
        log.debug("Fetching trusted contact ID: {} for user ID: {}", contactId, userId);

        TrustedContact contact = trustedContactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trusted contact not found with ID: " + contactId));

        return mapToResponse(contact);
    }

    @Transactional
    public TrustedContactResponse updateTrustedContact(Long userId, Long contactId, TrustedContactRequest request) {
        log.info("Updating trusted contact ID: {} for user ID: {}", contactId, userId);

        TrustedContact contact = trustedContactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trusted contact not found with ID: " + contactId));

        // Check if new priority is already taken by another contact
        if (!contact.getPriority().equals(request.getPriority())) {
            trustedContactRepository.findByUserIdAndPriority(userId, request.getPriority())
                    .ifPresent(existingContact -> {
                        if (!existingContact.getId().equals(contactId)) {
                            throw new BusinessException("Priority " + request.getPriority() + " is already assigned");
                        }
                    });
        }

        contact.setName(request.getName());
        contact.setPhoneNumber(request.getPhoneNumber());
        contact.setPriority(request.getPriority());
        contact.setEmail(request.getEmail());
        contact.setRelationship(request.getRelationship());

        TrustedContact updatedContact = trustedContactRepository.save(contact);
        log.info("Trusted contact updated successfully: {}", contactId);

        return mapToResponse(updatedContact);
    }

    @Transactional
    public void deleteTrustedContact(Long userId, Long contactId) {
        log.info("Deleting trusted contact ID: {} for user ID: {}", contactId, userId);

        TrustedContact contact = trustedContactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trusted contact not found with ID: " + contactId));

        trustedContactRepository.delete(contact);
        log.info("Trusted contact deleted successfully: {}", contactId);
    }

    private TrustedContactResponse mapToResponse(TrustedContact contact) {
        return TrustedContactResponse.builder()
                .id(contact.getId())
                .name(contact.getName())
                .phoneNumber(contact.getPhoneNumber())
                .priority(contact.getPriority())
                .email(contact.getEmail())
                .relationship(contact.getRelationship())
                .build();
    }
}
